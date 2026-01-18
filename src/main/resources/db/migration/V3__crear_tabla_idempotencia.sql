-- Crear tabla cargas_idempotencia
CREATE TABLE cargas_idempotencia (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idempotency_key VARCHAR NOT NULL,
    archivo_hash VARCHAR NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índice único compuesto en (idempotency_key, archivo_hash)
CREATE UNIQUE INDEX idx_cargas_idempotencia_key_hash ON cargas_idempotencia (idempotency_key, archivo_hash);