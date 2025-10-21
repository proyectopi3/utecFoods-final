package com.utec.foodapp.controller;

import com.utec.foodapp.repository.PlatoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private PlatoRepository platoRepository;

    @GetMapping({"/{platoId}", "/iniciar/{platoId}"})
    public String mostrarCheckout(@PathVariable Long platoId, Model model) {
        platoRepository.findById(platoId).ifPresent(plato -> model.addAttribute("plato", plato));
        return "checkout";
    }
}