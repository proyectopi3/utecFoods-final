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
import org.springframework.security.core.annotation.AuthenticationPrincipal; 
import org.springframework.security.core.userdetails.UserDetails; 
import org.springframework.stereotype.Controller; 
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping; 
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) { 
        // 1. Obtener el usuario logueado desde la BD 
        usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> { 
            // 2. Buscar el restaurante asociado a ese usuario 
            restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> { 
                // 3. Pasar el restaurante a la vista (HTML) 
                model.addAttribute("restaurante", restaurante); 
            }); 
        }); 
 
        return "admin-dashboard"; 
    }
    
    @GetMapping("/menu")
    public String listarPlatos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Obtener el usuario logueado
        usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
            // Buscar el restaurante asociado a ese usuario
            restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> {
                // Obtener los platos del restaurante
                List<Plato> platos = platoRepository.findByRestauranteId(restaurante.getId());
                
                // Pasar datos al modelo
                model.addAttribute("restaurante", restaurante);
                model.addAttribute("platos", platos);
            });
        });
        
        return "admin-menu";
    }
    
    @GetMapping("/menu/nuevo")
    public String mostrarFormularioNuevoPlato(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Crear un nuevo plato vacío
        model.addAttribute("plato", new Plato());
        
        // Obtener el restaurante para mostrar su nombre en la vista
        usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
            restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> {
                model.addAttribute("restaurante", restaurante);
            });
        });
        
        return "admin-menu-form";
    }
    
    @PostMapping("/menu/guardar")
    public String guardarPlato(@ModelAttribute Plato plato, 
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        
        // Obtener el restaurante del admin logueado
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(userDetails.getUsername());
        if (usuarioOpt.isPresent()) {
            Optional<Restaurante> restauranteOpt = restauranteRepository.findByAdmin(usuarioOpt.get());
            if (restauranteOpt.isPresent()) {
                // Asignar el restaurante al plato
                plato.setRestaurante(restauranteOpt.get());
                
                // Guardar el plato
                platoRepository.save(plato);
                
                redirectAttributes.addFlashAttribute("mensaje", "Plato guardado exitosamente");
            }
        }
        
        return "redirect:/admin/menu";
    }
    
    @GetMapping("/pedidos")
    public String listarPedidos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Obtener el usuario logueado
        usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
            // Buscar el restaurante asociado a ese usuario
            restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> {
                // Obtener los pedidos del restaurante ordenados por fecha
                model.addAttribute("restaurante", restaurante);
                model.addAttribute("pedidos", pedidoRepository.findByRestauranteIdOrderByFechaCreacionAsc(restaurante.getId()));
            });
        });
        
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
    public String verPerfil(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
            restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> {
                model.addAttribute("restaurante", restaurante);
            });
        });
        return "admin-perfil";
    }

    @PostMapping("/perfil/guardar")
    public String guardarPerfil(@ModelAttribute Restaurante form,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(userDetails.getUsername());
        if (usuarioOpt.isPresent()) {
            Optional<Restaurante> restauranteOpt = restauranteRepository.findByAdmin(usuarioOpt.get());
            if (restauranteOpt.isPresent()) {
                Restaurante restaurante = restauranteOpt.get();
                restaurante.setNombre(form.getNombre());
                restaurante.setDireccion(form.getDireccion());
                restaurante.setHorarioAtencion(form.getHorarioAtencion());
                restaurante.setLatitud(form.getLatitud());
                restaurante.setLongitud(form.getLongitud());
                restauranteRepository.save(restaurante);
                redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado exitosamente");
            }
        }
        return "redirect:/admin/dashboard";
    }
    
    @GetMapping("/menu/editar/{id}")
    public String editarPlato(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Cargar el plato a editar
        Optional<Plato> platoOpt = platoRepository.findById(id);
        if (platoOpt.isPresent()) {
            model.addAttribute("plato", platoOpt.get());
            // Cargar el restaurante para título de la vista
            usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
                restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> {
                    model.addAttribute("restaurante", restaurante);
                });
            });
            return "admin-menu-form";
        }
        return "redirect:/admin/menu";
    }

    @PostMapping("/menu/eliminar/{id}")
    public String eliminarPlato(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        try {
            platoRepository.findById(id).ifPresent(plato -> {
                // Validar que el plato pertenece al restaurante del admin
                usuarioRepository.findByEmail(userDetails.getUsername()).ifPresent(usuario -> {
                    restauranteRepository.findByAdmin(usuario).ifPresent(restaurante -> {
                        if (plato.getRestaurante().getId().equals(restaurante.getId())) {
                            platoRepository.deleteById(id);
                        }
                    });
                });
            });
            redirectAttributes.addFlashAttribute("mensaje", "Plato eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el plato: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }
}