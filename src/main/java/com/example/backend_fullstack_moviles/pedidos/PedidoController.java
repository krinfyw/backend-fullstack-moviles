package com.example.backend_fullstack_moviles.pedidos;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pedidos")
class PedidoController {
    private final PedidoService service;

    PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PedidoCreado crear(
            Authentication usuario,
            @Valid @RequestBody CrearPedidoRequest datos) {
        long usuarioId = Long.parseLong(usuario.getName());
        long pedidoId = service.crear(usuarioId, datos);
        return new PedidoCreado(pedidoId);
    }

    @GetMapping("/mis")
    java.util.List<PedidoRespuesta> misPedidos(Authentication usuario) {
        long usuarioId = Long.parseLong(usuario.getName());
            return service.listarDeUsuario(usuarioId);
    }

    record PedidoCreado(long id) {}
}