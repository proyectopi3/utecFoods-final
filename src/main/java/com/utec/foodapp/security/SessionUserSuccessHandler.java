package com.utec.foodapp.security;

import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SessionUserSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        String email = null;
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        }

        if (email != null) {
            usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                HttpSession session = request.getSession(true);
                session.setAttribute("usuarioId", usuario.getId());
                session.setAttribute("usuarioEmail", usuario.getEmail());
            });
        }

        // Redirigir a home por defecto
        response.sendRedirect(request.getContextPath() + "/");
    }
}