package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Mascota mascota;
    private Usuario veterinario;
    private Cita cita;
    private LocalDateTime fechaCita;

    @BeforeEach
    void setUp() {
        fechaCita = LocalDateTime.of(2026, 12, 10, 10, 30);
        mascota = Mascota.builder().id(1L).nombre("Firulais").especie("Perro").build();
        veterinario = Usuario.builder().id(2L).nombre("Dra. Ana").rol(Rol.VETERINARIO).build();
        cita = Cita.builder()
                .id(10L)
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaCita)
                .motivo("Control anual")
                .estado("Agendada")
                .build();
    }

    @Test
    void agendarCita_Exito() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.save(any(Cita.class))).thenReturn(cita);

        Cita resultado = citaService.agendarCita(1L, 2L, fechaCita, "Control anual");

        assertNotNull(resultado);
        assertEquals("Agendada", resultado.getEstado());
        assertEquals("Firulais", resultado.getMascota().getNombre());
        assertEquals("Dra. Ana", resultado.getVeterinario().getNombre());
        verify(citaRepository, times(1)).save(any(Cita.class));
    }

    @Test
    void agendarCita_MascotaNoEncontrada_LanzaExcepcion() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(99L, 2L, fechaCita, "Vacuna"));

        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCita_VeterinarioNoEncontrado_LanzaExcepcion() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(1L, 99L, fechaCita, "Vacuna"));

        assertEquals("Veterinario no encontrado", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void actualizarEstadoCita_Exito() {
        when(citaRepository.findById(10L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita actualizada = citaService.actualizarEstadoCita(10L, "Completada");

        assertEquals("Completada", actualizada.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void actualizarEstadoCita_CitaNoEncontrada_LanzaExcepcion() {
        when(citaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(99L, "Cancelada"));
    }

    @Test
    void listarCitasPorVeterinario_Exito() {
        when(citaRepository.findByVeterinarioId(2L)).thenReturn(List.of(cita));

        List<Cita> citas = citaService.listarCitasPorVeterinario(2L);

        assertEquals(1, citas.size());
        assertEquals(10L, citas.get(0).getId());
    }
}