package com.dinet.pedidos.domain.exception;

/**
 * Excepción lanzada cuando el estado del pedido no es válido.
 */
public class EstadoInvalidoException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public EstadoInvalidoException(String mensaje) {
        super(TipoError.ESTADO_INVALIDO, mensaje);
    }

    
}
