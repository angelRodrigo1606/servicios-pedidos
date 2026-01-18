-- Insertar datos iniciales para clientes
INSERT INTO clientes (id, activo, created_at) VALUES
('CLI-001', true, CURRENT_TIMESTAMP),
('CLI-002', true, CURRENT_TIMESTAMP),
('CLI-003', true, CURRENT_TIMESTAMP),
('CLI-004', true, CURRENT_TIMESTAMP),
('CLI-005', true, CURRENT_TIMESTAMP);

-- Insertar datos iniciales para zonas
INSERT INTO zonas (id, soporte_refrigeracion, created_at) VALUES
('ZONA1', true, CURRENT_TIMESTAMP),
('ZONA2', true, CURRENT_TIMESTAMP),
('ZONA3', false, CURRENT_TIMESTAMP),
('ZONA4', false, CURRENT_TIMESTAMP),
('ZONA5', false, CURRENT_TIMESTAMP);