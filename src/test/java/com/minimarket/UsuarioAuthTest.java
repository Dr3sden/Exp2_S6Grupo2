package com.minimarket;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.model.CustomUserDetails;
import com.minimarket.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UsuarioAuthTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private Usuario usuarioAdmin;
    private String passwordEnTextoPlano = "claveSegura123";

    @BeforeEach
    void setUp() {
        usuarioAdmin = new Usuario();
        usuarioAdmin.setId(1L);
        usuarioAdmin.setUsername("admin");
        usuarioAdmin.setPassword(passwordEncoder.encode(passwordEnTextoPlano));
        usuarioAdmin.setRoles(Set.of(new Rol("ADMIN")));
    }

    @Test
    void autenticacionValida_passwordCorrecta() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");
        boolean passwordCoincide = passwordEncoder.matches(passwordEnTextoPlano, userDetails.getPassword());
        assertTrue(passwordCoincide);
        assertEquals("admin", userDetails.getUsername());
    }

    @Test
    void autenticacionInvalida_passwordIncorrecta() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");
        boolean passwordCoincide = passwordEncoder.matches("claveIncorrecta", userDetails.getPassword());
        assertFalse(passwordCoincide);
    }

    @Test
    void autenticacionInvalida_usuarioNoExiste() {
        when(usuarioRepository.findByUsername("usuarioFantasma")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("usuarioFantasma"));
    }

    @Test
    void autenticacionValida_rolSeMapeaCorrectamente() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");
        assertTrue(userDetails instanceof CustomUserDetails);
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN")));
    }
}
