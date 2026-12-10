package com.example.backend_fullstack_moviles.categorias;

record CategoriaAdmin(
        long id,
        String nombre,
        String slug,
        String descripcion,
        String imagen,
        boolean activo
) {}