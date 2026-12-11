package com.example.backend_fullstack_moviles.productos;

record ProductoAdmin(
    long id,
    String codigo,
    long categoriaId,
    String nombre,
    String marca,
    String modelo,
    int precio,
    int stock,
    String descripcion,
    String imagen,
    boolean activo,
    Integer precioAnterior
){}