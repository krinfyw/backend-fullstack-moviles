package com.example.backend_fullstack_moviles.catalogo;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalogo")
class CatalogoController {
    private final CatalogoService service;

    CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/productos")
    List<ProductoCatalogo> listar(
            @RequestParam(required = false) String categoria) {
        return service.listar(categoria);
    }

    @GetMapping("/categorias")
    List<CategoriaCatalogo> categorias() {
        return service.listarCategorias();
    }
}