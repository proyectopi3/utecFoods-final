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
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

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
            if (query.equalsIgnoreCase("Minimarkets") || query.equalsIgnoreCase("Minimarket")) {
                restaurantes = restauranteRepository.findByTipo(com.utec.foodapp.model.TipoRestaurante.MINIMARKET);
            } else if (query.equalsIgnoreCase("Restaurantes") || query.equalsIgnoreCase("Restaurante")) {
                restaurantes = restauranteRepository.findByTipo(com.utec.foodapp.model.TipoRestaurante.RESTAURANTE);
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
        // Calcular destacados por promedio de reviews (top 4)
        java.util.List<com.utec.foodapp.model.Restaurante> destacados = new java.util.ArrayList<>(restaurantesUnicos);
        try {
            destacados.sort((a, b) -> {
                var ra = reviewRepository.findByRestauranteId(a.getId());
                var rb = reviewRepository.findByRestauranteId(b.getId());
                double pa = ra.isEmpty() ? 0.0 : ra.stream().mapToInt(com.utec.foodapp.model.Review::getPuntaje).average().orElse(0.0);
                double pb = rb.isEmpty() ? 0.0 : rb.stream().mapToInt(com.utec.foodapp.model.Review::getPuntaje).average().orElse(0.0);
                return Double.compare(pb, pa); // descendente
            });
            if (destacados.size() > 4) {
                destacados = destacados.subList(0, 4);
            }
        } catch (Exception ignored) {}

        // Mostrar siempre la lista general
        model.addAttribute("restaurantes", restaurantesUnicos);
        // Destacados: solo en Home (sin query) o cuando la query sea "Destacados"
        boolean mostrarDestacados = (query == null || query.isBlank() || "Destacados".equalsIgnoreCase(query));
        if (!mostrarDestacados) {
            destacados = java.util.Collections.emptyList();
        }
        model.addAttribute("restaurantesDestacados", destacados);
        model.addAttribute("query", q);
        return "index";
    }

    // Rutas amigables para categorías principales: redirigen con query
    @GetMapping("/restaurantes")
    public String verRestaurantes() {
        return "redirect:/?q=Restaurantes";
    }

    @GetMapping("/minimarkets")
    public String verMinimarkets() {
        return "redirect:/?q=Minimarkets";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/favoritos")
    public String favoritos(Model model, HttpSession session, Authentication authentication) {
        // Permitir ver favoritos solo a usuarios autenticados; otros verán la vista con aviso
        java.util.List<Long> ids = null;
        try {
            Object o = session.getAttribute("favoritosIds");
            if (o instanceof java.util.List) {
                //noinspection unchecked
                ids = (java.util.List<Long>) o;
            }
        } catch (Exception ignored) {}
        java.util.List<com.utec.foodapp.model.Restaurante> favoritos = java.util.Collections.emptyList();
        if (ids != null && !ids.isEmpty()) {
            try {
                favoritos = restauranteRepository.findAllById(ids);
            } catch (Exception ignored) {}
        }
        model.addAttribute("favoritos", favoritos);
        return "favoritos";
    }

    // Añadir favorito vía GET para evitar problemas de autenticación con POST en dev
    @GetMapping("/favoritos/add/{id}")
    public String addFavorito(@PathVariable Long id, HttpSession session, Authentication authentication) {
        // Solo estudiantes pueden añadir favoritos
        boolean esEstudiante = false;
        if (authentication != null && authentication.isAuthenticated()) {
            for (GrantedAuthority ga : authentication.getAuthorities()) {
                if (ga.getAuthority() != null && ga.getAuthority().equals("ESTUDIANTE")) {
                    esEstudiante = true;
                    break;
                }
            }
        }
        if (!esEstudiante) {
            // Si no está autenticado, lo llevamos a login; si es otro rol, redirigimos a /favoritos
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login?redirect=/favoritos";
            }
            return "redirect:/favoritos";
        }
        java.util.List<Long> ids;
        Object o = session.getAttribute("favoritosIds");
        if (o instanceof java.util.List) {
            //noinspection unchecked
            ids = (java.util.List<Long>) o;
        } else {
            ids = new java.util.ArrayList<>();
        }
        if (id != null && !ids.contains(id)) {
            ids.add(id);
        }
        session.setAttribute("favoritosIds", ids);
        return "redirect:/favoritos";
    }

    @GetMapping("/promociones")
    public String promociones(Model model) {
        // Construir promociones dinámicas: para cada restaurante disponible, tomar el plato de menor precio
        java.util.List<com.utec.foodapp.dto.PromocionDTO> promos = new java.util.ArrayList<>();
        try {
            java.util.List<com.utec.foodapp.model.Restaurante> restaurantes = restauranteRepository.findAll();
            for (com.utec.foodapp.model.Restaurante r : restaurantes) {
                java.util.List<com.utec.foodapp.model.Plato> platos = java.util.Collections.emptyList();
                try {
                    platos = platoRepository.findByRestauranteId(r.getId());
                } catch (Exception ignored) {}
                if (platos == null || platos.isEmpty()) continue;

                com.utec.foodapp.model.Plato masBarato = null;
                Double precioMin = null;
                for (com.utec.foodapp.model.Plato p : platos) {
                    Double precio = null;
                    try { precio = p.getPrecio(); } catch (Exception ignored) {}
                    if (precio == null) continue;
                    if (precioMin == null || precio < precioMin) {
                        precioMin = precio;
                        masBarato = p;
                    }
                }
                if (masBarato == null) continue; // no hay precios válidos

                String anchor = (precioMin != null && precioMin <= 12.0) ? "menu-dia" : "carta";
                promos.add(new com.utec.foodapp.dto.PromocionDTO(
                        r.getId(),
                        r.getNombre(),
                        masBarato.getNombre(),
                        java.math.BigDecimal.valueOf(precioMin),
                        anchor
                ));
            }
            // Limitar a 6 promociones para no saturar la UI
            if (promos.size() > 6) {
                promos = promos.subList(0, 6);
            }
        } catch (Exception e) {
            System.err.println("[HomeController] Error construyendo promociones: " + e.getMessage());
        }
        model.addAttribute("promociones", promos);
        return "promociones";
    }

    @GetMapping("/mapa")
    public String mapa(Model model) {
        try {
            java.util.List<com.utec.foodapp.model.Restaurante> restaurantes = restauranteRepository.findAll();
            model.addAttribute("restaurantes", restaurantes);
        } catch (Exception e) {
            model.addAttribute("restaurantes", java.util.Collections.emptyList());
        }
        return "mapa";
    }

    // Nueva ruta /mapas que reutiliza la misma vista y datos
    @GetMapping("/mapas")
    public String mapas(Model model) {
        try {
            java.util.List<com.utec.foodapp.model.Restaurante> restaurantes = restauranteRepository.findAll();
            model.addAttribute("restaurantes", restaurantes);
        } catch (Exception e) {
            model.addAttribute("restaurantes", java.util.Collections.emptyList());
        }
        return "mapa";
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
        // Exponer flag simple a la vista para evitar depender de ID o comparaciones repetidas
        model.addAttribute("esPiatto", esPiatto);
        if (esPiatto && categoriaParam != null && !categoriaParam.isBlank()) {
            try {
                categoria = CategoriaPlato.valueOf(categoriaParam.trim().toUpperCase().replace('-', '_'));
                categoriaActiva = categoria.name();
            } catch (IllegalArgumentException ignored) {
                categoria = null; // parámetro inválido: se ignora y se muestran todos
            }
        }

        // Vista activa para Piatto: menu/carta/todos
        if (esPiatto) {
            if (vistaParam != null && !vistaParam.isBlank()) {
                String v = vistaParam.trim().toLowerCase(java.util.Locale.ROOT);
                if (v.equals("menu") || v.equals("carta") || v.equals("todos")) {
                    vistaActiva = v;
                }
            } else {
                // Por defecto al entrar a Piatto sin parámetro 'vista', mostrar solo el Menú del Día
                vistaActiva = "menu";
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
    public String verPiatto(@RequestParam(value = "vista", required = false) String vista) {
        return restauranteRepository.findByNombreIgnoreCase("Piatto")
                .map(r -> {
                    String base = "redirect:/restaurante/" + r.getId();
                    if (vista != null && !vista.isBlank()) {
                        String v = vista.trim().toLowerCase(java.util.Locale.ROOT);
                        if (v.equals("menu") || v.equals("carta") || v.equals("todos")) {
                            return base + "?vista=" + v;
                        }
                    }
                    return base;
                })
                .orElse("redirect:/");
    }

    // Redirección por nombre amigable: toma el primer resultado que coincida (contiene, ignore case)
    @GetMapping("/restaurante/por-nombre")
    public String verRestaurantePorNombre(@RequestParam("nombre") String nombre,
                                          @RequestParam(value = "anchor", required = false) String anchor) {
        try {
            java.util.List<com.utec.foodapp.model.Restaurante> lista = restauranteRepository.findByNombreContainingIgnoreCase(nombre);
            if (lista != null && !lista.isEmpty()) {
                Long id = lista.get(0).getId();
                String fragment = (anchor != null && !anchor.isBlank()) ? ("#" + anchor.trim()) : "";
                return "redirect:/restaurante/" + id + fragment;
            }
        } catch (Exception ignored) {}
        return "redirect:/?q=" + (nombre != null ? nombre : "Restaurantes");
    }
}