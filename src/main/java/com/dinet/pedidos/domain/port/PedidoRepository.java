package com.dinet.pedidos.domain.port;

import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.domain.model.Pedido;

import java.util.List;

/**
 * Puerto de salida (driven) para la persistencia de pedidos.
 * La infraestructura implementará esta interfaz.
 */
public interface PedidoRepository {

    /**
     * Guarda un pedido en el repositorio.
     *
     * @param pedido el pedido a guardar
     * @return el pedido guardado
     */
    Pedido guardar(Pedido pedido);

    /**
     * Guarda múltiples pedidos en el repositorio de forma eficiente.
     *
     * @param pedidos la lista de pedidos a guardar
     * @return la lista de pedidos guardados
     */
    List<Pedido> guardarTodos(List<Pedido> pedidos);

    /**
     * Verifica si existe un pedido con el número especificado.
     *
     * @param numeroPedido el número de pedido a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existePorNumeroPedido(NumeroPedido numeroPedido);

    /**
     * Verifica cuáles números de pedido ya existen en el repositorio.
     *
     * @param numeros la lista de números de pedido a verificar
     * @return la lista de números de pedido que ya existen
     */
    List<NumeroPedido> existenPorNumerosPedidos(List<NumeroPedido> numeros);
}
