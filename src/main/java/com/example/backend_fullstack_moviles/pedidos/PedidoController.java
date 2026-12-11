package com.example.backend_fullstack_moviles.pedidos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Creación y consulta de pedidos del cliente")
@SecurityRequirement(name = "bearerAuth")
class PedidoController {
    private final PedidoService service;

    PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un pedido y descuenta stock", description = "Requiere rol CLIENTE. El usuario se obtiene del JWT y los precios desde MySQL.")
    @ApiResponse(responseCode = "201", description = "Pedido creado; devuelve su id")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o productos repetidos")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no tiene rol CLIENTE")
    @ApiResponse(responseCode = "404", description = "Producto inexistente o desactivado")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    PedidoCreado crear(
            @Parameter(hidden = true) Authentication usuario,
            @Valid @RequestBody CrearPedidoRequest datos) {

        long usuarioId = Long.parseLong(usuario.getName());
        long pedidoId = service.crear(usuarioId, datos);
        return new PedidoCreado(pedidoId);
    }

    @GetMapping("/mis")
    @Operation(summary = "Lista los pedidos del cliente autenticado", description = "Devuelve únicamente los pedidos asociados al usuario del JWT.")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no tiene rol CLIENTE")
    List<PedidoResumen> misPedidos(
            @Parameter(hidden = true) Authentication usuario) {

        long usuarioId = Long.parseLong(usuario.getName());
        return service.listarDeUsuario(usuarioId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un pedido propio (comprobante)")
    @ApiResponse(responseCode = "200", description = "Comprobante del pedido")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no tiene rol CLIENTE")
    @ApiResponse(responseCode = "404", description = "El pedido no existe o no es del usuario")
    PedidoRespuesta detalle(@Parameter(hidden = true) Authentication usuario,
            @PathVariable long id) {
        long usuarioId = Long.parseLong(usuario.getName());
        return service.detalle(usuarioId, id);
    }

    record PedidoCreado(long id) {
    }
}