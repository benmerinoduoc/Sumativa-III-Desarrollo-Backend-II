package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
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
class ExpedienteMedicoServiceImplTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteService;

    private Mascota mascota;
    private Usuario veterinario;
    private ExpedienteMedico registro;

    @BeforeEach
    void setUp() {
        mascota = Mascota.builder().id(1L).nombre("Michi").especie("Gato").build();
        veterinario = Usuario.builder().id(2L).nombre("Dr. Carlos").rol(Rol.VETERINARIO).build();
        registro = ExpedienteMedico.builder()
                .id(5L)
                .diagnostico("Otitis leve")
                .tratamiento("Gotas óticas cada 12h por 7 días")
                .descripcion("Control de oído derecho")
                .build();
    }

    @Test
    void agregarRegistro_Exito() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class))).thenAnswer(inv -> inv.getArgument(0));

        ExpedienteMedico guardado = expedienteService.agregarRegistro(1L, 2L, registro);

        assertNotNull(guardado);
        assertEquals("Otitis leve", guardado.getDiagnostico());
        assertEquals(mascota, guardado.getMascota());
        assertEquals(veterinario, guardado.getVeterinario());
        assertNotNull(guardado.getFecha());
        verify(expedienteMedicoRepository, times(1)).save(registro);
    }

    @Test
    void agregarRegistro_MascotaNoExiste_LanzaExcepcion() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> expedienteService.agregarRegistro(99L, 2L, registro));

        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(expedienteMedicoRepository, never()).save(any());
    }

    @Test
    void agregarRegistro_VeterinarioNoExiste_LanzaExcepcion() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> expedienteService.agregarRegistro(1L, 99L, registro));

        assertEquals("Veterinario no encontrado", ex.getMessage());
        verify(expedienteMedicoRepository, never()).save(any());
    }

    @Test
    void listarRegistrosPorMascota_Exito() {
        when(expedienteMedicoRepository.findByMascotaId(1L)).thenReturn(List.of(registro));

        List<ExpedienteMedico> historial = expedienteService.listarRegistrosPorMascota(1L);

        assertEquals(1, historial.size());
        assertEquals("Otitis leve", historial.get(0).getDiagnostico());
    }
}