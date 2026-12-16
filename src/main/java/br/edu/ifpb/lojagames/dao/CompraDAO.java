package br.edu.ifpb.lojagames.dao;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.lojagames.dto.CompraDTO;
import br.edu.ifpb.lojagames.dto.ItemCompraDTO;
import br.edu.ifpb.lojagames.model.Compra;


@Repository
public class CompraDAO {

    private final JdbcClient jdbcClient;

    public CompraDAO(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

 
    public List<CompraDTO> listarComDetalhes() {
        String consulta = "SELECT c.id_compra, c.data_venda, c.valor_total, c.status, "
                + "cl.nome AS nome_cliente, fp.tipo AS tipo_pagamento "
                + "FROM compra c "
                + "INNER JOIN cliente cl ON c.id_cliente = cl.id_cliente "
                + "INNER JOIN forma_pagamento fp ON c.id_pagamento = fp.id_pagamento "
                + "ORDER BY c.data_venda DESC, c.id_compra DESC";

        return jdbcClient.sql(consulta).query(rowMapper).list();
    }

    public Integer salvar(Compra compra) {
        return jdbcClient
                .sql("INSERT INTO compra (data_venda, valor_total, status, id_cliente, id_pagamento) "
                   + "VALUES (:dataVenda, :valorTotal, :status, :idCliente, :idPagamento)")
                .param("dataVenda", Date.valueOf(compra.getDataVenda()))
                .param("valorTotal", compra.getValorTotal())
                .param("status", compra.getStatus())
                .param("idCliente", compra.getIdCliente())
                .param("idPagamento", compra.getIdPagamento())
                .update();
    }

        // grava a compra e seus itens de uma vez só; se qualquer passo falhar, nada é gravado
    @Transactional
    public void salvarComItens(Compra compra, List<Integer> idsJogos, List<Integer> quantidades) {
        // 1) cria a compra com total 0 e recebe o id gerado
        Integer idCompra = jdbcClient
                .sql("INSERT INTO compra (data_venda, valor_total, status, id_cliente, id_pagamento) "
                   + "VALUES (:dataVenda, 0, :status, :idCliente, :idPagamento) "
                   + "RETURNING id_compra")
                .param("dataVenda", Date.valueOf(compra.getDataVenda()))
                .param("status", compra.getStatus())
                .param("idCliente", compra.getIdCliente())
                .param("idPagamento", compra.getIdPagamento())
                .query(Integer.class)
                .single();

        // 2) grava cada item, guardando o preço do jogo no momento da compra
        for (int i = 0; i < idsJogos.size(); i++) {
            jdbcClient
                    .sql("INSERT INTO compra_jogo (id_compra, id_jogo, quantidade, preco_unitario) "
                       + "SELECT :idCompra, j.id_jogo, :quantidade, j.preco_venda "
                       + "FROM jogo j WHERE j.id_jogo = :idJogo "
                       + "ON CONFLICT (id_compra, id_jogo) DO UPDATE "
                       + "SET quantidade = compra_jogo.quantidade + EXCLUDED.quantidade")
                    .param("idCompra", idCompra)
                    .param("quantidade", quantidades.get(i))
                    .param("idJogo", idsJogos.get(i))
                    .update();
        }

        // 3) calcula o total somando quantidade x preço dos itens
        jdbcClient
                .sql("UPDATE compra SET valor_total = "
                   + "(SELECT COALESCE(SUM(quantidade * preco_unitario), 0) "
                   + " FROM compra_jogo WHERE id_compra = :idCompra) "
                   + "WHERE id_compra = :idCompra")
                .param("idCompra", idCompra)
                .update();
    }

    public Integer atualizar(Compra compra) {
        return jdbcClient
                .sql("UPDATE compra SET data_venda = :dataVenda, status = :status, "
                   + "id_cliente = :idCliente, id_pagamento = :idPagamento "
                   + "WHERE id_compra = :id")
                .param("dataVenda", Date.valueOf(compra.getDataVenda()))
                .param("status", compra.getStatus())
                .param("idCliente", compra.getIdCliente())
                .param("idPagamento", compra.getIdPagamento())
                .param("id", compra.getIdCompra())
                .update();
    }

    public Compra buscar(Integer id) {
        return jdbcClient
                .sql("SELECT * FROM compra WHERE id_compra = :id")
                .param("id", id)
                .query(Compra.class)
                .optional().orElse(null);
    }

    public List<ItemCompraDTO> listarItens(Integer idCompra) {
        return jdbcClient
                .sql("SELECT j.titulo, cj.quantidade, cj.preco_unitario "
                   + "FROM compra_jogo cj "
                   + "INNER JOIN jogo j ON j.id_jogo = cj.id_jogo "
                   + "WHERE cj.id_compra = :idCompra "
                   + "ORDER BY j.titulo")
                .param("idCompra", idCompra)
                .query((rs, rowNum) -> {
                    ItemCompraDTO item = new ItemCompraDTO();
                    item.setTituloJogo(rs.getString("titulo"));
                    item.setQuantidade(rs.getInt("quantidade"));
                    item.setPrecoUnitario(rs.getBigDecimal("preco_unitario"));
                    return item;
                })
                .list();
    }

    public Integer excluir(Integer id) {
        return jdbcClient
                .sql("DELETE FROM compra WHERE id_compra = :id")
                .param("id", id)
                .update();
    }

   
    private final RowMapper<CompraDTO> rowMapper = (rs, rowNum) -> {
        CompraDTO dto = new CompraDTO();
        dto.setIdCompra(rs.getInt("id_compra"));
        dto.setDataVenda(rs.getObject("data_venda", LocalDate.class));
        dto.setValorTotal(rs.getBigDecimal("valor_total"));
        dto.setStatus(rs.getString("status"));
        dto.setNomeCliente(rs.getString("nome_cliente"));
        dto.setTipoPagamento(rs.getString("tipo_pagamento"));
        return dto;
    };
}