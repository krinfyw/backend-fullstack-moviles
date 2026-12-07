package com.example.backend_fullstack_moviles.productos;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/admin/productos")
@Tag (
    name = "Productos",
    description = "Administración de productos CRUD (solo ADMIN)"
)
@SecurityRequirement (name = "bearerAuth")
class ProductoController {
    private final ProductoService service;

    ProductoController(ProductoService service){
        this.service = service;
    }

    @GetMapping
    @Operation (summary = "Lista TODOS los productos")
    List<ProductoAdmin> listarProductos() {
        return service.listarTodos();
    }

    @PostMapping
    @ResponseStatus (HttpStatus.CREATED)
    @Operation (summary = "Crea un producto")
    ProductoCreado crearProducto(@Valid @RequestBody ProductoRequest p){
        long id = service.crear(p);
        return new ProductoCreado(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation (summary = "Edita un producto")
    void editarProducto(@PathVariable long id, @Valid @RequestBody ProductoRequest p){
        service.editar(id, p);
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation (summary = "Desactiva un producto")
    void desactivarProducto(@PathVariable long id){
        service.desactivar(id);
    }

    @PutMapping ("/{id}/activar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation (summary = "Activa un producto")
    void activarProducto(@PathVariable long id){
        service.activar(id);
    }

    record ProductoCreado(long id){}
}
