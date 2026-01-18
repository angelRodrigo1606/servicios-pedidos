package com.dinet.pedidos.domain.exception;

import com.dinet.pedidos.domain.model.NumeroPedido;

/**
 * Excepción lanzada cuando se intenta crear un pedido duplicado.
 */
public class PedidoDuplicadoException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public PedidoDuplicadoException(String mensaje) { //Duplicate method PedidoDuplicadoException(String) in type PedidoDuplicadoException
        super(TipoError.DUPLICADO, mensaje);
    }

    /**
     * Constructor con número de pedido duplicado.
     *
     * @param numeroPedido el número de pedido duplicado
     */
    public PedidoDuplicadoException(NumeroPedido numeroPedido) {
        super(TipoError.DUPLICADO, 
              String.format("Ya existe un pedido con el número '%s'", numeroPedido.getValor()));
    }
    
}
