package com.utec.foodapp.controller;

import com.utec.foodapp.model.Pedido;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.repository.PedidoRepository;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            // Llamar al servicio para crear el pedido
            pedidoService.crearPedido(platoId, userDetails.getUsername());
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
    public String verMisPedidos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Buscar el usuario por email
        usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
            // Buscar los pedidos del usuario
            List<Pedido> pedidos = pedidoRepository.findByUsuario(usuario);
            model.addAttribute("pedidos", pedidos);
        });
        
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