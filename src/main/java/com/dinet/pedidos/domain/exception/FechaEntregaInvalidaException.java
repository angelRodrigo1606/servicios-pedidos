package com.dinet.pedidos.domain.exception;

import java.time.LocalDate;

/**
 * Excepción lanzada cuando la fecha de entrega no es válida.
 */
public class FechaEntregaInvalidaException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public FechaEntregaInvalidaException(String mensaje) {
        super(TipoError.FECHA_INVALIDA, mensaje);
    }

    /**
     * Constructor con fecha inválida.
     *
     * @param fechaEntrega la fecha que causó el error
     * @param fechaActual la fecha actual para referencia
     */
    public FechaEntregaInvalidaException(LocalDate fechaEntrega, LocalDate fechaActual) {
        super(TipoError.FECHA_INVALIDA, 
              String.format("La fecha de entrega %s no puede ser anterior a la fecha actual %s", 
                          fechaEntrega, fechaActual));
    }
}
