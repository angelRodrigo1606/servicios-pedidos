package com.dinet.pedidos.infrastructure.persistence.adapter;

import com.dinet.pedidos.domain.model.CargaIdempotencia; // Asumiendo existe
import com.dinet.pedidos.infrastructure.persistence.entity.CargaIdempotenciaEntity;

public class CargaIdempotenciaMapper {

    public static CargaIdempotenciaEntity toEntity(CargaIdempotencia carga) {
        CargaIdempotenciaEntity entity = new CargaIdempotenciaEntity();
        entity.setId(carga.getId());
        entity.setIdempotencyKey(carga.getIdempotencyKey());
        entity.setArchivoHash(carga.getArchivoHash());
        entity.setCreatedAt(carga.getCreatedAt());
        return entity;
    }

    public static CargaIdempotencia toDomain(CargaIdempotenciaEntity entity) {
        return new CargaIdempotencia(entity.getId(), entity.getIdempotencyKey(), entity.getArchivoHash(), entity.getCreatedAt());
    }
}