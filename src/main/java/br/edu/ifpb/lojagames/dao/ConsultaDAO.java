package br.edu.ifpb.lojagames.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.lojagames.dto.CompraDTO;
import br.edu.ifpb.lojagames.dto.CompraJogoDTO;
import br.edu.ifpb.lojagames.dto.FaturamentoPagamentoDTO;

@Repository
public class ConsultaDAO {

    private final JdbcClient jdbcClient;

    public ConsultaDAO(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // REQUISITO 1: INNER JOIN em 5 tabelas, com dois filtros no WHERE (um deles com ILIKE)
    public List<CompraJogoDTO> comprasPorJogo(String titulo, String status) {
        String consulta = "SELECT cl.nome AS nome_cliente, j.titulo AS titulo_jogo, "
                + "fp.tipo AS tipo_pagamento, c.data_venda, c.status "
                + "FROM compra c "
                + "INNER JOIN cliente cl ON cl.id_cliente = c.id_cliente "
                + "INNER JOIN forma_pagamento fp ON fp.id_pagamento = c.id_pagamento "
                + "INNER JOIN compra_jogo cj ON cj.id_compra = c.id_compra "
                + "INNER JOIN jogo j ON j.id_jogo = cj.id_jogo "
                + "WHERE c.status = :status "
                + "AND j.titulo ILIKE :titulo "
                + "ORDER BY c.data_venda DESC, cl.nome";

        return jdbcClient.sql(consulta)
                .param("status", status)
                .param("titulo", "%" + titulo + "%")
                .query(compraJogoMapper)
                .list();
    }

    // REQUISITO 2: LEFT JOIN, GROUP BY, funções de agregação (COUNT e SUM) e ORDER BY
    public List<FaturamentoPagamentoDTO> faturamentoPorPagamento() {
        String consulta = "SELECT fp.tipo AS forma_pagamento, "
                + "COUNT(c.id_compra) AS qtd_compras, "
                + "COALESCE(SUM(c.valor_total), 0) AS total_vendido "
                + "FROM forma_pagamento fp "
                + "LEFT JOIN compra c ON c.id_pagamento = fp.id_pagamento "
                + "GROUP BY fp.tipo "
                + "ORDER BY total_vendido DESC";

        return jdbcClient.sql(consulta)
                .query(faturamentoMapper)
                .list();
    }

    // REQUISITO 4: subconsulta no WHERE (compras com valor acima da média)
    public List<CompraDTO> comprasAcimaDaMedia() {
        String consulta = "SELECT c.id_compra, cl.nome AS nome_cliente, c.valor_total, c.data_venda "
                + "FROM compra c "
                + "INNER JOIN cliente cl ON cl.id_cliente = c.id_cliente "
                + "WHERE c.valor_total > (SELECT AVG(valor_total) FROM compra) "
                + "ORDER BY c.valor_total DESC";

        return jdbcClient.sql(consulta)
                .query(acimaDaMediaMapper)
                .list();
    }

    // média usada pela subconsulta acima, exibida na página
    public BigDecimal mediaDasCompras() {
        return jdbcClient.sql("SELECT AVG(valor_total) AS media FROM compra")
                .query((rs, rowNum) -> rs.getBigDecimal("media"))
                .optional()
                .orElse(BigDecimal.ZERO);
    }

    // cada RowMapper transforma uma linha do resultado em um objeto

    private final RowMapper<CompraJogoDTO> compraJogoMapper = (rs, rowNum) -> {
        CompraJogoDTO dto = new CompraJogoDTO();
        dto.setNomeCliente(rs.getString("nome_cliente"));
        dto.setTituloJogo(rs.getString("titulo_jogo"));
        dto.setTipoPagamento(rs.getString("tipo_pagamento"));
        dto.setDataVenda(rs.getObject("data_venda", LocalDate.class));
        dto.setStatus(rs.getString("status"));
        return dto;
    };

    private final RowMapper<FaturamentoPagamentoDTO> faturamentoMapper = (rs, rowNum) -> {
        FaturamentoPagamentoDTO dto = new FaturamentoPagamentoDTO();
        dto.setFormaPagamento(rs.getString("forma_pagamento"));
        dto.setQtdCompras(rs.getLong("qtd_compras"));
        dto.setTotalVendido(rs.getBigDecimal("total_vendido"));
        return dto;
    };

    private final RowMapper<CompraDTO> acimaDaMediaMapper = (rs, rowNum) -> {
        CompraDTO dto = new CompraDTO();
        dto.setIdCompra(rs.getInt("id_compra"));
        dto.setNomeCliente(rs.getString("nome_cliente"));
        dto.setValorTotal(rs.getBigDecimal("valor_total"));
        dto.setDataVenda(rs.getObject("data_venda", LocalDate.class));
        return dto;
    };
}
