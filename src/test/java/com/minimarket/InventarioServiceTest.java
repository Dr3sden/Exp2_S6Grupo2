package com.minimarket;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.impl.InventarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Producto producto;
    private Inventario movimientoEntrada;
    private Inventario movimientoSalida;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche Entera");
        producto.setPrecio(1200.0);
        producto.setStock(100);

        movimientoEntrada = new Inventario();
        movimientoEntrada.setId(1L);
        movimientoEntrada.setProducto(producto);
        movimientoEntrada.setCantidad(50);
        movimientoEntrada.setTipoMovimiento("Entrada");
        movimientoEntrada.setFechaMovimiento(new Date());

        movimientoSalida = new Inventario();
        movimientoSalida.setId(2L);
        movimientoSalida.setProducto(producto);
        movimientoSalida.setCantidad(10);
        movimientoSalida.setTipoMovimiento("Salida");
        movimientoSalida.setFechaMovimiento(new Date());
    }

    @Test
    void testRegistrarMovimientoEntrada_guardaCorrectamente() {
        when(inventarioRepository.save(movimientoEntrada)).thenReturn(movimientoEntrada);
        Inventario resultado = inventarioService.save(movimientoEntrada);
        assertNotNull(resultado);
        assertEquals("Entrada", resultado.getTipoMovimiento());
        assertEquals(50, resultado.getCantidad());
        assertEquals(producto, resultado.getProducto());
        verify(inventarioRepository, times(1)).save(movimientoEntrada);
    }

    @Test
    void testRegistrarMovimientoSalida_guardaCorrectamente() {
        when(inventarioRepository.save(movimientoSalida)).thenReturn(movimientoSalida);
        Inventario resultado = inventarioService.save(movimientoSalida);
        assertNotNull(resultado);
        assertEquals("Salida", resultado.getTipoMovimiento());
        assertEquals(10, resultado.getCantidad());
        verify(inventarioRepository, times(1)).save(movimientoSalida);
    }

    @Test
    void testFindByProductoId_retornaMovimientosDelProducto() {
        when(inventarioRepository.findByProductoId(1L)).thenReturn(Arrays.asList(movimientoEntrada, movimientoSalida));
        List<Inventario> resultado = inventarioService.findByProductoId(1L);
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().anyMatch(m -> m.getTipoMovimiento().equals("Entrada")));
        assertTrue(resultado.stream().anyMatch(m -> m.getTipoMovimiento().equals("Salida")));
        verify(inventarioRepository, times(1)).findByProductoId(1L);
    }

    @Test
    void testFindById_movimientoExiste_retornaMovimiento() {
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(movimientoEntrada));
        Inventario resultado = inventarioService.findById(1L);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Entrada", resultado.getTipoMovimiento());
        assertNotNull(resultado.getFechaMovimiento());
    }

    @Test
    void testFindAll_retornaTodosLosMovimientos() {
        when(inventarioRepository.findAll()).thenReturn(Arrays.asList(movimientoEntrada, movimientoSalida));
        List<Inventario> resultado = inventarioService.findAll();
        assertEquals(2, resultado.size());
        verify(inventarioRepository, times(1)).findAll();
    }

    @Test
    void testMovimiento_estaVinculadoAlProductoCorrecto() {
        when(inventarioRepository.save(movimientoEntrada)).thenReturn(movimientoEntrada);
        Inventario resultado = inventarioService.save(movimientoEntrada);
        assertNotNull(resultado.getProducto());
        assertEquals(1L, resultado.getProducto().getId());
        assertEquals("Leche Entera", resultado.getProducto().getNombre());
    }
}
