package com.example.backend_fullstack_moviles.catalogo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalogo")
@Tag(
    name = "Catálogo",
    description = "Consulta pública de productos y categorías"
)
class CatalogoController {
    private final CatalogoService service;

    CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/productos")
    @Operation(
        summary = "Lista los productos del catálogo",
        description = "Permite filtrar por el slug de categoría mediante el parámetro categoria."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Productos activos de categorías activas"
    )
    List<ProductoCatalogo> listar(
        @RequestParam(required = false) String categoria
    ) {
        return service.listar(categoria);
    }

    @GetMapping("/categorias")
    @Operation(summary = "Lista las categorías del catálogo")
    @ApiResponse(responseCode = "200", description = "Categorías activas")
    List<CategoriaCatalogo> categorias() {
        return service.listarCategorias();
    }
}