package com.dinet.pedidos.infrastructure.persistence.adapter;

import com.dinet.pedidos.domain.model.Cliente;
import com.dinet.pedidos.domain.model.ClienteId;
import com.dinet.pedidos.infrastructure.persistence.entity.ClienteEntity;

public class ClienteMapper {

    public static ClienteEntity toEntity(Cliente cliente) {
        ClienteEntity entity = new ClienteEntity();
        entity.setId(cliente.getId().getValor());
        entity.setActivo(cliente.isActivo());
        entity.setCreatedAt(cliente.getCreatedAt());
        return entity;
    }

    public static Cliente toDomain(ClienteEntity entity) {
        return new Cliente(new ClienteId(entity.getId()), entity.getActivo(), entity.getCreatedAt());
    }
}