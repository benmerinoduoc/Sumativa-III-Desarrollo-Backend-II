package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaServiceImplTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Usuario propietario;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        propietario = Usuario.builder().id(1L).nombre("Benjamín").rol(Rol.CLIENTE).build();
        mascota = Mascota.builder()
                .id(10L)
                .nombre("Rocky")
                .especie("Perro")
                .raza("Labrador")
                .sexo("Macho")
                .build();
    }

    @Test
    void registrarMascota_Exito() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota registrada = mascotaService.registrarMascota(mascota, 1L);

        assertNotNull(registrada);
        assertEquals("Rocky", registrada.getNombre());
        assertEquals(propietario, registrada.getPropietario());
        verify(mascotaRepository, times(1)).save(mascota);
    }

    @Test
    void registrarMascota_PropietarioNoExiste_LanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(mascota, 99L));

        assertEquals("Propietario no encontrado", ex.getMessage());
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    void actualizarMascota_Exito() {
        Mascota datosNuevos = Mascota.builder()
                .nombre("Rocky Jr")
                .especie("Perro")
                .raza("Golden")
                .sexo("Macho")
                .build();

        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota actualizada = mascotaService.actualizarMascota(10L, datosNuevos);

        assertEquals("Rocky Jr", actualizada.getNombre());
        assertEquals("Golden", actualizada.getRaza());
    }

    @Test
    void listarMascotasPorPropietario_MultiplesMascotas_Exito() {
        Mascota mascota2 = Mascota.builder().id(11L).nombre("Luna").propietario(propietario).build();
        when(mascotaRepository.findByPropietarioId(1L)).thenReturn(List.of(mascota, mascota2));

        List<Mascota> lista = mascotaService.listarMascotasPorPropietario(1L);

        assertEquals(2, lista.size());
    }
}