package com.example.backend_fullstack_moviles.categorias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record CategoriaRequest(
        @NotBlank @Size(max = 80) String nombre,
        @Size(max = 255) String descripcion,
        @Size(max = 255) String imagen
) {}