package com.utec.foodapp.controller; 
 
import com.utec.foodapp.model.Plato;
import com.utec.foodapp.model.Restaurante; 
import com.utec.foodapp.model.Usuario; 
import com.utec.foodapp.repository.PedidoRepository;
import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.repository.RestauranteRepository; 
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired; 
 
import org.springframework.stereotype.Controller; 
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping; 
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Optional;
 
@Controller 
@RequestMapping("/admin") 
public class AdminRestauranteController { 
 
    @Autowired 
    private RestauranteRepository restauranteRepository; 
 
    @Autowired 
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PlatoRepository platoRepository;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired 
    private PedidoService pedidoService;

    /**
     * Obtiene el restaurante asociado al administrador actualmente autenticado
     * usando el usuarioId almacenado en sesión.
     */
    private Restaurante obtenerRestauranteActual(HttpSession session) {
        try {
            Object usuarioIdObj = session.getAttribute("usuarioId");
            if (usuarioIdObj == null) return null;
            Long usuarioId = Long.valueOf(usuarioIdObj.toString());
            Usuario admin = usuarioRepository.findById(usuarioId).orElse(null);
            if (admin == null) return null;
            return restauranteRepository.findByAdmin(admin).orElse(null);
        } catch (Exception ignored) {
            return null;
        }
    }

    @GetMapping("/dashboard") 
    public String dashboard(Model model, HttpSession session) { 
        Restaurante restaurante = obtenerRestauranteActual(session);
        model.addAttribute("restaurante", restaurante);
        return "admin-dashboard"; 
    }
    
    @GetMapping("/menu")
    public String listarPlatos(Model model,
                               HttpSession session,
                               @RequestParam(value = "categoria", required = false) com.utec.foodapp.model.CategoriaPlato categoria) {
        Restaurante restaurante = obtenerRestauranteActual(session);
        java.util.List<com.utec.foodapp.model.Plato> platos = java.util.Collections.emptyList();
        boolean esPiatto = restaurante != null && restaurante.getNombre() != null && restaurante.getNombre().equalsIgnoreCase("Piatto");
        if (restaurante != null) {
            if (esPiatto && categoria != null) {
                platos = platoRepository.findByRestauranteIdAndCategoria(restaurante.getId(), categoria);
            } else {
                platos = platoRepository.findByRestauranteId(restaurante.getId());
            }
        }
        model.addAttribute("restaurante", restaurante);
        model.addAttribute("platos", platos);
        model.addAttribute("esPiatto", esPiatto);
        model.addAttribute("categorias", java.util.Arrays.asList(com.utec.foodapp.model.CategoriaPlato.values()));
        model.addAttribute("categoriaSeleccionada", categoria);
        return "admin-menu";
    }
    
    @GetMapping("/menu/nuevo")
    public String mostrarFormularioNuevoPlato(Model model, HttpSession session) {
        model.addAttribute("plato", new Plato());
        Restaurante restaurante = obtenerRestauranteActual(session);
        model.addAttribute("restaurante", restaurante);
        return "admin-menu-form";
    }
    
    @PostMapping("/menu/guardar")
    public String guardarPlato(@ModelAttribute Plato plato,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        Restaurante restaurante = obtenerRestauranteActual(session);
        if (restaurante != null) {
            plato.setRestaurante(restaurante);
            platoRepository.save(plato);
            redirectAttributes.addFlashAttribute("mensaje", "Plato guardado exitosamente");
        } else {
            redirectAttributes.addFlashAttribute("error", "No hay restaurante disponible para asociar el plato.");
        }
        return "redirect:/admin/menu";
    }
    
    @GetMapping("/pedidos")
    public String listarPedidos(Model model, HttpSession session) {
        Restaurante restaurante = obtenerRestauranteActual(session);
        if (restaurante == null) {
            return "redirect:/login?redirect=/admin/pedidos";
        }
        model.addAttribute("restaurante", restaurante);
        model.addAttribute("pedidos", pedidoRepository.findByRestauranteIdOrderByFechaCreacionAsc(restaurante.getId()));
        return "admin-pedidos";
    }
    
    @PostMapping("/pedido/confirmar/{id}")
    public String confirmarPedido(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.confirmarPedido(id);
            redirectAttributes.addFlashAttribute("mensaje", "Pedido confirmado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al confirmar el pedido: " + e.getMessage());
        }
        return "redirect:/admin/pedidos";
    }
    
    @PostMapping("/pedido/rechazar/{id}")
    public String rechazarPedido(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.rechazarPedido(id);
            redirectAttributes.addFlashAttribute("mensaje", "Pedido rechazado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al rechazar el pedido: " + e.getMessage());
        }
        return "redirect:/admin/pedidos";
    }

    @GetMapping("/perfil")
    public String verPerfil(Model model, HttpSession session) {
        Restaurante restaurante = obtenerRestauranteActual(session);
        model.addAttribute("restaurante", restaurante);
        return "admin-perfil";
    }

    @PostMapping("/perfil/guardar")
    public String guardarPerfil(@ModelAttribute Restaurante form,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        Restaurante restaurante = obtenerRestauranteActual(session);
        if (restaurante != null) {
            if (form.getNombre() != null) {
                Optional<Restaurante> existente = restauranteRepository.findByNombreIgnoreCase(form.getNombre().trim());
                if (existente.isPresent() && !existente.get().getId().equals(restaurante.getId())) {
                    redirectAttributes.addFlashAttribute("error", "Ya existe un restaurante con el nombre '" + form.getNombre() + "'. Usa un nombre único.");
                    return "redirect:/admin/perfil";
                }
            }
            restaurante.setNombre(form.getNombre());
            restaurante.setDireccion(form.getDireccion());
            restaurante.setHorarioAtencion(form.getHorarioAtencion());
            restaurante.setLatitud(form.getLatitud());
            restaurante.setLongitud(form.getLongitud());
            restauranteRepository.save(restaurante);
            redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado exitosamente");
        }
        return "redirect:/admin/dashboard";
    }
    
    @GetMapping("/menu/editar/{id}")
    public String editarPlato(@PathVariable Long id, Model model, HttpSession session) {
        // Cargar el plato a editar
        Optional<Plato> platoOpt = platoRepository.findById(id);
        if (platoOpt.isPresent()) {
            model.addAttribute("plato", platoOpt.get());
            Restaurante restaurante = obtenerRestauranteActual(session);
            model.addAttribute("restaurante", restaurante);
            return "admin-menu-form";
        }
        return "redirect:/admin/menu";
    }

    @PostMapping("/menu/eliminar/{id}")
    public String eliminarPlato(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            platoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("mensaje", "Plato eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el plato: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    // Eliminar todos los platos marcados como Menú Semanal del restaurante actual
    @PostMapping("/menu/semana/reset")
    public String resetMenuSemanal(RedirectAttributes redirectAttributes, HttpSession session) {
        Restaurante restaurante = obtenerRestauranteActual(session);
        if (restaurante == null) {
            redirectAttributes.addFlashAttribute("error", "No hay restaurante activo para limpiar el menú semanal.");
            return "redirect:/admin/menu";
        }
        try {
            java.util.List<com.utec.foodapp.model.Plato> semanales = platoRepository.findByRestauranteIdAndMenuSemanalTrue(restaurante.getId());
            platoRepository.deleteAll(semanales);
            redirectAttributes.addFlashAttribute("mensaje", "Menú semanal eliminado (" + semanales.size() + " platos)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el menú semanal: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }
}
