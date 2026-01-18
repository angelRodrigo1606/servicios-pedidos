package com.dinet.pedidos.application.port.out;

/**
 * Puerto de salida para interactuar con el servicio de idempotencia.
 * Permite desacoplar la lógica de negocio de la implementación concreta de
 * idempotencia.
 */
public interface IdempotenciaPort {

    /**
     * Calcula el hash SHA-256 del contenido proporcionado.
     *
     * @param contenido el contenido en bytes
     * @return el hash calculado en formato hexadecimal
     */
    String calcularHashSHA256(byte[] contenido);

    /**
     * Verifica si una carga ya ha sido procesada anteriormente.
     *
     * @param key  la clave de idempotencia
     * @param hash el hash del contenido
     * @return true si ya existe, false en caso contrario
     */
    boolean verificarIdempotencia(String key, String hash);

    /**
     * Registra una carga como procesada.
     *
     * @param key  la clave de idempotencia
     * @param hash el hash del contenido
     */
    void registrarCarga(String key, String hash);
}
