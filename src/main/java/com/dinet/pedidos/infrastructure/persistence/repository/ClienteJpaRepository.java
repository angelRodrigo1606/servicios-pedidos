package com.dinet.pedidos.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dinet.pedidos.infrastructure.persistence.entity.ClienteEntity;

@Repository
public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, String> {

    @Query("SELECT c FROM ClienteEntity c WHERE c.id IN :ids")
    List<ClienteEntity> findByIdIn(@Param("ids") List<String> ids);
}