-- =====================================================================================
-- 1. CARGA DE ROLES Y USUARIOS (Seguridad y Actores del Minimarket)
-- =====================================================================================
INSERT INTO rol (id, nombre) VALUES (1, 'ROLE_ADMIN');
INSERT INTO rol (id, nombre) VALUES (2, 'ROLE_CLIENTE');
INSERT INTO rol (id, nombre) VALUES (3, 'ROLE_VENDEDOR');

-- Contraseñas simuladas (en producción irían encriptadas con BCrypt)
INSERT INTO usuario (id, username, password) VALUES (1, 'admin.general', '$2a$10$dummyHashAdminPassword0000000000000000000000000000');
INSERT INTO usuario (id, username, password) VALUES (2, 'carlos.vendedor', '$2a$10$dummyHashVendedorPassword0000000000000000000000000');
INSERT INTO usuario (id, username, password) VALUES (3, 'maria.cliente', '$2a$10$dummyHashClientePassword00000000000000000000000000');
INSERT INTO usuario (id, username, password) VALUES (4, 'juan.perez', '$2a$10$dummyHashCliente2Password0000000000000000000000000');

-- Asignación de Roles a Usuarios (Tabla intermedia usuario_roles)
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (1, 1); -- Admin tiene rol ADMIN
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (2, 3); -- Carlos es VENDEDOR
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (3, 2); -- María es CLIENTE
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (4, 2); -- Juan es CLIENTE

-- =====================================================================================
-- 2. CARGA DE CATEGORÍAS (Catálogo Principal)
-- =====================================================================================
INSERT INTO categoria (id, nombre) VALUES (1, 'Bebestibles y Licores');
INSERT INTO categoria (id, nombre) VALUES (2, 'Despensa y Abarrotes');
INSERT INTO categoria (id, nombre) VALUES (3, 'Limpieza y Hogar');
INSERT INTO categoria (id, nombre) VALUES (4, 'Lácteos y Refrigerados');
INSERT INTO categoria (id, nombre) VALUES (5, 'Snacks y Dulces');
INSERT INTO categoria (id, nombre) VALUES (6, 'Panadería y Pastelería');

-- =====================================================================================
-- 3. CARGA DE PRODUCTOS (12 Ítems con precios CLP y stock en bodega)
-- =====================================================================================
-- Categoría 1: Bebestibles
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (1, 'Leche Entera Colún 1L', 1250.0, 45, 4);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (2, 'Coca-Cola Original 2.5L', 2600.0, 60, 1);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (3, 'Cerveza Cristal Lata 470cc', 1100.0, 120, 1);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (4, 'Agua Mineral Cachantún Sin Gas 1.5L', 1000.0, 30, 1);

-- Categoría 2: Despensa
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (5, 'Arroz Grado 1 Tucapel 1Kg', 1550.0, 80, 2);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (6, 'Aceite de Maravilla Chef 1L', 2800.0, 40, 2);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (7, 'Fideos Tallarines Lucchetti 400g', 850.0, 90, 2);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (8, 'Salsa de Tomates Pomarola 200g', 550.0, 110, 2);

-- Categoría 3: Limpieza
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (9, 'Detergente Líquido Omo 3L', 7990.0, 25, 3);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (10, 'Lavalozas Quix Limón 500ml', 1650.0, 50, 3);

-- Categoría 5 & 6: Snacks y Panadería
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (11, 'Papas Fritas Marco Polo Corte Americano 250g', 2300.0, 35, 5);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (12, 'Pan de Molde Castaña Blanco 500g', 2100.0, 20, 6);

-- =====================================================================================
-- 4. HISTORIAL DE INVENTARIO (Movimientos de Entradas y Salidas de Stock)
-- =====================================================================================
INSERT INTO inventario (id, producto_id, cantidad, tipo_movimiento, fecha_movimiento)
VALUES (1, 1, 50, 'Entrada', '2026-07-01 08:30:00');

INSERT INTO inventario (id, producto_id, cantidad, tipo_movimiento, fecha_movimiento)
VALUES (2, 1, 5, 'Salida', '2026-07-02 11:15:00');

INSERT INTO inventario (id, producto_id, cantidad, tipo_movimiento, fecha_movimiento)
VALUES (3, 2, 60, 'Entrada', '2026-07-03 09:00:00');

INSERT INTO inventario (id, producto_id, cantidad, tipo_movimiento, fecha_movimiento)
VALUES (4, 9, 30, 'Entrada', '2026-07-05 14:20:00');

INSERT INTO inventario (id, producto_id, cantidad, tipo_movimiento, fecha_movimiento)
VALUES (5, 9, 5, 'Salida', '2026-07-06 18:45:00');

-- =====================================================================================
-- 5. CARRITOS DE COMPRA ACTIVOS (Para probar HATEOAS en /api/carritos)
-- =====================================================================================
-- El cliente María (usuario_id = 3) tiene 3 ítems en su carrito de compras hoy
INSERT INTO carrito (id, usuario_id, producto_id, cantidad) VALUES (1, 3, 2, 2); -- 2 Coca-Colas
INSERT INTO carrito (id, usuario_id, producto_id, cantidad) VALUES (2, 3, 11, 1); -- 1 Papas Fritas
INSERT INTO carrito (id, usuario_id, producto_id, cantidad) VALUES (3, 3, 12, 1); -- 1 Pan de Molde

-- El cliente Juan (usuario_id = 4) tiene 1 ítem en su carrito
INSERT INTO carrito (id, usuario_id, producto_id, cantidad) VALUES (4, 4, 3, 6); -- 6 Cervezas Cristal

-- =====================================================================================
-- 6. VENTAS HISTÓRICAS Y DETALLES (Simulación de compras cerradas)
-- =====================================================================================
INSERT INTO venta (id, usuario_id, fecha) VALUES (1, 3, '2026-07-06 19:30:00');

INSERT INTO detalle_venta (id, venta_id, producto_id, cantidad, precio) VALUES (1, 1, 1, 2, 1250.0);
INSERT INTO detalle_venta (id, venta_id, producto_id, cantidad, precio) VALUES (2, 1, 7, 3, 850.0);
INSERT INTO detalle_venta (id, venta_id, producto_id, cantidad, precio) VALUES (3, 1, 8, 2, 550.0);