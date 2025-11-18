package com.utec.foodapp.controller;

import com.utec.foodapp.model.Pedido;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.repository.PedidoRepository;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pedido")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PlatoRepository platoRepository;
    
    /**
     * Método para crear una reserva de un plato
     */
    @PostMapping("/reservar/{platoId}")
    public String crearReserva(@PathVariable Long platoId,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        try {
            Object usuarioEmailObj = session.getAttribute("usuarioEmail");
            if (usuarioEmailObj == null) {
                // No autenticado: enviar a login y volver al checkout del plato
                return "redirect:/login?redirect=/checkout/iniciar/" + platoId;
            }
            String usuarioEmail = usuarioEmailObj.toString();
            pedidoService.crearPedido(platoId, usuarioEmail);
            redirectAttributes.addFlashAttribute("mensaje", "Reserva realizada con éxito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al realizar la reserva: " + e.getMessage());
        }
        return "redirect:/pedido/mis-pedidos";
    }
    
    /**
     * Método para ver los pedidos del usuario actual
     */
    @GetMapping("/mis-pedidos")
    public String verMisPedidos(Model model, HttpSession session) {
        Object usuarioIdObj = session.getAttribute("usuarioId");
        if (usuarioIdObj == null) {
            return "redirect:/login?redirect=/pedido/mis-pedidos";
        }
        Long usuarioId = (usuarioIdObj instanceof Long) ? (Long) usuarioIdObj : Long.valueOf(usuarioIdObj.toString());
        var usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            List<Pedido> pedidos = pedidoRepository.findByUsuario(usuarioOpt.get());
            model.addAttribute("pedidos", pedidos);
        } else {
            model.addAttribute("pedidos", java.util.Collections.emptyList());
            model.addAttribute("error", "Usuario de sesión no encontrado");
        }
        return "mis-pedidos";
    }
    
    @GetMapping({"/checkout/{platoId}", "/checkout/iniciar/{platoId}"})
    public String mostrarCheckout(@PathVariable Long platoId, Model model) {
        // Buscamos el plato para mostrar su nombre y precio en el checkout
        platoRepository.findById(platoId).ifPresent(plato -> {
            model.addAttribute("plato", plato);
        });
        return "checkout"; // El nombre de nuestra nueva plantilla HTML
    }
}
