package com.utec.foodapp.controller;

import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.repository.RestauranteRepository;
import com.utec.foodapp.repository.ReviewRepository;
import com.utec.foodapp.model.CategoriaPlato;
import com.utec.foodapp.model.Restaurante;
import com.utec.foodapp.model.Review;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
public class HomeController {

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private PlatoRepository platoRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @GetMapping("/")
    public String index(Model model, @org.springframework.web.bind.annotation.RequestParam(value = "q", required = false) String q) {
        String query = (q != null) ? q.trim() : null;
        java.util.List<com.utec.foodapp.model.Restaurante> restaurantes;
        if (query != null && !query.isEmpty()) {
            if (query.equalsIgnoreCase("Minimarkets")) {
                restaurantes = restauranteRepository.findByNombreContainingIgnoreCaseOrNombreContainingIgnoreCase("Tambo", "Oxxo");
            } else {
                restaurantes = restauranteRepository.findByNombreContainingIgnoreCase(query);
            }
        } else {
            restaurantes = restauranteRepository.findAll();
        }
        model.addAttribute("restaurantes", restaurantes);
        model.addAttribute("query", q);
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/promociones")
    public String promociones(Model model) {
        // Página de promociones (mock data en la vista)
        return "promociones";
    }

    @GetMapping("/restaurante/{id}")
    public String verRestaurante(@PathVariable Long id,
                                 Model model,
                                 @RequestParam(value = "categoria", required = false) String categoriaParam) {
        restauranteRepository.findById(id).ifPresent(restaurante -> {
            // Saneamos/inyectamos dirección y coordenadas si faltan para conocidos cerca de UTEC
            String nombre = restaurante.getNombre() != null ? restaurante.getNombre() : "";
            String nombreLower = nombre.toLowerCase(Locale.ROOT);
            if ((restaurante.getDireccion() == null || restaurante.getDireccion().isBlank())) {
                if (nombreLower.equals("piatto")) {
                    // Dirección real cercana a UTEC (aprox.)
                    restaurante.setDireccion("Av. San Martín 154, Barranco 15063, Lima, Perú");
                    restaurante.setLatitud(-12.1322);
                    restaurante.setLongitud(-77.0198);
                }
            }

            model.addAttribute("restaurante", restaurante);

            // Resolver categoría SOLO si el restaurante es Piatto
            CategoriaPlato categoria = null;
            String categoriaActiva = null;
            boolean esPiatto = nombre.equalsIgnoreCase("Piatto");
            if (esPiatto && categoriaParam != null && !categoriaParam.isBlank()) {
                try {
                    categoria = CategoriaPlato.valueOf(categoriaParam.trim().toUpperCase().replace('-', '_'));
                    categoriaActiva = categoria.name();
                } catch (IllegalArgumentException ignored) {
                    categoria = null; // parámetro inválido: se ignora y se muestran todos
                }
            }

            java.util.List<com.utec.foodapp.model.Plato> platos = (categoria == null)
                    ? platoRepository.findByRestauranteId(restaurante.getId())
                    : platoRepository.findByRestauranteIdAndCategoria(restaurante.getId(), categoria);

            // Cálculo de puntuación del día (por plato y general del restaurante)
            LocalDate hoy = LocalDate.now();
            Map<Long, Double> promedioHoyPorPlato = new HashMap<>();
            for (com.utec.foodapp.model.Plato p : platos) {
                var reviewsPlatoHoy = reviewRepository.findByPlatoIdAndFecha(p.getId(), hoy);
                double promedio = reviewsPlatoHoy.isEmpty() ? 0.0 : reviewsPlatoHoy.stream().mapToInt(Review::getPuntaje).average().orElse(0.0);
                promedioHoyPorPlato.put(p.getId(), promedio);
            }
            var reviewsHoyRestaurante = reviewRepository.findByRestauranteIdAndFecha(restaurante.getId(), hoy);
            double puntuacionDiaRestaurante = reviewsHoyRestaurante.isEmpty() ? 0.0 : reviewsHoyRestaurante.stream().mapToInt(Review::getPuntaje).average().orElse(0.0);

            model.addAttribute("platos", platos);
            model.addAttribute("categoriaActiva", categoriaActiva);
            model.addAttribute("reviews", reviewRepository.findByRestauranteId(restaurante.getId()));
            model.addAttribute("promedioHoyPorPlato", promedioHoyPorPlato);
            model.addAttribute("puntuacionDiaRestaurante", puntuacionDiaRestaurante);
        });
        return "restaurante-detalle"; // Nombre de la plantilla HTML
    }
}