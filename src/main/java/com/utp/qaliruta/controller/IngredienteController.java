package com.utp.qaliruta.controller;

import com.utp.qaliruta.service.IngredienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ingredientes")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    public IngredienteController(IngredienteService ingredienteService) {
        this.ingredienteService = ingredienteService;
    }

    // listar todos los ingredientes de la base de datos (READ)
    @GetMapping
    public String listarIngredientes(Model model) {
        model.addAttribute("listaIngredientes", ingredienteService.listarTodos());
        return "ingredientes";
    }
}
