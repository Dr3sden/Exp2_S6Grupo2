package com.minimarket;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuarioAdmin;
    private Usuario usuarioCajero;
    private Usuario usuarioCliente;

    @BeforeEach
    void setUp() {
        usuarioAdmin = new Usuario();
        usuarioAdmin.setId(1L);
        usuarioAdmin.setUsername("admin");
        usuarioAdmin.setPassword("$2a$10$hashedPasswordAdmin");
        usuarioAdmin.setRoles(Set.of(new Rol("ADMIN")));

        usuarioCajero = new Usuario();
        usuarioCajero.setId(2L);
        usuarioCajero.setUsername("cajero01");
        usuarioCajero.setPassword("$2a$10$hashedPasswordCajero");
        usuarioCajero.setRoles(Set.of(new Rol("CAJERO")));

        usuarioCliente = new Usuario();
        usuarioCliente.setId(3L);
        usuarioCliente.setUsername("cliente01");
        usuarioCliente.setPassword("$2a$10$hashedPasswordCliente");
        usuarioCliente.setRoles(Set.of(new Rol("CLIENTE")));
    }

    @Test
    void testFindByUsername_usuarioExiste_autenticacionValida() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));
        Optional<Usuario> resultado = usuarioService.findByUsername("admin");
        assertTrue(resultado.isPresent());
        assertEquals("admin", resultado.get().getUsername());
        assertNotNull(resultado.get().getPassword());
        assertTrue(resultado.get().getRoles().stream().anyMatch(r -> r.getNombre().equals("ADMIN")));
        verify(usuarioRepository, times(1)).findByUsername("admin");
    }

    @Test
    void testFindByUsername_usuarioNoExiste_autenticacionInvalida() {
        when(usuarioRepository.findByUsername("usuarioFalso")).thenReturn(Optional.empty());
        Optional<Usuario> resultado = usuarioService.findByUsername("usuarioFalso");
        assertFalse(resultado.isPresent());
        verify(usuarioRepository, times(1)).findByUsername("usuarioFalso");
    }

    @Test
    void testSave_registraUsuarioNuevoConRol() {
        when(usuarioRepository.save(usuarioCliente)).thenReturn(usuarioCliente);
        Usuario resultado = usuarioService.save(usuarioCliente);
        assertNotNull(resultado);
        assertEquals("cliente01", resultado.getUsername());
        assertFalse(resultado.getRoles().isEmpty());
        assertTrue(resultado.getRoles().stream().anyMatch(r -> r.getNombre().equals("CLIENTE")));
        verify(usuarioRepository, times(1)).save(usuarioCliente);
    }

    @Test
    void testFindAll_retornaTodosLosUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(Arrays.asList(usuarioAdmin, usuarioCajero, usuarioCliente));
        List<Usuario> resultado = usuarioService.findAll();
        assertNotNull(resultado);
        assertEquals(3, resultado.size());
        verify(usuarioRepository, times(1)).findAll();
    }

    @Test
    void testFindById_usuarioExiste_retornaUsuario() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioCajero));
        Optional<Usuario> resultado = usuarioService.findById(2L);
        assertTrue(resultado.isPresent());
        assertEquals("cajero01", resultado.get().getUsername());
        assertTrue(resultado.get().getRoles().stream().anyMatch(r -> r.getNombre().equals("CAJERO")));
    }

    @Test
    void testFindById_usuarioNoExiste_retornaVacio() {
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());
        Optional<Usuario> resultado = usuarioService.findById(999L);
        assertFalse(resultado.isPresent());
    }

    @Test
    void testDeleteById_eliminaUsuarioCorrectamente() {
        doNothing().when(usuarioRepository).deleteById(3L);
        usuarioService.deleteById(3L);
        verify(usuarioRepository, times(1)).deleteById(3L);
    }

    @Test
    void testRolDeUsuario_adminSoloTieneRolAdmin() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));
        Optional<Usuario> resultado = usuarioService.findByUsername("admin");
        assertTrue(resultado.isPresent());
        Set<Rol> roles = resultado.get().getRoles();
        assertEquals(1, roles.size());
        assertFalse(roles.stream().anyMatch(r -> r.getNombre().equals("CLIENTE")));
        assertFalse(roles.stream().anyMatch(r -> r.getNombre().equals("CAJERO")));
    }
}
