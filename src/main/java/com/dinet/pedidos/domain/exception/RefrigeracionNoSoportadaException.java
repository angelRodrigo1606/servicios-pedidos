package com.dinet.pedidos.domain.exception;

import com.dinet.pedidos.domain.model.ZonaId;

/**
 * Excepción lanzada cuando se requiere refrigeración pero la zona no la soporta.
 */
public class RefrigeracionNoSoportadaException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public RefrigeracionNoSoportadaException(String mensaje) {
        super(TipoError.CADENA_FRIO_NO_SOPORTADA, mensaje);
    }

    /**
     * Constructor con zona que no soporta refrigeración.
     *
     * @param zonaId el identificador de la zona
     */
    public RefrigeracionNoSoportadaException(ZonaId zonaId) {
        super(TipoError.CADENA_FRIO_NO_SOPORTADA, 
              String.format("La zona '%s' no soporta refrigeración para este pedido", zonaId.getValor()));
    }
}
