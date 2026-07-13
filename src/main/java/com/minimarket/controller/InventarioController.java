package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/inventario")
@Tag(name = "Gestión de Inventario", description = "Endpoints REST para el control de entradas y salidas de stock con soporte HATEOAS.")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @GetMapping
    @Operation(summary = "Listar movimientos de inventario", description = "Devuelve el historial de transacciones de stock con sus hipervínculos.")
    public CollectionModel<EntityModel<Inventario>> listarMovimientosDeInventario() {
        List<EntityModel<Inventario>> lista = inventarioService.findAll().stream()
                .map(inv -> EntityModel.of(inv,
                        linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(inv.getId())).withSelfRel(),
                        linkTo(methodOn(ProductoController.class).obtenerProductoPorId(inv.getProducto().getId())).withRel("producto-involucrado"),
                        linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("historial-inventario")))
                .collect(Collectors.toList());

        return CollectionModel.of(lista, linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener movimiento por ID")
    public ResponseEntity<EntityModel<Inventario>> obtenerMovimientoPorId(@PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            return ResponseEntity.ok(EntityModel.of(inventario,
                    linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(id)).withSelfRel(),
                    linkTo(methodOn(ProductoController.class).obtenerProductoPorId(inventario.getProducto().getId())).withRel("ver-producto"),
                    linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("historial-inventario")));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @Operation(summary = "Registrar movimiento de stock")
    public ResponseEntity<EntityModel<Inventario>> registrarMovimiento(@RequestBody Inventario inventario) {
        Inventario guardado = inventarioService.save(inventario);
        return ResponseEntity.ok(EntityModel.of(guardado,
                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(guardado.getId())).withSelfRel(),
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("historial-inventario")));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar registro de inventario")
    public ResponseEntity<EntityModel<Inventario>> actualizarMovimiento(@PathVariable Long id, @RequestBody Inventario inventario) {
        Inventario existente = inventarioService.findById(id);
        if (existente != null) {
            inventario.setId(id);
            Inventario modificado = inventarioService.save(inventario);
            return ResponseEntity.ok(EntityModel.of(modificado,
                    linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(id)).withSelfRel(),
                    linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("historial-inventario")));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar registro de inventario")
    public ResponseEntity<Void> eliminarMovimiento(@PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            inventarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}