-- Insertar datos iniciales para clientes
INSERT INTO clientes (id, activo, created_at) VALUES
('1', true, CURRENT_TIMESTAMP),
('2', true, CURRENT_TIMESTAMP),
('3', true, CURRENT_TIMESTAMP),
('4', true, CURRENT_TIMESTAMP),
('5', true, CURRENT_TIMESTAMP);
-- Insertar datos iniciales para zonas
INSERT INTO zonas (id, soporte_refrigeracion, created_at) VALUES
('ZONA1', true, CURRENT_TIMESTAMP),
('ZONA2', true, CURRENT_TIMESTAMP),
('ZONA3', false, CURRENT_TIMESTAMP),
('ZONA4', false, CURRENT_TIMESTAMP),
('ZONA5', false, CURRENT_TIMESTAMP);