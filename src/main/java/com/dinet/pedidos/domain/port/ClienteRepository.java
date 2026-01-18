package com.dinet.pedidos.domain.port;

import com.dinet.pedidos.domain.model.Cliente;
import com.dinet.pedidos.domain.model.ClienteId;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Puerto de salida (driven) para la persistencia de clientes.
 * La infraestructura implementará esta interfaz.
 */
public interface ClienteRepository {

    /**
     * Busca un cliente por su identificador.
     *
     * @param id el identificador del cliente
     * @return Optional con el cliente si existe, Optional.empty() en caso contrario
     */
    Optional<Cliente> buscarPorId(ClienteId id);

    /**
     * Busca múltiples clientes por sus identificadores de forma eficiente.
     *
     * @param ids el conjunto de identificadores de clientes
     * @return mapa con los clientes encontrados, indexados por su ID
     */
    Map<ClienteId, Cliente> buscarPorIds(Set<ClienteId> ids);

    /**
     * Verifica si existe un cliente con el identificador especificado.
     *
     * @param id el identificador del cliente
     * @return true si existe, false en caso contrario
     */
    boolean existe(ClienteId id);
}
