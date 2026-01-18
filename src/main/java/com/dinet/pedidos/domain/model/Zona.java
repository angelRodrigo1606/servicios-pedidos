package com.dinet.pedidos.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Entidad que representa una Zona en el dominio (versión simplificada).
 * Contiene solo los atributos necesarios para el dominio.
 */
@Getter
@AllArgsConstructor
public class Zona {
    private final ZonaId id;
    private final boolean soporteRefrigeracion;
    private final LocalDateTime createdAt;
}
