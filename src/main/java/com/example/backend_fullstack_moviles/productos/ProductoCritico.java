package com.example.backend_fullstack_moviles.productos;

record ProductoCritico(
        long id,
        String codigo,
        String nombre,
        String categoria,
        int stock
) {}