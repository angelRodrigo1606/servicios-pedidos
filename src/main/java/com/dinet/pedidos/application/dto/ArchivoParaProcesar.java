package com.dinet.pedidos.application.dto;

import java.io.InputStream;

/**
 * Record que representa un archivo CSV para procesar.
 */
public record ArchivoParaProcesar(
        InputStream inputStream,
        String idempotencyKey,
        String archivoHash
) {
    /**
     * Constructor compacto con validaciones.
     */
    public ArchivoParaProcesar {
        if (inputStream == null) {
            throw new IllegalArgumentException("El InputStream no puede ser nulo");
        }
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("La clave de idempotencia no puede ser nula o vacía");
        }
        if (archivoHash == null || archivoHash.isBlank()) {
            throw new IllegalArgumentException("El hash del archivo no puede ser nulo o vacío");
        }
    }
}
