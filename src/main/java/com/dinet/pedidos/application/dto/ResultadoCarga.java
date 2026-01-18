package com.dinet.pedidos.application.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * DTO que representa el resultado de una carga de pedidos.
 */
@Value
@Builder
public class ResultadoCarga {
    
    /**
     * Número total de pedidos procesados.
     */
    int totalProcesados;
    
    /**
     * Número de pedidos cargados exitosamente.
     */
    int exitosos;
    
    /**
     * Número de pedidos con errores.
     */
    int fallidos;
    
    /**
     * Lista de errores encontrados durante la carga.
     */
    List<ErrorCarga> errores;
    
    /**
     * Indica si la carga fue exitosa (sin errores).
     */
    boolean exitoso;
    
    /**
     * Mensaje general del resultado.
     */
    String mensaje;
}
