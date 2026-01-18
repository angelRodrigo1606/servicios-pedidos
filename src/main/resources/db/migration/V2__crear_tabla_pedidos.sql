-- Crear tabla pedidos
CREATE TABLE pedidos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    numero_pedido VARCHAR NOT NULL UNIQUE,
    cliente_id VARCHAR NOT NULL REFERENCES clientes(id),
    zona_id VARCHAR NOT NULL REFERENCES zonas(id),
    estado VARCHAR NOT NULL CHECK (estado IN ('PENDIENTE', 'CONFIRMADO', 'ENVIADO', 'ENTREGADO', 'CANCELADO')),
    fecha_entrega DATE NOT NULL,
    refrigeracion_requerida BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índice único en numero_pedido (ya cubierto por UNIQUE)
-- Índice compuesto en (estado, fecha_entrega)
CREATE INDEX idx_pedidos_estado_fecha ON pedidos (estado, fecha_entrega);