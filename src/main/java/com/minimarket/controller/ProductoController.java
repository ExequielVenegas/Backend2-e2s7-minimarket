package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Gestión de Productos", description = "Endpoints REST con HATEOAS para la administración del catálogo y categorías de productos.")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar todos los productos con HATEOAS", description = "Obtiene el catálogo completo envolviendo cada ítem con hipervínculos HAL.")
    @ApiResponse(responseCode = "200", description = "Catálogo obtenido exitosamente.")
    public CollectionModel<EntityModel<Producto>> listarProductos() {
        List<EntityModel<Producto>> productos = productoService.findAll().stream()
                .map(producto -> EntityModel.of(producto,
                        linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                        linkTo(methodOn(ProductoController.class).obtenerCategoriaDeProducto(producto.getId())).withRel("categoria"),
                        linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos")))
                .collect(Collectors.toList());

        return CollectionModel.of(productos, linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID con HATEOAS", description = "Retorna la información del producto junto con enlaces dinámicos a su categoría y al catálogo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado.", content = @Content)
    })
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "ID del producto", example = "1", required = true)
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            EntityModel<Producto> recurso = EntityModel.of(producto,
                    linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withSelfRel(),
                    linkTo(methodOn(ProductoController.class).obtenerCategoriaDeProducto(id)).withRel("categoria"),
                    linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"));
            return ResponseEntity.ok(recurso);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo producto", description = "Registra un producto y retorna su representación hipermedia.")
    public ResponseEntity<EntityModel<Producto>> guardarProducto(@RequestBody Producto producto) {
        Producto guardado = productoService.save(producto);
        EntityModel<Producto> recurso = EntityModel.of(guardado,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(guardado.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"));
        return ResponseEntity.created(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(guardado.getId())).toUri()).body(recurso);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto existente")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        Producto existente = productoService.findById(id);
        if (existente != null) {
            producto.setId(id);
            Producto modificado = productoService.save(producto);
            return ResponseEntity.ok(EntityModel.of(modificado,
                    linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withSelfRel(),
                    linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos")));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            productoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/categoria")
    @Operation(summary = "Obtener categoría del producto (Subrecurso)", description = "Permite navegar directamente hacia la categoría asociada a un producto.")
    public ResponseEntity<EntityModel<Categoria>> obtenerCategoriaDeProducto(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null && producto.getCategoria() != null) {
            Categoria cat = producto.getCategoria();
            EntityModel<Categoria> recursoCat = EntityModel.of(cat,
                    linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(cat.getId())).withSelfRel(),
                    linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withRel("producto-origen"));
            return ResponseEntity.ok(recursoCat);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/categoria")
    @Operation(summary = "Asignar categoría a un producto (Subrecurso)", description = "Asigna una nueva categoría a un producto existente.")
    public ResponseEntity<EntityModel<Producto>> asignarCategoriaAProducto(@PathVariable Long id, @RequestBody Categoria categoria) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            producto.setCategoria(categoria);
            Producto modificado = productoService.save(producto);
            return ResponseEntity.ok(EntityModel.of(modificado,
                    linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withSelfRel(),
                    linkTo(methodOn(ProductoController.class).obtenerCategoriaDeProducto(id)).withRel("categoria")));
        }
        return ResponseEntity.notFound().build();
    }
}