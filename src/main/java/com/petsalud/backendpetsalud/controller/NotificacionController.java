package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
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
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Envío y consulta de notificaciones para clientes y veterinarios")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Operation(summary = "Enviar notificación", description = "Crea y envía una notificación a un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificación enviada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(@PathVariable Long usuarioId, @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        return ResponseEntity.ok(toModel(nuevaNotificacion));
    }

    @Operation(summary = "Obtener notificación por ID", description = "Retorna una notificación específica con enlaces HATEOAS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificación encontrada"),
            @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(@PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(notificacion -> ResponseEntity.ok(toModel(notificacion)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar notificaciones por usuario", description = "Obtiene todas las notificaciones de un usuario")
    @ApiResponse(responseCode = "200", description = "Lista de notificaciones obtenida exitosamente")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Notificacion>> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withSelfRel(),
                linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(usuarioId)).withRel("no-leidas"),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario")));
    }

    @Operation(summary = "Listar notificaciones no leídas", description = "Obtiene las notificaciones pendientes de lectura de un usuario")
    @ApiResponse(responseCode = "200", description = "Lista de notificaciones no leídas obtenida exitosamente")
    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(@PathVariable Long usuarioId) {
        List<EntityModel<Notificacion>> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(usuarioId)).withSelfRel(),
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withRel("todas-notificaciones")));
    }

    @Operation(summary = "Marcar notificación como leída", description = "Actualiza el estado de una notificación a leída")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Notificación marcada como leída"),
            @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @PutMapping("/{id}/leida")
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Eliminar notificación", description = "Elimina una notificación por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Notificación eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Notificacion> toModel(Notificacion notificacion) {
        EntityModel<Notificacion> model = EntityModel.of(notificacion,
                linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(notificacion.getId())).withSelfRel());
        if (notificacion.getUsuario() != null && notificacion.getUsuario().getId() != null) {
            Long usuarioId = notificacion.getUsuario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withRel("notificaciones-usuario"));
        }
        return model;
    }
}
