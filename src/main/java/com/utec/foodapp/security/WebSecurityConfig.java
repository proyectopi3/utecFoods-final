package com.utec.foodapp.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private SessionUserSuccessHandler sessionUserSuccessHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                // Navegación pública: permitir todas las solicitudes GET (excepto /admin/**)
                .requestMatchers(HttpMethod.GET, "/admin/**").hasAuthority("RESTAURANTE_ADMIN")
                // Favoritos sólo para estudiantes
                .requestMatchers(HttpMethod.GET, "/favoritos/**").hasAuthority("ESTUDIANTE")
                .requestMatchers(HttpMethod.GET, "/**").permitAll()
                // Registro público
                .requestMatchers(HttpMethod.POST, "/register").permitAll()
                // Admin: panel y gestión (POST/PUT/DELETE también protegidos)
                .requestMatchers("/admin/**").hasAuthority("RESTAURANTE_ADMIN")
                // Estudiante: pedidos y checkout (reservas)
                .requestMatchers("/mis-pedidos/**", "/pedido/**", "/checkout/**").hasAuthority("ESTUDIANTE")
                // El resto requiere autenticación
                .anyRequest().authenticated()
            );

        http.formLogin(form -> form
                .loginPage("/login")
                .successHandler(sessionUserSuccessHandler)
                .permitAll()
            );

        // Autenticación sólo por formulario local; OAuth2 deshabilitado

        http.logout(logout -> logout
                .permitAll()
            );

        http.csrf(withDefaults());

        http.headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self' https: data:; img-src 'self' https: data:; script-src 'self' https: 'unsafe-inline'; style-src 'self' https: 'unsafe-inline'; object-src 'none'; base-uri 'self'; frame-ancestors 'self'"))
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                .frameOptions(frame -> frame.sameOrigin())
        );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}