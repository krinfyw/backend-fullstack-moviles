package com.example.backend_fullstack_moviles.reportes;

import java.time.LocalDate;
import java.util.List;

record ReporteVentas(
        LocalDate desde,
        LocalDate hasta,
        long totalVendido,
        int cantidadPedidos,
        List<PorEstado> porEstado,
        List<PorDia> porDia
) {
    record PorEstado(String estado, int pedidos, long total) {}

    record PorDia(LocalDate dia, int pedidos, long total) {}
}