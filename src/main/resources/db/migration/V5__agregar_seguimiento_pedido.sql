ALTER TABLE pedido
    ADD COLUMN codigo_seguimiento VARCHAR(40) NULL COMMENT 'Código del despacho; se registra al pasar a DESPACHADO.',
    ADD COLUMN fecha_despacho     DATETIME    NULL,
    ADD COLUMN fecha_entrega      DATETIME    NULL;
