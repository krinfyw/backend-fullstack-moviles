package com.example.backend_fullstack_moviles.pedidos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambiarEstadoRequest(
    @NotBlank @Pattern(regexp = "(?i)PREPARACION|DESPACHADO|ENTREGADO") String estado
){}
