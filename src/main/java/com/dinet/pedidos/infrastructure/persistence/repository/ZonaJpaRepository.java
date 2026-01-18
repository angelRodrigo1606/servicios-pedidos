package com.dinet.pedidos.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dinet.pedidos.infrastructure.persistence.entity.ZonaEntity;

@Repository
public interface ZonaJpaRepository extends JpaRepository<ZonaEntity, String> {

    @Query("SELECT z FROM ZonaEntity z WHERE z.id IN :ids")
    List<ZonaEntity> findByIdIn(@Param("ids") List<String> ids);
}