package com.dinet.pedidos.domain.exception;

import lombok.Getter;

/**
 * Excepción base para todas las excepciones de dominio.
 * Contiene el tipo de error y un mensaje descriptivo.
 */
@Getter
public class DomainException extends RuntimeException {
    private final TipoError tipoError;

    /**
     * Constructor con tipo de error y mensaje.
     *
     * @param tipoError el tipo de error
     * @param mensaje el mensaje descriptivo
     */
    public DomainException(TipoError tipoError, String mensaje) {
        super(mensaje);
        this.tipoError = tipoError;
    }

    /**
     * Constructor con tipo de error, mensaje y causa.
     *
     * @param tipoError el tipo de error
     * @param mensaje el mensaje descriptivo
     * @param causa la causa de la excepción
     */
    public DomainException(TipoError tipoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.tipoError = tipoError;
    }
}
