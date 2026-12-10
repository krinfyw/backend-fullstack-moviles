package com.example.backend_fullstack_moviles.pedidos;

import java.time.LocalDateTime;

public record PedidoResumen(
    long id,
    LocalDateTime fecha,
    String estado,
    String entrega,
    long total,
    int cantidadItems,
    String codigoSeguimiento
){}
