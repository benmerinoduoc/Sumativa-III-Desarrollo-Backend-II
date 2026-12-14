package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes Médicos", description = "Gestión de diagnósticos, tratamientos y observaciones clínicas")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Operation(summary = "Agregar registro médico", description = "Crea un nuevo registro en el expediente médico de una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro médico creado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Mascota o veterinario no encontrado")
    })
    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        return ResponseEntity.ok(toModel(nuevoRegistro));
    }

    @Operation(summary = "Obtener registro médico por ID", description = "Retorna un registro clínico específico con enlaces HATEOAS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado"),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(registro -> ResponseEntity.ok(toModel(registro)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar registros por mascota", description = "Obtiene todo el historial clínico de una mascota")
    @ApiResponse(responseCode = "200", description = "Lista de registros obtenida exitosamente")
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<EntityModel<ExpedienteMedico>> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel(),
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota")));
    }

    @Operation(summary = "Eliminar registro médico", description = "Elimina un registro del expediente médico por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<ExpedienteMedico> toModel(ExpedienteMedico registro) {
        EntityModel<ExpedienteMedico> model = EntityModel.of(registro,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(registro.getId())).withSelfRel());
        if (registro.getMascota() != null && registro.getMascota().getId() != null) {
            Long mascotaId = registro.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("expedientes-mascota"));
        }
        return model;
    }
}
