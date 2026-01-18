package com.dinet.pedidos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.domain.model.Pedido;
import com.dinet.pedidos.domain.port.PedidoRepository;
import com.dinet.pedidos.infrastructure.persistence.repository.PedidoJpaRepository;

@Repository
public class PedidoRepositoryAdapter implements PedidoRepository {

    private final PedidoJpaRepository jpaRepository;

    public PedidoRepositoryAdapter(PedidoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        var entity = PedidoMapper.toEntity(pedido);
        var saved = jpaRepository.save(entity);
        return PedidoMapper.toDomain(saved);
    }

    @Override
    public List<Pedido> guardarTodos(List<Pedido> pedidos) {
        var entities = pedidos.stream()
                .map(PedidoMapper::toEntity)
                .collect(Collectors.toList());
        var saved = jpaRepository.saveAll(entities);
        return saved.stream()
                .map(PedidoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existePorNumeroPedido(NumeroPedido numeroPedido) {
        return jpaRepository.existsByNumeroPedido(numeroPedido.getValor());
    }

    @Override
    public List<NumeroPedido> existenPorNumerosPedidos(List<NumeroPedido> numeros) {
        var numerosString = numeros.stream()
                .map(NumeroPedido::getValor)
                .collect(Collectors.toList());
        return jpaRepository.findByNumeroPedidoInAndReturnNumeroPedido(numerosString);
    }
}