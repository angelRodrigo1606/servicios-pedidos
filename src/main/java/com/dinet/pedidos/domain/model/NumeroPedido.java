package com.dinet.pedidos.domain.model;

import lombok.Value;

/**
 * Value Object que representa el número de pedido.
 * Es inmutable y valida que el valor sea alfanumérico y no vacío.
 */
@Value
public class NumeroPedido {
    String valor;

    /**
     * Constructor que valida el número de pedido.
     * 
     * @param valor el número de pedido (alfanumérico, no vacío)
     * @throws IllegalArgumentException si el valor es inválido
     */
    public NumeroPedido(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El número de pedido no puede ser nulo o vacío");
        }
        if (!valor.matches("^[a-zA-Z0-9]+$")) {
            throw new IllegalArgumentException("El número de pedido debe ser alfanumérico");
        }
        this.valor = valor;
    }
}
