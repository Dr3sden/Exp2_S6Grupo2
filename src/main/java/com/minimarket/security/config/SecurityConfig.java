package com.minimarket.security.config;

import com.minimarket.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableMethodSecurity // Habilita @PreAuthorize en los controllers si se necesita más adelante
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Endpoints públicos
                        .requestMatchers("/public/**").permitAll()

                        // ---------- PRODUCTO ----------
                        // Solo ADMIN puede crear, modificar o eliminar productos
                        .requestMatchers(HttpMethod.POST, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")
                        // Cualquier usuario autenticado puede consultar productos
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").authenticated()

                        // ---------- INVENTARIO ----------
                        // Solo ADMIN o CAJERO pueden registrar/modificar/eliminar movimientos
                        .requestMatchers(HttpMethod.POST, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers(HttpMethod.PUT, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers(HttpMethod.DELETE, "/api/inventario/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")

                        // ---------- VENTA ----------
                        // Solo CAJERO puede generar ventas
                        .requestMatchers(HttpMethod.POST, "/api/ventas/**").hasRole("CAJERO")
                        .requestMatchers(HttpMethod.GET, "/api/ventas/**").hasAnyRole("ADMIN", "CAJERO")

                        // ---------- USUARIO ----------
                        // Solo ADMIN administra usuarios
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // Cualquier otra request requiere estar autenticado
                        .anyRequest().authenticated()
                )
                // Para rutas de la API, responder con 401 en JSON en vez de
                // redirigir a una página de login (que no existe en una API REST)
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                new AntPathRequestMatcher("/api/**")
                        )
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/public/hola", true)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/public/hola")
                        .permitAll()
                );
        return http.build();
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
