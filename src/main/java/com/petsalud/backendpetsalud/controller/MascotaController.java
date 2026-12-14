package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de información de mascotas registradas")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Operation(summary = "Registrar mascota", description = "Registra una nueva mascota asociada a un propietario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota registrada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Propietario no encontrado")
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(@PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        return ResponseEntity.ok(toModel(nuevaMascota));
    }

    @Operation(summary = "Obtener mascota por ID", description = "Retorna la información de una mascota junto con enlaces HATEOAS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(mascota -> ResponseEntity.ok(toModel(mascota)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar mascota", description = "Actualiza los datos de una mascota existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(@PathVariable Long id, @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(toModel(mascotaActualizada));
    }

    @Operation(summary = "Eliminar mascota", description = "Elimina una mascota por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar mascotas por propietario", description = "Obtiene todas las mascotas registradas de un propietario")
    @ApiResponse(responseCode = "200", description = "Lista de mascotas obtenida exitosamente")
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(@PathVariable Long propietarioId) {
        List<EntityModel<Mascota>> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(mascotas,
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(propietarioId)).withRel("propietario")));
    }

    private EntityModel<Mascota> toModel(Mascota mascota) {
        EntityModel<Mascota> model = EntityModel.of(mascota,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expedientes"));
        if (mascota.getPropietario() != null && mascota.getPropietario().getId() != null) {
            model.add(linkTo(methodOn(MascotaController.class)
                    .listarMascotasPorPropietario(mascota.getPropietario().getId())).withRel("mascotas-propietario"));
        }
        return model;
    }
}
