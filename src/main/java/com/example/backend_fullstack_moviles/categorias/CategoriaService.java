package com.example.backend_fullstack_moviles.categorias;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class CategoriaService {
    private final CategoriaRepository repository;

    CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    List<CategoriaAdmin> listarTodas() {
        return repository.listarTodas();
    }

    long crear(CategoriaRequest datos) {
        String nombre = datos.nombre().trim();
        String slug = crearSlug(nombre);
        validarNombreYSlug(nombre, slug, 0);
        return repository.crear(datos, slug);
    }

    void editar(long id, CategoriaRequest datos) {
        if (!repository.existeId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No existe la categoría."
            );
        }

        String nombre = datos.nombre().trim();
        String slug = crearSlug(nombre);
        validarNombreYSlug(nombre, slug, id);
        repository.editar(id, datos, slug);
    }

    void desactivar(long id) {
        cambiarEstado(id, false);
    }

    void activar(long id) {
        cambiarEstado(id, true);
    }

    private void cambiarEstado(long id, boolean activo) {
        if (!repository.existeId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No existe la categoría."
            );
        }

        repository.cambiarActivo(id, activo);
    }

    private void validarNombreYSlug(String nombre, String slug, long excluirId) {
        if (slug.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre debe contener letras o números."
            );
        }

        if (repository.existeNombre(nombre, excluirId)
                || repository.existeSlug(slug, excluirId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una categoría con ese nombre."
            );
        }
    }

    private String crearSlug(String nombre) {
        String sinAcentos = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return sinAcentos.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}