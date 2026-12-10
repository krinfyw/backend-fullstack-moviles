package com.example.backend_fullstack_moviles.pedidos;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoRespuesta(
        long id,
        LocalDateTime fecha,
        String nombre,
        String apellidos,
        String correo,
        String entrega,
        String direccion,
        String comuna,
        String estado,
        long total,
        String codigoSeguimiento,
        LocalDateTime fechaDespacho,
        LocalDateTime fechaEntrega,
        List<Item> items
) {
    public record Item(
            long id,
            String codigo,
            String categoria,
            String nombre,
            String marca,
            String modelo,
            String imagen,
            int precio,
            int cantidad
    ) {}
}