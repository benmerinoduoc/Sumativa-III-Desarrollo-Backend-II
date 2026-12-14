package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de ventas de productos")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Realizar una venta", description = "Registra una nueva venta para un usuario con los IDs de productos seleccionados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta realizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente o lista de productos inválida"),
            @ApiResponse(responseCode = "404", description = "Usuario o producto no encontrado")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        return ResponseEntity.ok(toModel(nuevaVenta));
    }

    @Operation(summary = "Obtener venta por ID", description = "Retorna el detalle de una venta específica con enlaces HATEOAS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(venta -> ResponseEntity.ok(toModel(venta)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar ventas por usuario", description = "Obtiene el historial de ventas de un usuario")
    @ApiResponse(responseCode = "200", description = "Lista de ventas obtenida exitosamente")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Venta>> ventas = ventaService.listarVentasPorUsuario(usuarioId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario")));
    }

    @Operation(summary = "Listar todas las ventas", description = "Obtiene el listado completo de ventas registradas (solo ADMIN)")
    @ApiResponse(responseCode = "200", description = "Lista de ventas obtenida exitosamente")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        List<EntityModel<Venta>> ventas = ventaService.listarTodasLasVentas().stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel()));
    }

    private EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> model = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));
        if (venta.getUsuario() != null && venta.getUsuario().getId() != null) {
            Long usuarioId = venta.getUsuario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withRel("ventas-usuario"));
        }
        return model;
    }
}
