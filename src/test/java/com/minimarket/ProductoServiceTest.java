package com.minimarket;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto1;
    private Producto producto2;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        producto1 = new Producto();
        producto1.setId(1L);
        producto1.setNombre("Agua Mineral");
        producto1.setPrecio(990.0);
        producto1.setStock(50);
        producto1.setCategoria(categoria);

        producto2 = new Producto();
        producto2.setId(2L);
        producto2.setNombre("Jugo de Naranja");
        producto2.setPrecio(1500.0);
        producto2.setStock(30);
        producto2.setCategoria(categoria);
    }

    @Test
    void testFindAll_retornaTodosLosProductos() {
        when(productoRepository.findAll()).thenReturn(Arrays.asList(producto1, producto2));
        List<Producto> resultado = productoService.findAll();
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void testFindById_productoExiste_retornaProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto1));
        Producto resultado = productoService.findById(1L);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Agua Mineral", resultado.getNombre());
        assertEquals(990.0, resultado.getPrecio());
        assertEquals(50, resultado.getStock());
    }

    @Test
    void testFindById_productoNoExiste_retornaNull() {
        when(productoRepository.findById(999L)).thenReturn(Optional.empty());
        Producto resultado = productoService.findById(999L);
        assertNull(resultado);
    }

    @Test
    void testSave_guardaProductoCorrectamente() {
        when(productoRepository.save(producto1)).thenReturn(producto1);
        Producto resultado = productoService.save(producto1);
        assertNotNull(resultado);
        assertEquals("Agua Mineral", resultado.getNombre());
        assertEquals(990.0, resultado.getPrecio());
        assertEquals(50, resultado.getStock());
        verify(productoRepository, times(1)).save(producto1);
    }

    @Test
    void testDeleteById_eliminaProductoCorrectamente() {
        doNothing().when(productoRepository).deleteById(1L);
        productoService.deleteById(1L);
        verify(productoRepository, times(1)).deleteById(1L);
    }

    @Test
    void testFindByCategoriaId_retornaProductosDeLaCategoria() {
        when(productoRepository.findByCategoriaId(1L)).thenReturn(Arrays.asList(producto1, producto2));
        List<Producto> resultado = productoService.findByCategoriaId(1L);
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(producto1));
        assertTrue(resultado.contains(producto2));
        verify(productoRepository, times(1)).findByCategoriaId(1L);
    }

    @Test
    void testFindByCategoriaId_categoriaVacia_retornaListaVacia() {
        when(productoRepository.findByCategoriaId(99L)).thenReturn(List.of());
        List<Producto> resultado = productoService.findByCategoriaId(99L);
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }
}
