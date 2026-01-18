package com.dinet.pedidos.domain.port;

import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Puerto de salida (driven) para la persistencia de zonas.
 * La infraestructura implementará esta interfaz.
 */
public interface ZonaRepository {

    /**
     * Busca una zona por su identificador.
     *
     * @param id el identificador de la zona
     * @return Optional con la zona si existe, Optional.empty() en caso contrario
     */
    Optional<Zona> buscarPorId(ZonaId id);

    /**
     * Busca múltiples zonas por sus identificadores de forma eficiente.
     *
     * @param ids el conjunto de identificadores de zonas
     * @return mapa con las zonas encontradas, indexadas por su ID
     */
    Map<ZonaId, Zona> buscarPorIds(Set<ZonaId> ids);
}
