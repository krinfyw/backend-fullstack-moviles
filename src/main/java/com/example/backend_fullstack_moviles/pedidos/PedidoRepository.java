package com.example.backend_fullstack_moviles.pedidos;

import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
                WHERE p.id = ? AND p.activo = TRUE
                FOR UPDATE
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
                UPDATE producto
                SET stock = stock - ?
                WHERE id = ? AND activo = TRUE AND stock >= ?
                """, cantidad, productoId, cantidad);
        return filas == 1;
    }

    List<PedidoRespuesta> listarDeUsuario(long usuarioId) {
        String sql = """
                SELECT id, fecha, nombre_contacto, apellidos_contacto,
                       correo_contacto, entrega, direccion, comuna, estado, total
                FROM pedido
                WHERE usuario_id = ?
                ORDER BY fecha DESC
                """;

        List<CabeceraPedido> cabeceras = jdbc.query(sql, (rs, fila) ->
                new CabeceraPedido(
                        rs.getLong("id"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("nombre_contacto"),
                        rs.getString("apellidos_contacto"),
                        rs.getString("correo_contacto"),
                        rs.getString("entrega"),
                        rs.getString("direccion"),
                        rs.getString("comuna"),
                        rs.getString("estado"),
                        rs.getLong("total")
                ), usuarioId);

        List<PedidoRespuesta> pedidos = new ArrayList<>();

        for (CabeceraPedido pedido : cabeceras) {
            pedidos.add(new PedidoRespuesta(
                    pedido.id(),
                    pedido.fecha(),
                    pedido.nombre(),
                    pedido.apellidos(),
                    pedido.correo(),
                    pedido.entrega().toLowerCase(Locale.ROOT),
                    pedido.direccion(),
                    pedido.comuna(),
                    pedido.estado().toLowerCase(Locale.ROOT),
                    pedido.total(),
                    listarItems(pedido.id())
            ));
        }
        return pedidos;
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

    private record CabeceraPedido(
            long id,
            LocalDateTime fecha,
            String nombre,
            String apellidos,
            String correo,
            String entrega,
            String direccion,
            String comuna,
            String estado,
            long total
    ) {}
    record ProductoVenta(long id, int precio, int stock) {}
}