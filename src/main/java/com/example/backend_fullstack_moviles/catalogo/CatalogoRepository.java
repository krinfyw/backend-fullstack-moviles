package com.example.backend_fullstack_moviles.catalogo;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class CatalogoRepository {
    private final JdbcTemplate jdbc;
    CatalogoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<ProductoCatalogo> listar(String categoria) {
        String sql = """
                SELECT p.id, p.codigo, c.nombre AS categoria, p.nombre,
                       p.marca, p.modelo, p.precio, p.stock, p.descripcion, p.imagen,
                       p.precio_anterior
                FROM producto p
                JOIN categoria c ON c.id = p.categoria_id
                WHERE p.activo = TRUE AND c.activo = TRUE
                """;

        if (categoria == null || categoria.isBlank()) {
            sql += " ORDER BY p.id";
            return jdbc.query(sql, (rs, fila) -> new ProductoCatalogo(
                    rs.getLong("id"),
                    rs.getString("codigo"),
                    rs.getString("categoria"),
                    rs.getString("nombre"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getInt("precio"),
                    rs.getInt("stock"),
                    rs.getString("descripcion"),
                    rs.getString("imagen"),
                    rs.getObject("precio_anterior", Integer.class)
            ));
        }

        sql += " AND c.slug = ? ORDER BY p.id";
        return jdbc.query(sql, (rs, fila) -> new ProductoCatalogo(
                rs.getLong("id"),
                rs.getString("codigo"),
                rs.getString("categoria"),
                rs.getString("nombre"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("precio"),
                rs.getInt("stock"),
                rs.getString("descripcion"),
                rs.getString("imagen"),
                rs.getObject("precio_anterior", Integer.class)
        ), categoria);
    }

    List<CategoriaCatalogo> listarCategorias() {
        String sql = """
            SELECT id, nombre, slug, descripcion, imagen
            FROM categoria
            WHERE activo = TRUE
            ORDER BY nombre
            """;

        return jdbc.query(sql, (rs, fila) -> new CategoriaCatalogo(
            rs.getLong("id"),
            rs.getString("nombre"),
            rs.getString("slug"),
            rs.getString("descripcion"),
            rs.getString("imagen")
        ));
    }
}   