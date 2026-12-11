ALTER TABLE producto
    ADD COLUMN precio_anterior INT UNSIGNED NULL AFTER precio;
UPDATE producto
SET precio_anterior = CEIL(precio * 1.25 / 1000) * 1000 - 10
WHERE codigo IN ('GA005', 'GE002', 'BT003', 'AM001', 'MI001');
