package com.example.backend_fullstack_moviles.catalogo;

public record ProductoCatalogo(
        long id,
        String codigo,
        String categoria,
        String nombre,
        String marca,
        String modelo,
        int precio,
        int stock,
        String descripcion,
        String imagen,
        Integer precioAnterior
) {}