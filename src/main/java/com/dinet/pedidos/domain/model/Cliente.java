package com.dinet.pedidos.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Entidad que representa un Cliente en el dominio (versión simplificada).
 * Contiene solo los atributos necesarios para el dominio.
 */
@Getter
@AllArgsConstructor
public class Cliente {
    private final ClienteId id;
    private final boolean activo;
    private final LocalDateTime createdAt;
}
