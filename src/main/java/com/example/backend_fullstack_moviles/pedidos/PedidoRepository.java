package com.example.backend_fullstack_moviles.pedidos;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
class PedidoRepository {
    private final JdbcTemplate jdbc;

    PedidoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    Optional<ProductoVenta> bloquearProducto(long id) {
        String sql = """
                SELECT p.id, p.precio, p.stock
                FROM producto p
                JOIN categoria c ON c.id = p.categoria_id
                WHERE p.id = ? AND p.activo = TRUE AND c.activo = TRUE
                FOR UPDATE OF p
                """;
        return jdbc.query(sql, (rs, fila) -> new ProductoVenta(
                rs.getLong("id"),
                rs.getInt("precio"),
                rs.getInt("stock")
        ), id).stream().findFirst();
    }

    long insertarPedido(long usuarioId, CrearPedidoRequest datos, long total) {
        var llave = new GeneratedKeyHolder();

        jdbc.update(conexion -> {
            var consulta = conexion.prepareStatement("""
                    INSERT INTO pedido
                        (usuario_id, nombre_contacto, apellidos_contacto,
                         correo_contacto, entrega, direccion, comuna, total)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);

            consulta.setLong(1, usuarioId);
            consulta.setString(2, datos.nombre());
            consulta.setString(3, datos.apellidos());
            consulta.setString(4, datos.correo());
            consulta.setString(5, datos.entrega().toUpperCase(Locale.ROOT));
            consulta.setString(6, datos.direccion());
            consulta.setString(7, datos.comuna());
            consulta.setLong(8, total);
            return consulta;
        }, llave);
        return llave.getKey().longValue();
    }

    void insertarDetalle(long pedidoId, long productoId, int cantidad, int precio) {
        jdbc.update("""
                INSERT INTO detalle_pedido
                    (pedido_id, producto_id, cantidad, precio_unitario)
                VALUES (?, ?, ?, ?)
                """, pedidoId, productoId, cantidad, precio);
    }

    boolean descontarStock(long productoId, int cantidad) {
        int filas = jdbc.update("""
                UPDATE producto p
                JOIN categoria c ON c.id = p.categoria_id
                SET p.stock = p.stock - ?
                WHERE p.id = ? AND p.activo = TRUE AND c.activo = TRUE AND p.stock >= ?
                """, cantidad, productoId, cantidad);
        return filas == 1;
    }

        List<PedidoResumen> listarDeUsuario(long usuarioId) {
                String sql = """
                        SELECT p.id, p.fecha, p.estado, p.entrega, p.total, p.codigo_seguimiento,
                                COALESCE(SUM(dp.cantidad), 0) AS cantidad_items
                        FROM pedido p
                        LEFT JOIN detalle_pedido dp ON dp.pedido_id = p.id
                        WHERE p.usuario_id = ?
                        GROUP BY p.id
                        ORDER BY p.fecha DESC
                        """;

                return jdbc.query(sql, (rs, fila) -> new PedidoResumen(
                        rs.getLong("id"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("estado").toLowerCase(Locale.ROOT),
                        rs.getString("entrega").toLowerCase(Locale.ROOT),
                        rs.getLong("total"),
                        rs.getInt("cantidad_items"),
                        rs.getString("codigo_seguimiento")
                ), usuarioId);
        }

    private List<PedidoRespuesta.Item> listarItems(long pedidoId) {
        String sql = """
                SELECT p.id, p.codigo, c.nombre AS categoria, p.nombre,
                       p.marca, p.modelo, p.imagen,
                       dp.precio_unitario AS precio, dp.cantidad
                FROM detalle_pedido dp
                JOIN producto p ON p.id = dp.producto_id
                JOIN categoria c ON c.id = p.categoria_id
                WHERE dp.pedido_id = ?
                ORDER BY dp.id
                """;

        return jdbc.query(sql, (rs, fila) -> new PedidoRespuesta.Item(
                rs.getLong("id"),
                rs.getString("codigo"),
                rs.getString("categoria"),
                rs.getString("nombre"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getString("imagen"),
                rs.getInt("precio"),
                rs.getInt("cantidad")
        ), pedidoId);
    }

    private static final String SELECT_PEDIDO = """
            SELECT p.id, p.fecha, p.estado, p.entrega, p.total,
                   p.nombre_contacto, p.apellidos_contacto, p.correo_contacto,
                   p.direccion, p.comuna,
                   p.codigo_seguimiento, p.fecha_despacho, p.fecha_entrega
            FROM pedido p
            """;

    Optional<PedidoRespuesta> buscarDeUsuario(long usuarioId, long pedidoId) {
        return jdbc.query(SELECT_PEDIDO + " WHERE p.usuario_id = ? AND p.id = ?",
                this::mapearPedido, usuarioId, pedidoId).stream().findFirst();
    }

    Optional<PedidoRespuesta> buscarPorId(long pedidoId) {
        return jdbc.query(SELECT_PEDIDO + " WHERE p.id = ?",
                this::mapearPedido, pedidoId).stream().findFirst();
    }

    private PedidoRespuesta mapearPedido(ResultSet rs, int fila) throws SQLException {
        return new PedidoRespuesta(
                rs.getLong("id"),
                rs.getTimestamp("fecha").toLocalDateTime(),
                rs.getString("nombre_contacto"),
                rs.getString("apellidos_contacto"),
                rs.getString("correo_contacto"),
                rs.getString("entrega").toLowerCase(Locale.ROOT),
                rs.getString("direccion"),
                rs.getString("comuna"),
                rs.getString("estado").toLowerCase(Locale.ROOT),
                rs.getLong("total"),
                rs.getString("codigo_seguimiento"),
                fecha(rs, "fecha_despacho"),
                fecha(rs, "fecha_entrega"),
                listarItems(rs.getLong("id"))
        );
    }

    List<PedidoAdminResumen> listarTodos(Long usuarioId) {
        String sql = """
                SELECT p.id, p.fecha, p.nombre_contacto, p.apellidos_contacto,
                       p.correo_contacto, p.estado, p.entrega, p.total, p.codigo_seguimiento,
                       COALESCE(SUM(dp.cantidad), 0) AS cantidad_items
                FROM pedido p
                LEFT JOIN detalle_pedido dp ON dp.pedido_id = p.id
                WHERE ? IS NULL OR p.usuario_id = ?
                GROUP BY p.id
                ORDER BY p.fecha DESC
                """;

        return jdbc.query(sql, (rs, fila) -> new PedidoAdminResumen(
                rs.getLong("id"),
                rs.getTimestamp("fecha").toLocalDateTime(),
                rs.getString("nombre_contacto") + " " + rs.getString("apellidos_contacto"),
                rs.getString("correo_contacto"),
                rs.getString("estado").toLowerCase(Locale.ROOT),
                rs.getString("entrega").toLowerCase(Locale.ROOT),
                rs.getLong("total"),
                rs.getInt("cantidad_items"),
                rs.getString("codigo_seguimiento")
        ), usuarioId, usuarioId);
    }

    // Lee estado y entrega bloqueando la fila hasta que termine la transacción,
    // así dos admins no pueden cambiar el mismo pedido a la vez.
    Optional<EstadoPedido> bloquearEstado(long pedidoId) {
        return jdbc.query("""
                SELECT estado, entrega FROM pedido WHERE id = ? FOR UPDATE
                """, (rs, fila) -> new EstadoPedido(
                rs.getString("estado"),
                rs.getString("entrega")
        ), pedidoId).stream().findFirst();
    }

    void marcarDespachado(long pedidoId, String codigoSeguimiento) {
        jdbc.update("""
                UPDATE pedido
                SET estado = 'DESPACHADO', codigo_seguimiento = ?, fecha_despacho = NOW()
                WHERE id = ?
                """, codigoSeguimiento, pedidoId);
    }

    void marcarEntregado(long pedidoId) {
        jdbc.update("""
                UPDATE pedido
                SET estado = 'ENTREGADO', fecha_entrega = NOW()
                WHERE id = ?
                """, pedidoId);
    }

    private static LocalDateTime fecha(ResultSet rs, String columna) throws SQLException {
        var valor = rs.getTimestamp(columna);
        return valor == null ? null : valor.toLocalDateTime();
    }

    record EstadoPedido(String estado, String entrega) {}
    record ProductoVenta(long id, int precio, int stock) {}
}