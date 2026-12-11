package com.example.backend_fullstack_moviles.usuarios;

import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
class UsuarioRepository {
    private final JdbcTemplate jdbc;
    UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    private static final String SELECCION = """
            SELECT u.id, u.nombre, u.correo, u.activo, ua.rol
            FROM usuario u
            JOIN usuario_aplicacion ua
                   ON ua.usuario_id = u.id AND ua.aplicacion = 'SONIDO_VIVO'
            """;

    private static final RowMapper<UsuarioResumen> FILA = (rs, fila) -> new UsuarioResumen(
            rs.getLong("id"),
            rs.getString("nombre"),
            rs.getString("correo"),
            rs.getBoolean("activo"),
            rs.getString("rol"));

    List<UsuarioResumen> listar() {
        return jdbc.query(SELECCION + " ORDER BY u.id", FILA);
    }

    Optional<UsuarioResumen> buscar(long id) {
        return jdbc.query(SELECCION + " WHERE u.id = ?", FILA, id).stream().findFirst();
    }

    long crear(String nombre, String correo, String hash, String rol) {
        var claves = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var sql = connection.prepareStatement(
                    "INSERT INTO usuario (nombre, correo, password_hash) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            sql.setString(1, nombre);
            sql.setString(2, correo);
            sql.setString(3, hash);
            return sql;
        }, claves);

        Number id = claves.getKey();
        if (id == null) {
            throw new IllegalStateException("MySQL no generó el ID del usuario.");
        }
        jdbc.update("""
                INSERT INTO usuario_aplicacion (usuario_id, aplicacion, rol)
                VALUES (?, 'SONIDO_VIVO', ?)
                """, id.longValue(), rol);
        return id.longValue();
    }

    int activar(long id) {
        return jdbc.update("""
                UPDATE usuario u
                SET activo = TRUE
                WHERE u.id = ?
                  AND EXISTS (
                      SELECT 1
                      FROM usuario_aplicacion ua
                      WHERE ua.usuario_id = u.id
                        AND ua.aplicacion = 'SONIDO_VIVO'
                  )
                """, id);
    }
    int modificar(long id, String nombre, String correo) {
            return jdbc.update("""
            UPDATE usuario u
            SET nombre = ?, correo = ?
            WHERE u.id = ?
              AND EXISTS (
                  SELECT 1
                  FROM usuario_aplicacion ua
                  WHERE ua.usuario_id = u.id
                    AND ua.aplicacion = 'SONIDO_VIVO'
              )
            """, nombre, correo, id);
    }
    int cambiarRol(long id, String rol) {
        return jdbc.update("""
                UPDATE usuario_aplicacion
                SET rol = ?
                WHERE usuario_id = ? AND aplicacion = 'SONIDO_VIVO'
                """, rol, id);
    }

    int desactivar(long id) {
        return jdbc.update("""
                UPDATE usuario u
                SET activo = FALSE
                WHERE u.id = ?
                  AND EXISTS (
                      SELECT 1
                      FROM usuario_aplicacion ua
                      WHERE ua.usuario_id = u.id
                        AND ua.aplicacion = 'SONIDO_VIVO'
                  )
                """, id);
    }
}