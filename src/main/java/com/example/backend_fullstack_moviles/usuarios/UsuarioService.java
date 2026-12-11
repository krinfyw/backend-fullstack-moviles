package com.example.backend_fullstack_moviles.usuarios;

import java.util.List;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    List<UsuarioResumen> listar() {
        return repository.listar();
    }

    UsuarioResumen obtener(long id) {
        return repository.buscar(id).orElseThrow(UsuarioService::noEncontrado);
    }

    @Transactional
    UsuarioResumen crear(String nombre, String correo, String password, String rol) {
        String nombreLimpio = nombre.strip();
        String correoNormalizado = correo.strip().toLowerCase(Locale.ROOT);
        long id;
        try {
            id = repository.crear(nombreLimpio, correoNormalizado, passwordEncoder.encode(password), rol);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.", ex);
        }
        return new UsuarioResumen(id, nombreLimpio, correoNormalizado, true, rol);
    }

    void modificar(long id, String nombre, String correo) {
        String correoNormalizado = correo.strip().toLowerCase(Locale.ROOT);
        int filas;
        try {
            filas = repository.modificar(id, nombre.strip(), correoNormalizado);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.", ex);
        }
        if (filas == 0) {
            throw noEncontrado();
        }
    }

    void desactivar(long id) {
        if (repository.desactivar(id) == 0) {
            throw noEncontrado();
        }
    }

    void activar(long id) {
        if (repository.activar(id) == 0) {
            throw noEncontrado();
        }
    }

    void cambiarRol(long id, String rol, long adminId) {
        if (id == adminId) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol.");
        }
        if (repository.cambiarRol(id, rol) == 0) {
            throw noEncontrado();
        }
    }

    private static ResponseStatusException noEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
    }
}
