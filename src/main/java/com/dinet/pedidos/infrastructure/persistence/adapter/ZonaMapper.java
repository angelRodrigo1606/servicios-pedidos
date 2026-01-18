package com.dinet.pedidos.infrastructure.persistence.adapter;

import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;
import com.dinet.pedidos.infrastructure.persistence.entity.ZonaEntity;

public class ZonaMapper {

    public static ZonaEntity toEntity(Zona zona) {
        ZonaEntity entity = new ZonaEntity();
        entity.setId(zona.getId().getValor());
        entity.setSoporteRefrigeracion(zona.isSoporteRefrigeracion());
        entity.setCreatedAt(zona.getCreatedAt());
        return entity;
    }

    public static Zona toDomain(ZonaEntity entity) {
        return new Zona(new ZonaId(entity.getId()), entity.getSoporteRefrigeracion(), entity.getCreatedAt());
    }
}