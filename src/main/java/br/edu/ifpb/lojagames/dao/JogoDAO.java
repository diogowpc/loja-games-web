package br.edu.ifpb.lojagames.dao;

import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.lojagames.dto.JogoCatalogoDTO;

@Repository
public class JogoDAO {

    private final JdbcClient jdbcClient;

    public JogoDAO(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // transforma cada linha do resultado em um JogoCatalogoDTO
    private final RowMapper<JogoCatalogoDTO> catalogoMapper = (rs, rowNum) -> {
        JogoCatalogoDTO jogo = new JogoCatalogoDTO();
        jogo.setIdJogo(rs.getInt("id_jogo"));
        jogo.setTitulo(rs.getString("titulo"));
        jogo.setDesenvolvedora(rs.getString("desenvolvedora"));
        jogo.setAnoLancamento(rs.getInt("ano_lancamento"));
        jogo.setClassificacaoIndicativa(rs.getString("classificacao_indicativa"));
        jogo.setGeneros(rs.getString("generos"));
        jogo.setFornecedores(rs.getString("fornecedores"));
        jogo.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        return jogo;
    };

    public List<JogoCatalogoDTO> listarCatalogo() {
        String consulta = "SELECT j.id_jogo, j.titulo, d.nome AS desenvolvedora, "
            + "EXTRACT(YEAR FROM j.lancamento) AS ano_lancamento, "
            + "j.classificacao_indicativa, "
            + "j.preco_venda, "
            + "(SELECT STRING_AGG(g.nome, ', ' ORDER BY g.nome) "
            + "   FROM jogo_genero jg "
            + "   INNER JOIN genero g ON g.id_genero = jg.id_genero "
            + "   WHERE jg.id_jogo = j.id_jogo) AS generos, "
            + "(SELECT STRING_AGG(f.nome || ' - R$ ' || REPLACE(jf.preco::text, '.', ','), ' | ' ORDER BY jf.preco) "
            + "   FROM jogo_fornecedor jf "
            + "   INNER JOIN fornecedor f ON f.id_fornecedor = jf.id_fornecedor "
            + "   WHERE jf.id_jogo = j.id_jogo) AS fornecedores "
            + "FROM jogo j "
            + "INNER JOIN desenvolvedora d ON d.id_desenvolvedora = j.id_desenvolvedora "
            + "ORDER BY j.titulo";

        return jdbcClient.sql(consulta)
                .query(catalogoMapper)
                .list();
    }
}