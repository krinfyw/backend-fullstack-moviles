package com.example.backend_fullstack_moviles.pedidos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/pedidos")
@Tag(name = "Pedidos (gestión)", description = "Consulta de todos los pedidos y cambio de estado (ADMIN o VENDEDOR)")
@SecurityRequirement(name = "bearerAuth")
class PedidoAdminController {
    private final PedidoService service;

    PedidoAdminController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista los pedidos", description = "Resumen de cada pedido, del más reciente al más antiguo. Con usuarioId muestra solo los pedidos de ese cliente.")
    List<PedidoAdminResumen> listar(@RequestParam(required = false) Long usuarioId) {
        return service.listarTodos(usuarioId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de cualquier pedido")
    @ApiResponse(responseCode = "404", description = "El pedido no existe")
    PedidoRespuesta detalle(@PathVariable long id) {
        return service.detalleAdmin(id);
    }

    @PutMapping("/{id}/estado")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Cambia el estado de un pedido",
            description = "El estado solo avanza. Despacho: preparacion -> despachado -> entregado. "
                    + "Retiro: preparacion -> entregado. Al pasar a despachado se exige codigoSeguimiento.")
    @ApiResponse(responseCode = "204", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "Estado inválido o falta el código de seguimiento al despachar")
    @ApiResponse(responseCode = "404", description = "El pedido no existe")
    @ApiResponse(responseCode = "409", description = "Transición no permitida")
    void cambiarEstado(@PathVariable long id, @Valid @RequestBody CambiarEstadoRequest datos) {
        service.cambiarEstado(id, datos.estado(), datos.codigoSeguimiento());
    }
}
