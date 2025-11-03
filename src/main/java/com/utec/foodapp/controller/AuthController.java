package com.utec.foodapp.controller;

import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @PostMapping("/login")
    public String doLogin(@RequestParam("username") String email,
                          @RequestParam("password") String password,
                          @RequestParam(value = "redirect", required = false) String redirect,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent() && password != null && password.equals(usuarioOpt.get().getPassword())) {
            Usuario usuario = usuarioOpt.get();
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioEmail", usuario.getEmail());
            redirectAttributes.addFlashAttribute("mensaje", "Has iniciado sesión correctamente.");
            if (redirect != null && !redirect.isBlank()) {
                return "redirect:" + redirect;
            }
            return "redirect:/";
        }
        redirectAttributes.addFlashAttribute("error", "Usuario o contraseña incorrectos.");
        String loginUrl = "/login" + (redirect != null && !redirect.isBlank() ? ("?redirect=" + redirect) : "");
        return "redirect:" + loginUrl;
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        try { session.invalidate(); } catch (Exception ignored) {}
        redirectAttributes.addFlashAttribute("logout", "1");
        return "redirect:/login";
    }
}