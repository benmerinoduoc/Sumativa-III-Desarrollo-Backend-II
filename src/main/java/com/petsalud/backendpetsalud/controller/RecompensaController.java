package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Gestión de puntos acumulados y canjeados")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Operation(summary = "Agregar recompensa", description = "Asigna una recompensa o puntos a un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa agregada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.ok(toModel(nuevaRecompensa));
    }

    @Operation(summary = "Obtener recompensa por ID", description = "Retorna el detalle de una recompensa con enlaces HATEOAS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(recompensa -> ResponseEntity.ok(toModel(recompensa)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar recompensas por usuario", description = "Obtiene todas las recompensas asociadas a un usuario")
    @ApiResponse(responseCode = "200", description = "Lista de recompensas obtenida exitosamente")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Recompensa>> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(recompensas,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario")));
    }

    @Operation(summary = "Eliminar recompensa", description = "Elimina una recompensa por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Recompensa> toModel(Recompensa recompensa) {
        EntityModel<Recompensa> model = EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel());
        if (recompensa.getUsuario() != null && recompensa.getUsuario().getId() != null) {
            Long usuarioId = recompensa.getUsuario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withRel("recompensas-usuario"));
        }
        return model;
    }
}
