package com.utec.foodapp.controller;

import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.model.RolUsuario;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.service.MailService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequestMapping
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MailService mailService;

    private static final ConcurrentHashMap<String, Long> resetByToken = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> expiryByToken = new ConcurrentHashMap<>();

    @PostMapping("/login")
    public String doLogin(@RequestParam("username") String email,
                          @RequestParam("password") String password,
                          @RequestParam(value = "redirect", required = false) String redirect,
                          @RequestParam(value = "tipoAcceso", required = false) String tipoAcceso,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            String storedPassword = usuario.getPassword();
            boolean matches = false;

            if (password != null && storedPassword != null) {
                boolean isBCrypt = storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$");
                if (isBCrypt) {
                    matches = passwordEncoder.matches(password, storedPassword);
                } else {
                    matches = password.equals(storedPassword);
                }
            }

            if (!matches) {
                redirectAttributes.addFlashAttribute("error", "Usuario o contraseña incorrectos.");
                String loginUrl = "/login" + (redirect != null && !redirect.isBlank() ? ("?redirect=" + redirect) : "");
                return "redirect:" + loginUrl;
            }

            String modo = (tipoAcceso == null || tipoAcceso.isBlank()) ? "usuario" : tipoAcceso.toLowerCase();
            boolean esEstudiante = usuario.getRol() == RolUsuario.ESTUDIANTE;
            boolean esAdmin = usuario.getRol() == RolUsuario.RESTAURANTE_ADMIN || usuario.getRol() == RolUsuario.SUPER_ADMIN;

            // Validación por tipo de acceso seleccionado
            if ("usuario".equals(modo) && !esEstudiante) {
                redirectAttributes.addFlashAttribute("error", "Este acceso es solo para estudiantes. Cambia a 'Restaurante' para cuentas admin.");
                String loginUrlErr = "/login" + (redirect != null && !redirect.isBlank() ? ("?redirect=" + redirect) : "");
                return "redirect:" + loginUrlErr;
            } else if ("restaurante".equals(modo) && !esAdmin) {
                redirectAttributes.addFlashAttribute("error", "Este acceso es solo para administradores de restaurante o superadmin.");
                String loginUrlErr = "/login" + (redirect != null && !redirect.isBlank() ? ("?redirect=" + redirect) : "");
                return "redirect:" + loginUrlErr;
            }
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioEmail", usuario.getEmail());
            redirectAttributes.addFlashAttribute("mensaje", "Has iniciado sesión correctamente.");
            if (redirect != null && !redirect.isBlank()) {
                return "redirect:" + redirect;
            }
            return "redirect:/";
        } else {
            redirectAttributes.addFlashAttribute("error", "Usuario o contraseña incorrectos.");
            String loginUrl = "/login" + (redirect != null && !redirect.isBlank() ? ("?redirect=" + redirect) : "");
            return "redirect:" + loginUrl;
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        try { session.invalidate(); } catch (Exception ignored) {}
        redirectAttributes.addFlashAttribute("logout", "1");
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam("email") String email,
                             @RequestParam("password") String password,
                             @RequestParam(value = "tipoAcceso", required = false) String tipoAcceso,
                             RedirectAttributes redirectAttributes) {
        String modo = (tipoAcceso == null || tipoAcceso.isBlank()) ? "usuario" : tipoAcceso.toLowerCase();
        boolean registrarComoAdmin = "restaurante".equals(modo);

        if (!registrarComoAdmin) {
            if (email == null || !email.toLowerCase().endsWith("@utec.edu.pe")) {
                redirectAttributes.addFlashAttribute("error", "Para cuentas de estudiante usa tu correo @utec.edu.pe.");
                return "redirect:/register";
            }
        }

        Optional<Usuario> existente = usuarioRepository.findByEmail(email);
        if (existente.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "El email ya está registrado.");
            return "redirect:/register";
        }

        Usuario nuevo = new Usuario();
        nuevo.setEmail(email);
        nuevo.setPassword(passwordEncoder.encode(password));
        nuevo.setRol(registrarComoAdmin ? RolUsuario.RESTAURANTE_ADMIN : RolUsuario.ESTUDIANTE);
        usuarioRepository.save(nuevo);

        redirectAttributes.addFlashAttribute("mensaje", "Cuenta creada correctamente. Ahora puedes iniciar sesión.");
        return "redirect:/login";
    }

    @PostMapping("/password/forgot")
    public String forgotPassword(@RequestParam("email") String email,
                                 HttpServletRequest request,
                                 RedirectAttributes redirectAttributes) {
        System.out.println("[Forgot] solicitud para " + email);
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isEmpty()) {
            String loginForDest = mailService.findLoginByDestination(email);
            if (loginForDest != null) {
                usuarioOpt = usuarioRepository.findByEmail(loginForDest);
            }
        }
        if (usuarioOpt.isPresent()) {
            String to = mailService.resolveRecipient(usuarioOpt.get().getEmail());
            System.out.println("[Forgot] enviar a " + to);
            String token = java.util.UUID.randomUUID().toString();
            resetByToken.put(token, usuarioOpt.get().getId());
            expiryByToken.put(token, System.currentTimeMillis() + 30 * 60 * 1000);
            String origin = request.getRequestURL().toString().replace(request.getRequestURI(), "");
            String link = origin + "/password/reset?token=" + token;
            String subject = "Recupera tu contraseña";
            String html = "<div style=\"font-family:Arial,sans-serif;max-width:500px;margin:auto\"><h2>UTEC Foods</h2><p>Solicitaste restablecer tu contraseña.</p><p><a href=\"" + link + "\" style=\"display:inline-block;padding:10px 16px;background:#0d6efd;color:#fff;text-decoration:none;border-radius:6px\">Restablecer contraseña</a></p><p style=\"margin-top:12px\">Si el botón no funciona, copia y pega este enlace:</p><p><a href=\"" + link + "\">" + link + "</a></p></div>";
            boolean sent = to != null && !to.isBlank() && mailService.sendPasswordReset(to, subject, html);
            if (!sent) {
                request.getSession().setAttribute("resetLink", link);
                redirectAttributes.addAttribute("resetLink", link);
            }
        }
        redirectAttributes.addFlashAttribute("mensaje", "Si el correo existe, te enviaremos instrucciones para restablecer tu contraseña.");
        return "redirect:/login";
    }

    @GetMapping("/password/dev-link")
    public ResponseEntity<String> devLink(@RequestParam("email") String email,
                                          HttpServletRequest request) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isEmpty()) {
            String loginForDest = mailService.findLoginByDestination(email);
            if (loginForDest != null) {
                usuarioOpt = usuarioRepository.findByEmail(loginForDest);
            }
        }
        if (usuarioOpt.isPresent()) {
            String token = java.util.UUID.randomUUID().toString();
            resetByToken.put(token, usuarioOpt.get().getId());
            expiryByToken.put(token, System.currentTimeMillis() + 30 * 60 * 1000);
            String origin = request.getRequestURL().toString().replace(request.getRequestURI(), "");
            String link = origin + "/password/reset?token=" + token;
            return ResponseEntity.ok(link);
        }
        return ResponseEntity.ok("");
    }

    @GetMapping("/dev/users")
    public ResponseEntity<String> devUsers() {
        StringBuilder sb = new StringBuilder();
        usuarioRepository.findAll().forEach(u -> sb.append(u.getEmail()).append("|rol=").append(u.getRol()).append("\n"));
        return ResponseEntity.ok(sb.toString());
    }

    @GetMapping("/dev/send")
    public ResponseEntity<String> devSend(@RequestParam("to") String to,
                                          HttpServletRequest request) {
        String origin = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        String link = origin + "/password/reset?token=" + java.util.UUID.randomUUID();
        String subject = "Recupera tu contraseña";
        String html = "<p>Resetea tu contraseña: <a href='" + link + "'>Restablecer</a></p>";
        boolean ok = mailService.sendPasswordReset(to, subject, html);
        return ResponseEntity.ok(ok ? "OK" : "FAIL");
    }

    @GetMapping("/password/reset")
    public String showReset(@RequestParam("token") String token,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Long userId = resetByToken.get(token);
        Long exp = expiryByToken.get(token);
        if (userId == null || exp == null || System.currentTimeMillis() > exp) {
            redirectAttributes.addFlashAttribute("error", "Token inválido o expirado.");
            return "redirect:/login";
        }
        model.addAttribute("token", token);
        return "password-reset";
    }

    @PostMapping("/password/reset")
    public String doReset(@RequestParam("token") String token,
                          @RequestParam("password") String password,
                          RedirectAttributes redirectAttributes) {
        Long userId = resetByToken.get(token);
        Long exp = expiryByToken.get(token);
        if (userId == null || exp == null || System.currentTimeMillis() > exp) {
            redirectAttributes.addFlashAttribute("error", "Token inválido o expirado.");
            return "redirect:/login";
        }
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(userId);
        if (usuarioOpt.isPresent()) {
            Usuario u = usuarioOpt.get();
            u.setPassword(passwordEncoder.encode(password));
            usuarioRepository.save(u);
            resetByToken.remove(token);
            expiryByToken.remove(token);
            redirectAttributes.addFlashAttribute("mensaje", "Contraseña actualizada. Inicia sesión.");
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("error", "Usuario no encontrado.");
        return "redirect:/login";
    }
}