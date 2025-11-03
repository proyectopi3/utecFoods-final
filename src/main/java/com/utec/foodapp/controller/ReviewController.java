package com.utec.foodapp.controller;

import com.utec.foodapp.model.Restaurante;
import com.utec.foodapp.model.Review;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.model.Plato;
import com.utec.foodapp.model.Pedido;
import com.utec.foodapp.model.PedidoItem;
import com.utec.foodapp.model.EstadoPedido;
import com.utec.foodapp.repository.RestauranteRepository;
import com.utec.foodapp.repository.ReviewRepository;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.repository.PedidoRepository;
import com.utec.foodapp.repository.PedidoItemRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private PlatoRepository platoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PedidoItemRepository pedidoItemRepository;

    @PostMapping("/review/crear/{id}")
    public String crearReview(@PathVariable("id") Long restauranteId,
                              @RequestParam int puntaje,
                              @RequestParam String comentario,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        // Verificar autenticación
        Object usuarioIdObj = session.getAttribute("usuarioId");
        if (usuarioIdObj == null) {
            return "redirect:/login?redirect=/restaurante/" + restauranteId;
        }

        Long usuarioId = Long.valueOf(usuarioIdObj.toString());
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Buscar restaurante
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RuntimeException("Restaurante no encontrado"));

        // Verificar que el usuario tenga al menos un pedido confirmado en este restaurante
        List<Pedido> pedidosConfirmados = pedidoRepository.findByUsuarioAndRestauranteAndEstado(
                usuario, restaurante, EstadoPedido.CONFIRMADO);
        
        if (pedidosConfirmados.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", 
                "Solo puedes opinar sobre restaurantes donde hayas realizado pedidos confirmados.");
            return "redirect:/restaurante/" + restauranteId;
        }

        // Crear y guardar la review
        Review review = new Review();
        review.setPuntaje(puntaje);
        review.setComentario(comentario);
        review.setUsuario(usuario);
        review.setRestaurante(restaurante);
        review.setFecha(LocalDate.now());

        reviewRepository.save(review);
        redirectAttributes.addFlashAttribute("mensaje", "Opinión agregada exitosamente.");

        return "redirect:/restaurante/" + restauranteId;
    }

    // Nuevo: crear review asociada a un plato específico (menú del día/carta)
    @PostMapping("/review/crear/plato/{platoId}")
    public String crearReviewPlato(@PathVariable("platoId") Long platoId,
                                   @RequestParam int puntaje,
                                   @RequestParam String comentario,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        // Verificar autenticación
        Object usuarioIdObj = session.getAttribute("usuarioId");
        if (usuarioIdObj == null) {
            Plato plato = platoRepository.findById(platoId).orElse(null);
            String redirectUrl = plato != null ? "/restaurante/" + plato.getRestaurante().getId() : "/";
            return "redirect:/login?redirect=" + redirectUrl;
        }

        Long usuarioId = Long.valueOf(usuarioIdObj.toString());
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Plato plato = platoRepository.findById(platoId)
                .orElseThrow(() -> new RuntimeException("Plato no encontrado"));

        // Verificar que el usuario tenga un pedido confirmado específicamente de este plato
        List<PedidoItem> pedidoItemsConfirmados = pedidoItemRepository.findByPlatoAndPedido_UsuarioAndPedido_Estado(
                plato, usuario, EstadoPedido.CONFIRMADO);
        
        if (pedidoItemsConfirmados.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", 
                "Solo puedes opinar sobre platos que hayas reservado y hayan sido confirmados por el restaurante.");
            return "redirect:/restaurante/" + plato.getRestaurante().getId();
        }

        Review review = new Review();
        review.setPuntaje(puntaje);
        review.setComentario(comentario);
        review.setUsuario(usuario);
        review.setRestaurante(plato.getRestaurante());
        review.setPlato(plato);
        review.setFecha(LocalDate.now());

        reviewRepository.save(review);
        redirectAttributes.addFlashAttribute("mensaje", "Opinión sobre el plato agregada exitosamente.");
        
        return "redirect:/restaurante/" + plato.getRestaurante().getId();
    }
}