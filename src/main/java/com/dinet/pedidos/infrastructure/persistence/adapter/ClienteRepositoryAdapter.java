package com.dinet.pedidos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.dinet.pedidos.domain.model.Cliente;
import com.dinet.pedidos.domain.model.ClienteId;
import com.dinet.pedidos.domain.port.ClienteRepository;
import com.dinet.pedidos.infrastructure.persistence.repository.ClienteJpaRepository;

@Repository
public class ClienteRepositoryAdapter implements ClienteRepository {

    private final ClienteJpaRepository jpaRepository;

    public ClienteRepositoryAdapter(ClienteJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Cliente> buscarPorId(ClienteId id) {
        return jpaRepository.findById(id.getValor())
                .map(ClienteMapper::toDomain);
    }

    @Override
    public Map<ClienteId, Cliente> buscarPorIds(Set<ClienteId> ids) {
        List<String> idStrings = ids.stream()
                .map(ClienteId::getValor)
                .collect(Collectors.toList());
        return jpaRepository.findByIdIn(idStrings).stream()
                .map(ClienteMapper::toDomain)
                .collect(Collectors.toMap(Cliente::getId, cliente -> cliente));
    }

    @Override
    public boolean existe(ClienteId id) {
        return jpaRepository.existsById(id.getValor());
    }
}