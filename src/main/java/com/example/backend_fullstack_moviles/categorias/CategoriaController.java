package com.example.backend_fullstack_moviles.categorias;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/categorias")
@Tag(name = "Categorías", description = "Administración de categorías")
@SecurityRequirement(name = "bearerAuth")
class CategoriaController {
    private final CategoriaService service;

    CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todas las categorías para administración")
    @ApiResponse(responseCode = "200", description = "Lista de categorías, activas e inactivas")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    List<CategoriaAdmin> listar() {
        return service.listarTodas();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una categoría")
    @ApiResponse(responseCode = "201", description = "Categoría creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    CategoriaCreada crear(@Valid @RequestBody CategoriaRequest datos) {
        return new CategoriaCreada(service.crear(datos));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Edita una categoría")
    @ApiResponse(responseCode = "204", description = "Categoría actualizada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "La categoría no existe")
    @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    void editar(@PathVariable long id, @Valid @RequestBody CategoriaRequest datos) {
        service.editar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva una categoría")
    @ApiResponse(responseCode = "204", description = "Categoría desactivada")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "La categoría no existe")
    void desactivar(@PathVariable long id) {
        service.desactivar(id);
    }

    @PutMapping("/{id}/activar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Activa una categoría")
    @ApiResponse(responseCode = "204", description = "Categoría activada")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "La categoría no existe")
    void activar(@PathVariable long id) {
        service.activar(id);
    }

    record CategoriaCreada(long id) {}
}