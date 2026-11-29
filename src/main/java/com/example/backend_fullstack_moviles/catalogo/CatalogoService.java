package com.example.backend_fullstack_moviles.catalogo;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
class CatalogoService {
    private final CatalogoRepository repository;

    CatalogoService(CatalogoRepository repository) {
        this.repository = repository;
    }

    List<ProductoCatalogo> listar(String categoria) {
        return repository.listar(categoria);
    }

    List<CategoriaCatalogo> listarCategorias() {
        return repository.listarCategorias();
    }
}