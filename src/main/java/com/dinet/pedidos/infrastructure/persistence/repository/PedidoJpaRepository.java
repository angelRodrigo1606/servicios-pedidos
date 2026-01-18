package com.dinet.pedidos.infrastructure.persistence.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.infrastructure.persistence.entity.PedidoEntity;

@Repository
public interface PedidoJpaRepository extends JpaRepository<PedidoEntity, UUID> {

    boolean existsByNumeroPedido(String numeroPedido);

    @Query("SELECT p.numeroPedido FROM PedidoEntity p WHERE p.numeroPedido IN :numeros")
    List<String> findByNumeroPedidoIn(@Param("numeros") List<String> numeros);

    default List<NumeroPedido> findByNumeroPedidoInAndReturnNumeroPedido(List<String> numeros) {
        return findByNumeroPedidoIn(numeros).stream()
                .map(NumeroPedido::new)
                .toList();
    }
}