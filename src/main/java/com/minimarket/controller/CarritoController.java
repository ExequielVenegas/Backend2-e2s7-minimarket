package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
@RequestMapping("/api/carritos")
@Tag(name = "Gestión de Carrito", description = "Endpoints REST para administrar los carritos de compra activos con soporte HATEOAS.")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @GetMapping
    @Operation(summary = "Listar carritos activos", description = "Retorna todos los ítems del carrito con enlaces navegables.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente.")
    public CollectionModel<EntityModel<Carrito>> listarCarrito() {
        List<EntityModel<Carrito>> carritos = carritoService.findAll().stream()
                .map(item -> EntityModel.of(item,
                        linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(item.getId())).withSelfRel(),
                        linkTo(methodOn(ProductoController.class).obtenerProductoPorId(item.getProducto().getId())).withRel("producto-asociado"),
                        linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito")))
                .collect(Collectors.toList());

        return CollectionModel.of(carritos, linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener ítem de carrito por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ítem encontrado.", content = @Content(schema = @Schema(implementation = Carrito.class))),
            @ApiResponse(responseCode = "404", description = "No existe.", content = @Content)
    })
    public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(@PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            return ResponseEntity.ok(EntityModel.of(carrito,
                    linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(id)).withSelfRel(),
                    linkTo(methodOn(ProductoController.class).obtenerProductoPorId(carrito.getProducto().getId())).withRel("ver-producto"),
                    linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito")));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @Operation(summary = "Añadir producto al carrito")
    public ResponseEntity<EntityModel<Carrito>> agregarProductoAlCarrito(@RequestBody Carrito carrito) {
        Carrito guardado = carritoService.save(carrito);
        return ResponseEntity.ok(EntityModel.of(guardado,
                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(guardado.getId())).withSelfRel(),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito")));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cantidad en carrito")
    public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(@PathVariable Long id, @RequestBody Carrito carrito) {
        Carrito existente = carritoService.findById(id);
        if (existente != null) {
            carrito.setId(id);
            Carrito actualizado = carritoService.save(carrito);
            return ResponseEntity.ok(EntityModel.of(actualizado,
                    linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(id)).withSelfRel(),
                    linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito")));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto del carrito")
    public ResponseEntity<Void> eliminarProductoDelCarrito(@PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            carritoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}