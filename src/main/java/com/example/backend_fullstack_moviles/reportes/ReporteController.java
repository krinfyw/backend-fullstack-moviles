package com.example.backend_fullstack_moviles.reportes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/reportes")
@Tag(
        name = "Reportes",
        description = "Ventas calculadas desde los pedidos guardados (solo ADMIN)"
)
@SecurityRequirement(name = "bearerAuth")
class ReporteController {
    private final ReporteService service;

    ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/ventas")
    @Operation(
            summary = "Ventas por período, estado y día",
            description = "Fechas en formato AAAA-MM-DD. Sin fechas usa los últimos 30 días."
    )
    @ApiResponse(responseCode = "200", description = "Reporte del período")
    @ApiResponse(responseCode = "400", description = "Fecha mal escrita o desde posterior a hasta")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    ReporteVentas ventas(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.ventas(desde, hasta);
    }
}