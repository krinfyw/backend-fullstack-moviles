package com.example.backend_fullstack_moviles.reportes;

import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class ReporteService {
    private final ReporteRepository repository;

    ReporteService(ReporteRepository repository) {
        this.repository = repository;
    }

    ReporteVentas ventas(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate inicio = desde != null ? desde : fin.minusDays(29);

        if (inicio.isAfter(fin)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha desde no puede ser posterior a la fecha hasta."
            );
        }

        var porEstado = repository.porEstado(inicio, fin.plusDays(1));
        var porDia = repository.porDia(inicio, fin.plusDays(1));

        long total = porEstado.stream()
                .mapToLong(ReporteVentas.PorEstado::total)
                .sum();

        int pedidos = porEstado.stream()
                .mapToInt(ReporteVentas.PorEstado::pedidos)
                .sum();

        return new ReporteVentas(inicio, fin, total, pedidos, porEstado, porDia);
    }
}