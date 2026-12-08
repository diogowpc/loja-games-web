package br.edu.ifpb.lojagames.controller;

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

    // Requisito 1: os filtros chegam pela URL (?titulo=...&status=...)
    @GetMapping("/compras-jogos")
    public String comprasPorJogo(@RequestParam(defaultValue = "") String titulo,
                                 @RequestParam(defaultValue = "Paga") String status,
                                 Model model) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("status", status);
        model.addAttribute("resultados", consultaDAO.comprasPorJogo(titulo, status));
        return "consultaComprasJogos";
    }

    // Requisito 2
    @GetMapping("/faturamento-pagamento")
    public String faturamentoPorPagamento(Model model) {
        model.addAttribute("faturamento", consultaDAO.faturamentoPorPagamento());
        return "consultaFaturamento";
    }

    // Requisito 4
    @GetMapping("/compras-acima-media")
    public String comprasAcimaDaMedia(Model model) {
        model.addAttribute("media", consultaDAO.mediaDasCompras());
        model.addAttribute("compras", consultaDAO.comprasAcimaDaMedia());
        return "consultaComprasAcimaMedia";
    }
}
