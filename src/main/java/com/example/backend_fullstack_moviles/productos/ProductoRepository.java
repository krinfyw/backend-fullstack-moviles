package com.example.backend_fullstack_moviles.productos;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Statement;

@Repository 
class ProductoRepository {
    private final JdbcTemplate jdbc;

    ProductoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    long crear(ProductoRequest p){
        var llave = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement("""
                INSERT INTO producto (codigo, categoria_id, nombre, marca, modelo, precio, stock, descripcion, imagen, precio_anterior)
                VALUES (?,?,?,?,?,?,?,?,?,?)""", Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, p.codigo());
                ps.setLong(2, p.categoriaId());
                ps.setString(3, p.nombre());
                ps.setString(4, p.marca());
                ps.setString(5, p.modelo());
                ps.setInt(6, p.precio());
                ps.setInt(7, p.stock());
                ps.setString(8, p.descripcion());
                ps.setString(9, p.imagen());
                ps.setObject(10, p.precioAnterior());
                return ps;
        }, llave);
        return llave.getKey().longValue();
    }

    int editar(long id, ProductoRequest p){
        return jdbc.update("""
            UPDATE producto SET codigo = ?, categoria_id = ?, nombre = ?, marca = ?, modelo = ?,
            precio = ?, stock = ?, descripcion = ?, imagen = ?, precio_anterior = ?
            WHERE id = ?""",p.codigo(), p.categoriaId(), p.nombre(), p.marca(), p.modelo(), p.precio(), p.stock(), p.descripcion(), p.imagen(), p.precioAnterior(), id);
    }

    int cambiarActivo(long id, boolean activo){
        return jdbc.update("""
            UPDATE producto SET activo = ? WHERE id = ?""",activo, id);
    }

    int cambiarStock(long id, int stock){
        return jdbc.update("UPDATE producto SET stock = ? WHERE id = ?", stock, id);
    }

    List<ProductoCritico> criticos(int umbral) {
        return jdbc.query("""
            SELECT p.id, p.codigo, p.nombre,
                   c.nombre AS categoria, p.stock
            FROM producto p
            JOIN categoria c ON c.id = p.categoria_id
            WHERE p.activo = TRUE AND p.stock <= ?
            ORDER BY p.stock, p.nombre
            """, (rs, fila) -> new ProductoCritico(
            rs.getLong("id"),
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("categoria"),
            rs.getInt("stock")
        ), umbral);
    }

    List<ProductoAdmin> listarTodos(){
        return jdbc.query("""
            SELECT id, codigo, categoria_id, nombre, marca, modelo, precio, stock, descripcion, imagen, activo, precio_anterior FROM producto ORDER BY id""", (rs, fila) -> new ProductoAdmin(
                rs.getLong("id"),
                rs.getString("codigo"),
                rs.getLong("categoria_id"),
                rs.getString("nombre"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("precio"),
                rs.getInt("stock"),
                rs.getString("descripcion"),
                rs.getString("imagen"),
                rs.getBoolean("activo"),
                rs.getObject("precio_anterior", Integer.class)
            ));
    }
}