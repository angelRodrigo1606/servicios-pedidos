package com.dinet.pedidos.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "zonas")
public class ZonaEntity {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "soporte_refrigeracion", nullable = false)
    private Boolean soporteRefrigeracion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Boolean getSoporteRefrigeracion() {
        return soporteRefrigeracion;
    }

    public void setSoporteRefrigeracion(Boolean soporteRefrigeracion) {
        this.soporteRefrigeracion = soporteRefrigeracion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}