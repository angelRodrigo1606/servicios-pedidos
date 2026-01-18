package com.dinet.pedidos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;
import com.dinet.pedidos.domain.port.ZonaRepository;
import com.dinet.pedidos.infrastructure.persistence.repository.ZonaJpaRepository;

@Repository
public class ZonaRepositoryAdapter implements ZonaRepository {

    private final ZonaJpaRepository jpaRepository;

    public ZonaRepositoryAdapter(ZonaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Zona> buscarPorId(ZonaId id) {
        return jpaRepository.findById(id.getValor())
                .map(ZonaMapper::toDomain);
    }

    @Override
    public Map<ZonaId, Zona> buscarPorIds(Set<ZonaId> ids) {
        List<String> idStrings = ids.stream()
                .map(ZonaId::getValor)
                .collect(Collectors.toList());
        return jpaRepository.findByIdIn(idStrings).stream()
                .map(ZonaMapper::toDomain)
                .collect(Collectors.toMap(Zona::getId, zona -> zona));
    }
}