package com.example.backend_fullstack_moviles.pedidos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CrearPedidoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 150) String correo,
        @NotBlank @Pattern(regexp = "(?i)DESPACHO|RETIRO") String entrega,
        @Size(max = 200) String direccion,
        @Size(max = 80) String comuna,
        @NotEmpty List<@Valid Item> items
) {
    public record Item(
            @Positive long id,
            @Positive int cantidad
    ) {}
}