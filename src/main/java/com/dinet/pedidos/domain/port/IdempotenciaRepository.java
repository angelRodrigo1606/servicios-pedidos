package com.dinet.pedidos.domain.port;

/**
 * Puerto de salida (driven) para el control de idempotencia.
 * La infraestructura implementará esta interfaz para evitar cargas duplicadas.
 */
public interface IdempotenciaRepository {

    /**
     * Verifica si ya existe una carga con la misma clave de idempotencia y hash de archivo.
     *
     * @param idempotencyKey la clave de idempotencia
     * @param archivoHash el hash del archivo
     * @return true si ya existe la carga, false en caso contrario
     */
    boolean existeCarga(String idempotencyKey, String archivoHash);

    /**
     * Registra una nueva carga en el sistema de idempotencia.
     *
     * @param idempotencyKey la clave de idempotencia
     * @param archivoHash el hash del archivo
     */
    void registrarCarga(String idempotencyKey, String archivoHash);
}
