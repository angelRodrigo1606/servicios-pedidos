package com.dinet.pedidos.domain.exception;

import com.dinet.pedidos.domain.model.ClienteId;

/**
 * Excepción lanzada cuando no se encuentra un cliente.
 */
public class ClienteNoEncontradoException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public ClienteNoEncontradoException(String mensaje) {
        super(TipoError.CLIENTE_NO_ENCONTRADO, mensaje);
    }

    /**
     * Constructor con identificador del cliente no encontrado.
     *
     * @param clienteId el identificador del cliente
     */
    public ClienteNoEncontradoException(ClienteId clienteId) {
        super(TipoError.CLIENTE_NO_ENCONTRADO, 
              String.format("Cliente con ID '%s' no encontrado", clienteId.getValor()));
    }
}
