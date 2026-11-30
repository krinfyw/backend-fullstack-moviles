package com.example.backend_fullstack_moviles.catalogo;

public record CategoriaCatalogo(
        long id,
        String nombre,
        String slug,
        String descripcion,
        String imagen
) {}
