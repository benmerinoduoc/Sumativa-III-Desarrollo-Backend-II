package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario cliente;
    private Producto alimento;
    private Producto antiparasitario;

    @BeforeEach
    void setUp() {
        cliente = Usuario.builder().id(1L).nombre("Cliente Test").rol(Rol.CLIENTE).build();
        alimento = Producto.builder()
                .id(100L)
                .nombre("Alimento Premium 10kg")
                .precio(new BigDecimal("25000"))
                .stock(5)
                .build();
        antiparasitario = Producto.builder()
                .id(101L)
                .nombre("Antiparasitario")
                .precio(new BigDecimal("12000"))
                .stock(2)
                .build();
    }

    @Test
    void realizarVenta_Exito_DescuentaStockYCalculaTotal() {
        List<Long> ids = List.of(100L, 101L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(alimento, antiparasitario));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta venta = ventaService.realizarVenta(1L, ids);

        assertNotNull(venta);
        assertEquals(new BigDecimal("37000"), venta.getTotal());
        assertEquals(4, alimento.getStock());
        assertEquals(1, antiparasitario.getStock());
        verify(productoRepository, times(2)).save(any(Producto.class));
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @Test
    void realizarVenta_SinStock_LanzaExcepcion() {
        alimento.setStock(0);
        List<Long> ids = List.of(100L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(alimento));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, ids));

        assertTrue(ex.getMessage().contains("no tiene stock disponible"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void realizarVenta_ProductoInexistente_LanzaExcepcion() {
        List<Long> ids = List.of(100L, 999L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(alimento));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, ids));

        assertEquals("Algunos productos no fueron encontrados", ex.getMessage());
        verify(ventaRepository, never()).save(any());
    }
}