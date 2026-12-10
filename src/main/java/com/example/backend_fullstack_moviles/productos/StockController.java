package com.example.backend_fullstack_moviles.productos;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/gestion/productos")
@Tag(name = "Stock (gestión)", description = "Consulta de productos y actualización de stock (ADMIN o VENDEDOR)")
@SecurityRequirement(name = "bearerAuth")
class StockController {
    private final ProductoService service;

    StockController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todos los productos con su stock, incluidos los desactivados")
    @ApiResponse(responseCode = "200", description = "Listado de productos")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN ni VENDEDOR")
    List<ProductoAdmin> listar() {
        return service.listarTodos();
    }

    @PutMapping("/{id}/stock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Fija el stock de un producto", description = "Solo cambia el stock; el resto del producto lo administra el ADMIN.")
    @ApiResponse(responseCode = "204", description = "Stock actualizado")
    @ApiResponse(responseCode = "400", description = "Stock ausente, negativo o mayor a 100000")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN ni VENDEDOR")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    void cambiarStock(@PathVariable long id, @Valid @RequestBody StockRequest datos) {
        service.cambiarStock(id, datos.stock());
    }
}
