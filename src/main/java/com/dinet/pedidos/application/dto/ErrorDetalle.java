package com.dinet.pedidos.application.dto;

import com.dinet.pedidos.domain.exception.TipoError;

/**
 * Record que representa el detalle de un error durante el procesamiento.
 */
public record ErrorDetalle(
        int numeroLinea,
        TipoError tipoError,
        String mensaje
) {
    /**
     * Constructor de conveniencia con mensaje formateado.
     */
    public static ErrorDetalle crear(int numeroLinea, TipoError tipoError, String mensaje) {
        return new ErrorDetalle(numeroLinea, tipoError, mensaje);
    }
}
