package com.utec.foodapp.controller;

import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.repository.RestauranteRepository;
import com.utec.foodapp.repository.ReviewRepository;
import com.utec.foodapp.model.CategoriaPlato;
import com.utec.foodapp.model.DiaSemana;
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
        // Deduplicar por nombre (ignorando mayúsculas/minúsculas)
        java.util.Map<String, com.utec.foodapp.model.Restaurante> unicos = new java.util.LinkedHashMap<>();
        for (com.utec.foodapp.model.Restaurante r : restaurantes) {
            String key = r.getNombre() != null ? r.getNombre().trim().toLowerCase(java.util.Locale.ROOT) : "";
            // Mantener el primero encontrado para ese nombre
            unicos.putIfAbsent(key, r);
        }
        java.util.List<com.utec.foodapp.model.Restaurante> restaurantesUnicos = new java.util.ArrayList<>(unicos.values());
        model.addAttribute("restaurantes", restaurantesUnicos);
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
                                 @RequestParam(value = "categoria", required = false) String categoriaParam,
                                 @RequestParam(value = "vista", required = false) String vistaParam) {
        try {
            var restauranteOpt = restauranteRepository.findById(id);
            if (restauranteOpt.isEmpty()) {
                // Si el restaurante no existe, volvemos al inicio en lugar de provocar un 500
                return "redirect:/";
            }
            var restaurante = restauranteOpt.get();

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
        String vistaActiva = null;
        boolean esPiatto = nombre.equalsIgnoreCase("Piatto");
        if (esPiatto && categoriaParam != null && !categoriaParam.isBlank()) {
            try {
                categoria = CategoriaPlato.valueOf(categoriaParam.trim().toUpperCase().replace('-', '_'));
                categoriaActiva = categoria.name();
            } catch (IllegalArgumentException ignored) {
                categoria = null; // parámetro inválido: se ignora y se muestran todos
            }
        }

        // Vista activa para Piatto: menu/carta/todos
        if (esPiatto && vistaParam != null && !vistaParam.isBlank()) {
            String v = vistaParam.trim().toLowerCase(java.util.Locale.ROOT);
            if (v.equals("menu") || v.equals("carta") || v.equals("todos")) {
                vistaActiva = v;
            }
        }

        java.util.List<com.utec.foodapp.model.Plato> platos;
        try {
            platos = (categoria == null)
                    ? platoRepository.findByRestauranteId(restaurante.getId())
                    : platoRepository.findByRestauranteIdAndCategoria(restaurante.getId(), categoria);
        } catch (Exception e) {
            System.err.println("[HomeController] Error obteniendo platos: " + e.getMessage());
            platos = new java.util.ArrayList<>();
        }

        // Preparar listas segmentadas para no-Piatto (menú del día y carta)
        java.util.List<com.utec.foodapp.model.Plato> platosMenuDia = new java.util.ArrayList<>();
        java.util.List<com.utec.foodapp.model.Plato> platosCarta = new java.util.ArrayList<>();
        try {
            for (com.utec.foodapp.model.Plato p : platos) {
                Double precio = null;
                try {
                    // En algunos modelos precio puede ser primitivo; aseguramos caja segura
                    precio = p.getPrecio();
                } catch (Exception ignored) {}
                if (precio != null) {
                    if (precio <= 12.0) {
                        platosMenuDia.add(p);
                    }
                    if (precio >= 15.0) {
                        platosCarta.add(p);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[HomeController] Error segmentando platos: " + e.getMessage());
        }

        // Cálculo de puntuación del día (por plato y general del restaurante)
        LocalDate hoy = LocalDate.now();
        // Determinar día actual para Piatto (Menú de Hoy)
        DiaSemana diaHoy;
        switch (hoy.getDayOfWeek()) {
            case MONDAY -> diaHoy = DiaSemana.LUNES;
            case TUESDAY -> diaHoy = DiaSemana.MARTES;
            case WEDNESDAY -> diaHoy = DiaSemana.MIERCOLES;
            case THURSDAY -> diaHoy = DiaSemana.JUEVES;
            case FRIDAY -> diaHoy = DiaSemana.VIERNES;
            case SATURDAY -> diaHoy = DiaSemana.SABADO;
            default -> diaHoy = DiaSemana.LUNES;
        }
        model.addAttribute("diaHoy", diaHoy);
        Map<Long, Double> promedioHoyPorPlato = new HashMap<>();
        double puntuacionDiaRestaurante = 0.0;
        try {
            for (com.utec.foodapp.model.Plato p : platos) {
                var reviewsPlatoHoy = reviewRepository.findByPlatoIdAndFecha(p.getId(), hoy);
                double promedio = reviewsPlatoHoy.isEmpty() ? 0.0 : reviewsPlatoHoy.stream().mapToInt(Review::getPuntaje).average().orElse(0.0);
                promedioHoyPorPlato.put(p.getId(), promedio);
            }
            var reviewsHoyRestaurante = reviewRepository.findByRestauranteIdAndFecha(restaurante.getId(), hoy);
            puntuacionDiaRestaurante = reviewsHoyRestaurante.isEmpty() ? 0.0 : reviewsHoyRestaurante.stream().mapToInt(Review::getPuntaje).average().orElse(0.0);
        } catch (Exception e) {
            System.err.println("[HomeController] Error calculando puntuaciones: " + e.getMessage());
        }

        model.addAttribute("platos", platos);
        model.addAttribute("platosMenuDia", platosMenuDia);
        model.addAttribute("platosCarta", platosCarta);
        model.addAttribute("categoriaActiva", categoriaActiva);
        model.addAttribute("reviews", reviewRepository.findByRestauranteId(restaurante.getId()));
        model.addAttribute("promedioHoyPorPlato", promedioHoyPorPlato);
        model.addAttribute("puntuacionDiaRestaurante", puntuacionDiaRestaurante);

        // Menú semanal dinámico (si el restaurante decide usarlo)
            java.util.Map<DiaSemana, java.util.List<com.utec.foodapp.model.Plato>> menuPorDia = new java.util.EnumMap<>(DiaSemana.class);
            for (DiaSemana d : DiaSemana.values()) {
                menuPorDia.put(d, new java.util.ArrayList<>());
            }
            try {
                java.util.List<com.utec.foodapp.model.Plato> menuSemanal = platoRepository.findByRestauranteIdAndMenuSemanalTrue(restaurante.getId());
                for (com.utec.foodapp.model.Plato p : menuSemanal) {
                    if (p.getDiaSemana() != null) {
                        menuPorDia.get(p.getDiaSemana()).add(p);
                    }
                }
            } catch (Exception e) {
                System.err.println("[HomeController] Error construyendo menú semanal: " + e.getMessage());
            }
            model.addAttribute("menuPorDia", menuPorDia);
            // Lista del menú de hoy completa (todas las categorías)
            java.util.List<com.utec.foodapp.model.Plato> menuHoy = new java.util.ArrayList<>();
            try {
                java.util.List<com.utec.foodapp.model.Plato> hoyLista = menuPorDia.get(diaHoy);
                if (hoyLista != null) menuHoy.addAll(hoyLista);
            } catch (Exception ignored) {}
            model.addAttribute("menuHoy", menuHoy);
            model.addAttribute("vistaActiva", vistaActiva);
            return "restaurante-detalle"; // Nombre de la plantilla HTML
        } catch (Exception e) {
            System.err.println("[HomeController] Error general en verRestaurante: " + e.getMessage());
            // Fallback seguro de modelo para evitar error.html
            com.utec.foodapp.model.Restaurante restauranteFallback = new com.utec.foodapp.model.Restaurante();
            restauranteFallback.setNombre("Restaurante");
            restauranteFallback.setDireccion("Por definir");
            model.addAttribute("restaurante", restauranteFallback);
            model.addAttribute("platos", new java.util.ArrayList<>());
            model.addAttribute("platosMenuDia", new java.util.ArrayList<>());
            model.addAttribute("platosCarta", new java.util.ArrayList<>());
            model.addAttribute("categoriaActiva", null);
            model.addAttribute("reviews", new java.util.ArrayList<com.utec.foodapp.model.Review>());
            model.addAttribute("promedioHoyPorPlato", new java.util.HashMap<Long, Double>());
            model.addAttribute("puntuacionDiaRestaurante", 0.0);
            java.util.Map<com.utec.foodapp.model.DiaSemana, java.util.List<com.utec.foodapp.model.Plato>> menuPorDiaFallback = new java.util.EnumMap<>(com.utec.foodapp.model.DiaSemana.class);
            for (com.utec.foodapp.model.DiaSemana d : com.utec.foodapp.model.DiaSemana.values()) {
                menuPorDiaFallback.put(d, new java.util.ArrayList<>());
            }
            model.addAttribute("menuPorDia", menuPorDiaFallback);
            return "restaurante-detalle";
        }
    }

    // Ruta de conveniencia para acceder directamente al menú de Piatto
    @GetMapping("/piatto")
    public String verPiatto() {
        return restauranteRepository.findByNombreIgnoreCase("Piatto")
                .map(r -> "redirect:/restaurante/" + r.getId())
                .orElse("redirect:/");
    }
}