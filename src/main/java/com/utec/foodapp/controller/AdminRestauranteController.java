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
 
    @GetMapping("/dashboard") 
    public String dashboard(Model model) { 
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
        model.addAttribute("restaurante", restaurante);
        return "admin-dashboard"; 
    }
    
    @GetMapping("/menu")
    public String listarPlatos(Model model) {
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
        java.util.List<com.utec.foodapp.model.Plato> platos = restaurante != null
                ? platoRepository.findByRestauranteId(restaurante.getId())
                : java.util.Collections.emptyList();
        model.addAttribute("restaurante", restaurante);
        model.addAttribute("platos", platos);
        return "admin-menu";
    }
    
    @GetMapping("/menu/nuevo")
    public String mostrarFormularioNuevoPlato(Model model) {
        model.addAttribute("plato", new Plato());
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
        model.addAttribute("restaurante", restaurante);
        return "admin-menu-form";
    }
    
    @PostMapping("/menu/guardar")
    public String guardarPlato(@ModelAttribute Plato plato,
                               RedirectAttributes redirectAttributes) {
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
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
        Object usuarioIdObj = session.getAttribute("usuarioId");
        if (usuarioIdObj == null) {
            return "redirect:/login?redirect=/admin/pedidos";
        }

        Long usuarioId = Long.valueOf(usuarioIdObj.toString());
        Usuario admin = usuarioRepository.findById(usuarioId).orElse(null);
        Restaurante restaurante = null;
        if (admin != null) {
            restaurante = restauranteRepository.findByAdmin(admin).orElse(null);
        }

        model.addAttribute("restaurante", restaurante);
        model.addAttribute("pedidos", restaurante != null
                ? pedidoRepository.findByRestauranteIdOrderByFechaCreacionAsc(restaurante.getId())
                : java.util.Collections.emptyList());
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
    public String verPerfil(Model model) {
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
        model.addAttribute("restaurante", restaurante);
        return "admin-perfil";
    }

    @PostMapping("/perfil/guardar")
    public String guardarPerfil(@ModelAttribute Restaurante form,
                                RedirectAttributes redirectAttributes) {
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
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
    public String editarPlato(@PathVariable Long id, Model model) {
        // Cargar el plato a editar
        Optional<Plato> platoOpt = platoRepository.findById(id);
        if (platoOpt.isPresent()) {
            model.addAttribute("plato", platoOpt.get());
            Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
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
    public String resetMenuSemanal(RedirectAttributes redirectAttributes) {
        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElse(null);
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