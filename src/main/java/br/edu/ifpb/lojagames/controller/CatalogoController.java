package br.edu.ifpb.lojagames.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.edu.ifpb.lojagames.dao.JogoDAO;

@Controller
public class CatalogoController {

    private final JogoDAO jogoDAO;

    public CatalogoController(JogoDAO jogoDAO) {
        this.jogoDAO = jogoDAO;
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model) {
        model.addAttribute("jogos", jogoDAO.listarCatalogo());
        return "catalogo";
    }
}