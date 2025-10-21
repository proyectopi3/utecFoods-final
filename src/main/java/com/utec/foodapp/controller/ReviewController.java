package com.utec.foodapp.controller;

import com.utec.foodapp.model.Restaurante;
import com.utec.foodapp.model.Review;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.model.Plato;
import com.utec.foodapp.repository.RestauranteRepository;
import com.utec.foodapp.repository.ReviewRepository;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.repository.PlatoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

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

    @PostMapping("/review/crear/{id}")
    public String crearReview(@PathVariable("id") Long restauranteId,
                              @RequestParam int puntaje,
                              @RequestParam String comentario,
                              @AuthenticationPrincipal UserDetails userDetails) {
        // Buscar usuario autenticado
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Buscar restaurante
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RuntimeException("Restaurante no encontrado"));

        // Crear y guardar la review
        Review review = new Review();
        review.setPuntaje(puntaje);
        review.setComentario(comentario);
        review.setUsuario(usuario);
        review.setRestaurante(restaurante);
        review.setFecha(LocalDate.now());

        reviewRepository.save(review);

        return "redirect:/restaurante/" + restauranteId;
    }

    // Nuevo: crear review asociada a un plato específico (menú del día/carta)
    @PostMapping("/review/crear/plato/{platoId}")
    public String crearReviewPlato(@PathVariable("platoId") Long platoId,
                                   @RequestParam int puntaje,
                                   @RequestParam String comentario,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Plato plato = platoRepository.findById(platoId)
                .orElseThrow(() -> new RuntimeException("Plato no encontrado"));

        Review review = new Review();
        review.setPuntaje(puntaje);
        review.setComentario(comentario);
        review.setUsuario(usuario);
        review.setRestaurante(plato.getRestaurante());
        review.setPlato(plato);
        review.setFecha(LocalDate.now());

        reviewRepository.save(review);
        return "redirect:/restaurante/" + plato.getRestaurante().getId();
    }
}