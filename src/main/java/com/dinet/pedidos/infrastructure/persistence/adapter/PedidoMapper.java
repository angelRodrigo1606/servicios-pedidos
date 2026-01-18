package com.dinet.pedidos.infrastructure.persistence.adapter;

import com.dinet.pedidos.domain.model.ClienteId;
import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.domain.model.Pedido;
import com.dinet.pedidos.domain.model.ZonaId;
import com.dinet.pedidos.infrastructure.persistence.entity.PedidoEntity;

public class PedidoMapper {

    public static PedidoEntity toEntity(Pedido pedido) {
        PedidoEntity entity = new PedidoEntity();
        entity.setId(pedido.getId());
        entity.setNumeroPedido(pedido.getNumeroPedido().getValor());
        entity.setClienteId(pedido.getClienteId().getValor());
        entity.setZonaId(pedido.getZonaId().getValor());
        entity.setEstado(pedido.getEstado());
        entity.setFechaEntrega(pedido.getFechaEntrega());
        entity.setRefrigeracionRequerida(pedido.isRequiereRefrigeracion());
        entity.setCreatedAt(pedido.getCreatedAt());
        entity.setUpdatedAt(pedido.getUpdatedAt());
        return entity;
    }

    public static Pedido toDomain(PedidoEntity entity) {
        // Usar factory method de Pedido
        return Pedido.reconstruct(
            entity.getId(),
            new NumeroPedido(entity.getNumeroPedido()),
            new ClienteId(entity.getClienteId()),
            new ZonaId(entity.getZonaId()),
            entity.getFechaEntrega(),
            entity.getEstado(),
            entity.getRefrigeracionRequerida(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}