INSERT INTO usuarios (nombre, email, password_hash, rol, activo) VALUES
('Jessi Admin', 'admin@serviciotecnico.local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN', TRUE),
('Tecnico Principal', 'tecnico@serviciotecnico.local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'TECNICO', TRUE);

INSERT INTO clientes (dni, nombre_completo, telefono, email, direccion) VALUES
('35123456', 'Cliente Mostrador', '2615550000', 'cliente@ejemplo.com', 'Mendoza Capital');

INSERT INTO accesorios (codigo, nombre, categoria, precio_costo, precio_venta, stock_actual, stock_minimo) VALUES
('ACC-001', 'Mouse Óptico USB', 'Periféricos', 4500.00, 8500.00, 10, 3),
('ACC-002', 'Cable HDMI 2.0 2m', 'Cables', 3000.00, 6500.00, 15, 4);
