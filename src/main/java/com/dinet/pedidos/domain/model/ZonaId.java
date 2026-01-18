package com.dinet.pedidos.domain.model;

import lombok.Value;

/**
 * Value Object que representa el identificador de una zona.
 * Es inmutable y valida que el valor no sea vacío.
 */
@Value
public class ZonaId {
    String valor;

    /**
     * Constructor que valida el identificador de la zona.
     * 
     * @param valor el identificador de la zona (no vacío)
     * @throws IllegalArgumentException si el valor es inválido
     */
    public ZonaId(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El identificador de la zona no puede ser nulo o vacío");
        }
        this.valor = valor;
    }
}
