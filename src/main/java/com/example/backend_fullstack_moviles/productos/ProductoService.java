package com.example.backend_fullstack_moviles.productos;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DuplicateKeyException;

@Service
public class ProductoService {
    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository){
        this.repository = repository;
    }

    List<ProductoAdmin> listarTodos(){
        return repository.listarTodos();
    }
    
    List<ProductoCritico> criticos(int umbral) {
        return repository.criticos(umbral);
    }

    long crear(ProductoRequest p){
        validarOferta(p);
        try{
            return repository.crear(p);
        } catch (DataIntegrityViolationException e){
            throw errores(e);
        }
    }

    void editar(long id, ProductoRequest p){
        validarOferta(p);
        int filas;
        try{
            filas = repository.editar(id, p);
        } catch (DataIntegrityViolationException e){
            throw errores(e);
        }
        if (filas == 0){
            throw noEncontrado();
        }
    }

    void desactivar(long id){
        if(repository.cambiarActivo(id, false) == 0) throw noEncontrado();
    }

    void activar(long id){
        if(repository.cambiarActivo(id, true) == 0) throw noEncontrado();
    }

    void cambiarStock(long id, int stock){
        if(repository.cambiarStock(id, stock) == 0) throw noEncontrado();
    }


    private void validarOferta(ProductoRequest p){
        if (p.precioAnterior() != null && p.precioAnterior() <= p.precio()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio anterior debe ser mayor que el precio actual.");
        }
    }

    private ResponseStatusException errores(DataIntegrityViolationException e){
        if (e instanceof DuplicateKeyException){
            return new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese código.", e);
        }
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría no existe.", e);
    }

    private ResponseStatusException noEncontrado(){
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado.");
    }

}
