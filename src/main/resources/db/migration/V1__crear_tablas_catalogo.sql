-- Crear tabla clientes
CREATE TABLE clientes (
    id VARCHAR PRIMARY KEY,
    activo BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Crear tabla zonas
CREATE TABLE zonas (
    id VARCHAR PRIMARY KEY,
    soporte_refrigeracion BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);