package com.dinet.pedidos.domain.exception;

import com.dinet.pedidos.domain.model.ZonaId;

/**
 * Excepción lanzada cuando no se encuentra una zona.
 */
public class ZonaNoEncontradaException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public ZonaNoEncontradaException(String mensaje) {
        super(TipoError.ZONA_INVALIDA, mensaje);
    }

    /**
     * Constructor con identificador de la zona no encontrada.
     *
     * @param zonaId el identificador de la zona
     */
    public ZonaNoEncontradaException(ZonaId zonaId) {
        super(TipoError.ZONA_INVALIDA, 
              String.format("Zona con ID '%s' no encontrada", zonaId.getValor()));
    }
}
