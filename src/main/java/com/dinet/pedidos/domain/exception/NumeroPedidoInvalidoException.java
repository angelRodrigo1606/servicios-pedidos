package com.dinet.pedidos.domain.exception;

/**
 * Excepción lanzada cuando el número de pedido no es válido.
 */
public class NumeroPedidoInvalidoException extends DomainException {

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje el mensaje descriptivo del error
     */
    public NumeroPedidoInvalidoException(String mensaje) {
        super(TipoError.NUMERO_PEDIDO_INVALIDO, mensaje);
    }

    /**
     * Constructor con número de pedido inválido.
     *
     * @param numeroPedido el número de pedido que causó el error
     */
    public NumeroPedidoInvalidoException(String numeroPedido, String razon) {
        super(TipoError.NUMERO_PEDIDO_INVALIDO, 
              String.format("Número de pedido inválido '%s': %s", numeroPedido, razon));
    }
}
