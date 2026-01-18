package com.dinet.pedidos.domain.model;

import lombok.Value;

/**
 * Value Object que representa el identificador de un cliente.
 * Es inmutable y valida que el valor no sea vacío.
 */
@Value
public class ClienteId {
    String valor;

    /**
     * Constructor que valida el identificador del cliente.
     * 
     * @param valor el identificador del cliente (no vacío)
     * @throws IllegalArgumentException si el valor es inválido
     */
    public ClienteId(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser nulo o vacío");
        }
        this.valor = valor;
    }
}
