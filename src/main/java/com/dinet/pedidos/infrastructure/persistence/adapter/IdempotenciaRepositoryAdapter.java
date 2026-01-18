package com.dinet.pedidos.infrastructure.persistence.adapter;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.dinet.pedidos.domain.port.IdempotenciaRepository;
import com.dinet.pedidos.infrastructure.persistence.entity.CargaIdempotenciaEntity;
import com.dinet.pedidos.infrastructure.persistence.repository.CargaIdempotenciaJpaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
@RequiredArgsConstructor
public class IdempotenciaRepositoryAdapter implements IdempotenciaRepository {

    private final CargaIdempotenciaJpaRepository jpaRepository;

    @Override
    public boolean existeCarga(String idempotencyKey, String archivoHash) {
        return jpaRepository.existsByIdempotencyKeyAndArchivoHash(idempotencyKey, archivoHash);
    }

    @Override
    @Transactional
    public void registrarCarga(String idempotencyKey, String archivoHash) {
        try {
            CargaIdempotenciaEntity entity = new CargaIdempotenciaEntity();
            entity.setId(UUID.randomUUID());
            entity.setIdempotencyKey(idempotencyKey);
            entity.setArchivoHash(archivoHash);
            entity.setCreatedAt(LocalDateTime.now());
            jpaRepository.save(entity);
            log.debug("Carga registrada en BD. Key: {}, Hash: {}", idempotencyKey, archivoHash);
        } catch (DataIntegrityViolationException e) {
            log.warn("Constraint violation al registrar carga (idempotencia ya existe): {}", e.getMessage());
            // Ignora el error - es esperado si ya existe esta carga
        } catch (org.springframework.orm.ObjectOptimisticLockingFailureException e) {
            log.warn("Optimistic locking failure al registrar carga (probable concurrencia/duplicado): {}",
                    e.getMessage());
            // Ignora el error - es seguro asumir que la carga ya existe o se está
            // procesando
        } catch (org.hibernate.exception.ConstraintViolationException e) {
            log.warn("Hibernate constraint violation al registrar carga: {}", e.getMessage());
            // Ignora el error - es esperado
        } catch (Exception e) {
            log.error("Error inesperado al registrar carga. Tipo: {}, Mensaje: {}",
                    e.getClass().getName(), e.getMessage(), e);
            log.error("Stack trace completo:", e);
            throw new RuntimeException(
                    "Error registering idempotency data: " + e.getClass().getName() + " - " + e.getMessage(), e);
        }
    }
}