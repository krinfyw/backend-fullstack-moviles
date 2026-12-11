package com.example.backend_fullstack_moviles.reportes;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class ReporteRepository {
    private final JdbcTemplate jdbc;

    ReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<ReporteVentas.PorEstado> porEstado(
            LocalDate desde, LocalDate hastaExclusivo) {
        return jdbc.query("""
                SELECT estado, COUNT(*) AS pedidos,
                       COALESCE(SUM(total), 0) AS total
                FROM pedido
                WHERE fecha >= ? AND fecha < ?
                GROUP BY estado
                ORDER BY FIELD(
                    estado, 'PREPARACION', 'DESPACHADO', 'ENTREGADO'
                )
                """, (rs, fila) -> new ReporteVentas.PorEstado(
                rs.getString("estado").toLowerCase(Locale.ROOT),
                rs.getInt("pedidos"),
                rs.getLong("total")
        ), desde, hastaExclusivo);
    }

    List<ReporteVentas.PorDia> porDia(
            LocalDate desde, LocalDate hastaExclusivo) {
        return jdbc.query("""
                SELECT DATE(fecha) AS dia, COUNT(*) AS pedidos,
                       COALESCE(SUM(total), 0) AS total
                FROM pedido
                WHERE fecha >= ? AND fecha < ?
                GROUP BY DATE(fecha)
                ORDER BY dia
                """, (rs, fila) -> new ReporteVentas.PorDia(
                rs.getDate("dia").toLocalDate(),
                rs.getInt("pedidos"),
                rs.getLong("total")
        ), desde, hastaExclusivo);
    }
}