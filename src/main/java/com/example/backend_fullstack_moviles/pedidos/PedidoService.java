package com.example.backend_fullstack_moviles.pedidos;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class PedidoService {
    private final PedidoRepository repository;

    PedidoService(PedidoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    long crear(long usuarioId, CrearPedidoRequest datos) {
        if ("DESPACHO".equalsIgnoreCase(datos.entrega())
                && (datos.direccion() == null || datos.direccion().isBlank()
                    || datos.comuna() == null || datos.comuna().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Para despacho debes indicar dirección y comuna."
            );
        }

        Set<Long> ids = new HashSet<>();
        for (var item : datos.items()) {
            if (!ids.add(item.id())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No repitas un producto; indica la cantidad en una sola línea."
                );
            }
        }

        Map<Long, PedidoRepository.ProductoVenta> productos = new HashMap<>();
        long total = 0;

        for (var item : datos.items()) {
            var producto = repository.bloquearProducto(item.id())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No existe el producto con id " + item.id() + "."
                    ));

            if (item.cantidad() > producto.stock()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No hay stock suficiente para el producto " + item.id() + "."
                );
            }

            total += (long) producto.precio() * item.cantidad();
            if (total > 4_294_967_295L) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El total del pedido supera el máximo permitido."
                );
            }

            productos.put(item.id(), producto);
        }

        long pedidoId = repository.insertarPedido(usuarioId, datos, total);

        for (var item : datos.items()) {
            var producto = productos.get(item.id());

            if (!repository.descontarStock(item.id(), item.cantidad())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El stock cambió; vuelve a intentar la compra."
                );
            }

            repository.insertarDetalle(
                    pedidoId, item.id(), item.cantidad(), producto.precio()
            );
        }
            return pedidoId;
        }
        java.util.List<PedidoResumen> listarDeUsuario(long usuarioId) {
            return repository.listarDeUsuario(usuarioId);
        }

    PedidoRespuesta detalle(long usuarioId, long pedidoId){
        return repository.buscarDeUsuario(usuarioId, pedidoId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Pedido no encontrado."
        ));
    }

    // ---------- Administración (solo ADMIN) ----------

    java.util.List<PedidoAdminResumen> listarTodos(Long usuarioId) {
        return repository.listarTodos(usuarioId);
    }

    PedidoRespuesta detalleAdmin(long pedidoId) {
        return repository.buscarPorId(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado."));
    }

    /**
     * El estado solo avanza:
     * DESPACHO: PREPARACION -> DESPACHADO -> ENTREGADO
     * RETIRO:   PREPARACION -> ENTREGADO (no se despacha)
     */
    @Transactional
    void cambiarEstado(long pedidoId, String estado, String codigoSeguimiento) {
        String nuevo = estado.toUpperCase(java.util.Locale.ROOT);
        String codigo = codigoSeguimiento == null ? "" : codigoSeguimiento.trim();

        if ("DESPACHADO".equals(nuevo) && codigo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Indica el código de seguimiento del despacho.");
        }
        var actual = repository.bloquearEstado(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado."));

        if (!transicionValida(actual.estado(), nuevo, actual.entrega())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede pasar un pedido de " + actual.estado()
                            + " a " + nuevo + " (entrega " + actual.entrega() + ")."
            );
        }
        switch (nuevo) {
            case "DESPACHADO" -> repository.marcarDespachado(pedidoId, codigo.toUpperCase(java.util.Locale.ROOT));
            case "ENTREGADO" -> repository.marcarEntregado(pedidoId);
            default -> throw new IllegalStateException("Estado no esperado: " + nuevo);
        }
    }

    private static boolean transicionValida(String actual, String nuevo, String entrega) {
        return switch (actual) {
            case "PREPARACION" -> "DESPACHO".equals(entrega)
                    ? "DESPACHADO".equals(nuevo)
                    : "ENTREGADO".equals(nuevo);
            case "DESPACHADO" -> "ENTREGADO".equals(nuevo);
            default -> false;
        };
    }
}