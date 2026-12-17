package br.edu.ifpb.lojagames.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.lojagames.dto.JogoSemVendaDTO;
import br.edu.ifpb.lojagames.dto.FaturamentoGeneroDTO;
import br.edu.ifpb.lojagames.dto.OfertaJogoDTO;
import br.edu.ifpb.lojagames.dto.CompraDTO;
import br.edu.ifpb.lojagames.dto.CompraJogoDTO;
import br.edu.ifpb.lojagames.dto.FaturamentoPagamentoDTO;

@Repository
public class ConsultaDAO {

    private final JdbcClient jdbcClient;

    public ConsultaDAO(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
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

        // REQUISITO 1: INNER JOIN em 4 tabelas, com dois filtros no WHERE (um deles com ILIKE)
    public List<OfertaJogoDTO> ofertasPorJogo(String titulo, BigDecimal precoMaximo) {
        String consulta = "SELECT j.titulo, d.nome AS desenvolvedora, f.nome AS fornecedor, jf.preco "
                + "FROM jogo j "
                + "INNER JOIN desenvolvedora d ON d.id_desenvolvedora = j.id_desenvolvedora "
                + "INNER JOIN jogo_fornecedor jf ON jf.id_jogo = j.id_jogo "
                + "INNER JOIN fornecedor f ON f.id_fornecedor = jf.id_fornecedor "
                + "WHERE j.titulo ILIKE :titulo "
                + "AND jf.preco <= :precoMaximo "
                + "ORDER BY jf.preco, j.titulo";

        return jdbcClient.sql(consulta)
                .param("titulo", "%" + titulo + "%")
                .param("precoMaximo", precoMaximo)
                .query(ofertaMapper)
                .list();
    }

    // transforma cada linha do resultado em um OfertaJogoDTO
    private final RowMapper<OfertaJogoDTO> ofertaMapper = (rs, rowNum) -> {
        OfertaJogoDTO oferta = new OfertaJogoDTO();
        oferta.setTitulo(rs.getString("titulo"));
        oferta.setDesenvolvedora(rs.getString("desenvolvedora"));
        oferta.setFornecedor(rs.getString("fornecedor"));
        oferta.setPreco(rs.getBigDecimal("preco"));
        return oferta;
    };



        // REQUISITO 2: LEFT JOIN, GROUP BY, função de agregação (SUM) e ORDER BY
    public List<FaturamentoGeneroDTO> faturamentoPorGenero() {
        String consulta = "SELECT g.nome AS genero, "
                + "COALESCE(SUM(cj.quantidade), 0) AS unidades_vendidas, "
                + "COALESCE(SUM(cj.quantidade * cj.preco_unitario), 0) AS total_vendido "
                + "FROM genero g "
                + "LEFT JOIN jogo_genero jg ON jg.id_genero = g.id_genero "
                + "LEFT JOIN compra_jogo cj ON cj.id_jogo = jg.id_jogo "
                + "GROUP BY g.nome "
                + "ORDER BY total_vendido DESC";

        return jdbcClient.sql(consulta)
                .query(faturamentoGeneroMapper)
                .list();
    }

    private final RowMapper<FaturamentoGeneroDTO> faturamentoGeneroMapper = (rs, rowNum) -> {
        FaturamentoGeneroDTO item = new FaturamentoGeneroDTO();
        item.setGenero(rs.getString("genero"));
        item.setUnidadesVendidas(rs.getLong("unidades_vendidas"));
        item.setTotalVendido(rs.getBigDecimal("total_vendido"));
        return item;
    };



        // REQUISITO 3: INNER JOIN combinado com LEFT JOIN, filtros no WHERE e ORDER BY
    public List<JogoSemVendaDTO> jogosSemVenda(String classificacao) {
        String consulta = "SELECT j.titulo, d.nome AS desenvolvedora, "
                + "j.classificacao_indicativa, j.preco_venda "
                + "FROM jogo j "
                + "INNER JOIN desenvolvedora d ON d.id_desenvolvedora = j.id_desenvolvedora "
                + "LEFT JOIN compra_jogo cj ON cj.id_jogo = j.id_jogo "
                + "WHERE cj.id_compra IS NULL "
                + "AND j.classificacao_indicativa = :classificacao "
                + "ORDER BY j.titulo";

        return jdbcClient.sql(consulta)
                .param("classificacao", classificacao)
                .query(jogoSemVendaMapper)
                .list();
    }

    private final RowMapper<JogoSemVendaDTO> jogoSemVendaMapper = (rs, rowNum) -> {
        JogoSemVendaDTO jogo = new JogoSemVendaDTO();
        jogo.setTitulo(rs.getString("titulo"));
        jogo.setDesenvolvedora(rs.getString("desenvolvedora"));
        jogo.setClassificacaoIndicativa(rs.getString("classificacao_indicativa"));
        jogo.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        return jogo;
    };
}
