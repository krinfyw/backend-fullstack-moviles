package com.example.backend_fullstack_moviles.productos;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/v1/admin/productos")
@Tag(
    name = "Productos",
    description = "Administración de productos CRUD (solo ADMIN)"
)
@SecurityRequirement(name = "bearerAuth")
class ProductoController {
    private final ProductoService service;

    ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista TODOS los productos")
    @ApiResponse(responseCode = "200", description = "Lista de productos, activos e inactivos")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    List<ProductoAdmin> listarProductos() {
        return service.listarTodos();
    }

    @GetMapping("/criticos")
    @Operation(
        summary = "Productos activos con stock crítico",
        description = "Stock menor o igual al umbral; usa 3 por defecto."
    )
    @ApiResponse(responseCode = "200", description = "Lista de productos críticos")
    @ApiResponse(responseCode = "400", description = "Umbral negativo")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    List<ProductoCritico> criticos(
        @RequestParam(defaultValue = "3") @Min(0) int umbral
    ) {
        return service.criticos(umbral);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un producto")
    @ApiResponse(responseCode = "201", description = "Producto creado; devuelve su id")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, categoría inexistente o precio anterior no mayor al precio")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese código")
    ProductoCreado crearProducto(@Valid @RequestBody ProductoRequest p) {
        long id = service.crear(p);
        return new ProductoCreado(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Edita un producto")
    @ApiResponse(responseCode = "204", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, categoría inexistente o precio anterior no mayor al precio")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese código")
    void editarProducto(@PathVariable long id, @Valid @RequestBody ProductoRequest p) {
        service.editar(id, p);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva un producto")
    @ApiResponse(responseCode = "204", description = "Producto desactivado")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    void desactivarProducto(@PathVariable long id) {
        service.desactivar(id);
    }

    @PutMapping("/{id}/activar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Activa un producto")
    @ApiResponse(responseCode = "204", description = "Producto activado")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    void activarProducto(@PathVariable long id) {
        service.activar(id);
    }

    record ProductoCreado(long id) {}
}