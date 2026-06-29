package com.minimarket;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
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
public class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario cajero;
    private Venta venta;
    private Producto producto;
    private DetalleVenta detalle;

    @BeforeEach
    void setUp() {
        cajero = new Usuario();
        cajero.setId(10L);
        cajero.setUsername("cajero01");
        cajero.setPassword("$2a$10$encodedPassword");

        producto = new Producto();
        producto.setId(5L);
        producto.setNombre("Pan de Molde");
        producto.setPrecio(2500.0);
        producto.setStock(20);

        detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(2500.0);

        venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(cajero);
        venta.setFecha(new Date());
        venta.setDetalles(Arrays.asList(detalle));
    }

    @Test
    void testSave_ventaAsociadaAlCajero() {
        when(ventaRepository.save(venta)).thenReturn(venta);
        Venta resultado = ventaService.save(venta);
        assertNotNull(resultado);
        assertNotNull(resultado.getUsuario());
        assertEquals("cajero01", resultado.getUsuario().getUsername());
        verify(ventaRepository, times(1)).save(venta);
    }

    @Test
    void testVenta_reflejaCorrectamenteProductosVendidos() {
        when(ventaRepository.save(venta)).thenReturn(venta);
        Venta resultado = ventaService.save(venta);
        assertNotNull(resultado.getDetalles());
        assertFalse(resultado.getDetalles().isEmpty());
        assertEquals(1, resultado.getDetalles().size());
        DetalleVenta detalleResultado = resultado.getDetalles().get(0);
        assertEquals(2, detalleResultado.getCantidad());
        assertEquals(2500.0, detalleResultado.getPrecio());
        assertEquals("Pan de Molde", detalleResultado.getProducto().getNombre());
    }

    @Test
    void testFindByUsuarioId_retornaVentasDelCajero() {
        Venta venta2 = new Venta();
        venta2.setId(2L);
        venta2.setUsuario(cajero);
        venta2.setFecha(new Date());
        venta2.setDetalles(List.of());

        when(ventaRepository.findByUsuarioId(10L)).thenReturn(Arrays.asList(venta, venta2));
        List<Venta> resultado = ventaService.findByUsuarioId(10L);
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        resultado.forEach(v -> assertEquals("cajero01", v.getUsuario().getUsername()));
        verify(ventaRepository, times(1)).findByUsuarioId(10L);
    }

    @Test
    void testFindById_ventaExiste_retornaVenta() {
        when(ventaRepository.findById(1L)).thenReturn(Optional.of(venta));
        Venta resultado = ventaService.findById(1L);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertNotNull(resultado.getFecha());
        assertNotNull(resultado.getUsuario());
    }

    @Test
    void testFindById_ventaNoExiste_retornaNull() {
        when(ventaRepository.findById(999L)).thenReturn(Optional.empty());
        Venta resultado = ventaService.findById(999L);
        assertNull(resultado);
    }

    @Test
    void testFindAll_retornaTodasLasVentas() {
        when(ventaRepository.findAll()).thenReturn(Arrays.asList(venta));
        List<Venta> resultado = ventaService.findAll();
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(ventaRepository, times(1)).findAll();
    }
}
