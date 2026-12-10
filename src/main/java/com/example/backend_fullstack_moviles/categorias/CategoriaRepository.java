package com.example.backend_fullstack_moviles.categorias;

import java.sql.Statement;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
class CategoriaRepository {
    private final JdbcTemplate jdbc;

    CategoriaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<CategoriaAdmin> listarTodas() {
        return jdbc.query("""
                SELECT id, nombre, slug, descripcion, imagen, activo
                FROM categoria
                ORDER BY nombre
                """, (rs, fila) -> new CategoriaAdmin(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("slug"),
                rs.getString("descripcion"),
                rs.getString("imagen"),
                rs.getBoolean("activo")
        ));
    }

    boolean existeNombre(String nombre, long excluirId) {
        Integer cantidad = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM categoria
                WHERE LOWER(nombre) = LOWER(?) AND id <> ?
                """, Integer.class, nombre, excluirId);

        return cantidad != null && cantidad > 0;
    }

    boolean existeSlug(String slug, long excluirId) {
        Integer cantidad = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM categoria
                WHERE slug = ? AND id <> ?
                """, Integer.class, slug, excluirId);

        return cantidad != null && cantidad > 0;
    }

    boolean existeId(long id) {
    Integer cantidad = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM categoria
            WHERE id = ?
            """, Integer.class, id);

        return cantidad != null && cantidad > 0;
    }

    long crear(CategoriaRequest datos, String slug) {
        var llave = new GeneratedKeyHolder();

        jdbc.update(conexion -> {
            var consulta = conexion.prepareStatement("""
                    INSERT INTO categoria (nombre, slug, descripcion, imagen)
                    VALUES (?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);

            consulta.setString(1, datos.nombre().trim());
            consulta.setString(2, slug);
            consulta.setString(3, datos.descripcion());
            consulta.setString(4, datos.imagen());
            return consulta;
        }, llave);

        return llave.getKey().longValue();
    }

    int editar(long id, CategoriaRequest datos, String slug) {
        return jdbc.update("""
                UPDATE categoria
                SET nombre = ?, slug = ?, descripcion = ?, imagen = ?
                WHERE id = ?
                """,
                datos.nombre().trim(),
                slug,
                datos.descripcion(),
                datos.imagen(),
                id
        );
    }

    int cambiarActivo(long id, boolean activo) {
        return jdbc.update("""
                UPDATE categoria
                SET activo = ?
                WHERE id = ?
                """, activo, id);
    }
}