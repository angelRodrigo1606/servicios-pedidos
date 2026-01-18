package com.dinet.pedidos.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dinet.pedidos.infrastructure.persistence.entity.CargaIdempotenciaEntity;

@Repository
public interface CargaIdempotenciaJpaRepository extends JpaRepository<CargaIdempotenciaEntity, UUID> {

    boolean existsByIdempotencyKeyAndArchivoHash(String idempotencyKey, String archivoHash);
}