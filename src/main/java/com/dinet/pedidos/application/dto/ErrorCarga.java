package com.dinet.pedidos.application.dto;

import lombok.Builder;
import lombok.Value;

/**
 * DTO que representa un error durante la carga de pedidos.
 */
@Value
@Builder
public class ErrorCarga {
    
    /**
     * Número de línea donde ocurrió el error (en el archivo CSV).
     */
    int linea;
    
    /**
     * Número de pedido que causó el error (si está disponible).
     */
    String numeroPedido;
    
    /**
     * Tipo de error.
     */
    String tipoError;
    
    /**
     * Mensaje descriptivo del error.
     */
    String mensaje;
}
