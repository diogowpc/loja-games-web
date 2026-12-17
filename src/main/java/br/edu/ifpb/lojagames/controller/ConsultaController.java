package br.edu.ifpb.lojagames.controller;

import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifpb.lojagames.dao.ConsultaDAO;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaDAO consultaDAO;

    public ConsultaController(ConsultaDAO consultaDAO) {
        this.consultaDAO = consultaDAO;
    }
        // Requisito 1: título e preço máximo chegam pela URL (?titulo=...&precoMaximo=...)
    @GetMapping("/ofertas-jogo")
    public String ofertasPorJogo(@RequestParam(defaultValue = "") String titulo,
        @RequestParam(required = false) BigDecimal precoMaximo,
        Model model) {
        // preço em branco: usa um limite alto, e a consulta mostra todas as ofertas
        BigDecimal limite = (precoMaximo != null) ? precoMaximo : new BigDecimal("9999");

        model.addAttribute("titulo", titulo);
        model.addAttribute("precoMaximo", precoMaximo);
        model.addAttribute("resultados", consultaDAO.ofertasPorJogo(titulo, limite));
        return "consultaOfertasJogo";
    }

    // Requisito 2: sem filtros, só a tabela
    @GetMapping("/faturamento-genero")
    public String faturamentoPorGenero(Model model) {
        model.addAttribute("faturamento", consultaDAO.faturamentoPorGenero());
        return "consultaFaturamentoGenero";
    }

        // Requisito 3: a classificação chega pela URL (?classificacao=...)
    @GetMapping("/jogos-sem-venda")
    public String jogosSemVenda(@RequestParam(defaultValue = "18 anos") String classificacao,
                                Model model) {
        model.addAttribute("classificacao", classificacao);
        model.addAttribute("resultados", consultaDAO.jogosSemVenda(classificacao));
        return "consultaJogosSemVenda";
    }
}

