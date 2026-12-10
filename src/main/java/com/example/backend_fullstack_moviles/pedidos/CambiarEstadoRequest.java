package com.example.backend_fullstack_moviles.pedidos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CambiarEstadoRequest(
    @NotBlank @Pattern(regexp = "(?i)PREPARACION|DESPACHADO|ENTREGADO") String estado,
    @Size(max = 40) @Pattern(regexp = "[A-Za-z0-9-]*", message = "Solo letras, números y guiones")
    String codigoSeguimiento
){}
