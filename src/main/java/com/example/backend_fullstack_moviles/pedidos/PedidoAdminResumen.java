package com.example.backend_fullstack_moviles.pedidos;

import java.time.LocalDateTime;

public record PedidoAdminResumen(
    long id,
    LocalDateTime fecha,
    String cliente,
    String correo,
    String estado,
    String entrega,
    long total,
    int cantidadItems,
    String codigoSeguimiento
){}
