package com.example.backend_fullstack_moviles.productos;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

record ProductoRequest(
    @NotBlank @Size(max = 20) String codigo,
    @Positive long categoriaId,
    @NotBlank @Size(max = 150) String nombre,
    @NotBlank @Size(max = 80) String marca,
    @Size(max = 80) String modelo,
    @Positive int precio,
    @PositiveOrZero int stock,
    String descripcion,
    @Size(max = 255) String imagen,
    @Positive Integer precioAnterior
){}