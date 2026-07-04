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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carritos") // Estandarizado a plural para alineación con buenas prácticas OAS
@Tag(name = "Gestión de Carrito", description = "Endpoints REST para administrar los carritos de compra activos y los ítems seleccionados por los clientes.")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @GetMapping
    @Operation(summary = "Listar carritos activos", description = "Retorna todos los ítems registrados actualmente en los carritos de compra de los usuarios.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente.")
    public List<Carrito> listarCarrito() {
        return carritoService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener ítem de carrito por ID", description = "Busca y retorna el registro de un ítem en el carrito según su ID identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ítem encontrado exitosamente.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
            @ApiResponse(responseCode = "404", description = "El ítem de carrito buscado no existe.", content = @Content)
    })
    public ResponseEntity<Carrito> obtenerCarritoPorId(
            @Parameter(description = "ID único del registro en carrito", example = "10", required = true)
            @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        return (carrito != null) ? ResponseEntity.ok(carrito) : ResponseEntity.notFound().build();
    }

    @PostMapping
    @Operation(summary = "Añadir producto al carrito", description = "Agrega un nuevo ítem (producto y cantidad) al carrito de compras asociado a un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto añadido al carrito con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
            @ApiResponse(responseCode = "400", description = "Datos incompletos o mal estructurados en la petición.", content = @Content)
    })
    public Carrito agregarProductoAlCarrito(
            @Parameter(description = "Objeto JSON con la información del ítem a agregar", required = true)
            @RequestBody Carrito carrito) {
        return carritoService.save(carrito);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cantidad en carrito", description = "Modifica la cantidad de un producto específico ya existente en el carrito de compras.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registro del carrito modificado con éxito."),
            @ApiResponse(responseCode = "404", description = "No existe un registro en el carrito con el ID proporcionado.", content = @Content)
    })
    public ResponseEntity<Carrito> actualizarCarrito(
            @Parameter(description = "ID del registro de carrito a actualizar", example = "10", required = true)
            @PathVariable Long id,
            @RequestBody Carrito carrito) {
        Carrito existente = carritoService.findById(id);
        if (existente != null) {
            carrito.setId(id);
            return ResponseEntity.ok(carritoService.save(carrito));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto del carrito", description = "Remueve de manera definitiva un ítem del carrito de compras del usuario según su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ítem eliminado correctamente del carrito (Sin contenido)."),
            @ApiResponse(responseCode = "404", description = "El ítem que se desea eliminar no se encuentra en el carrito.", content = @Content)
    })
    public ResponseEntity<Void> eliminarProductoDelCarrito(
            @Parameter(description = "ID del ítem a remover del carrito", example = "10", required = true)
            @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            carritoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}