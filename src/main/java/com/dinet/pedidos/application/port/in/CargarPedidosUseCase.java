package com.dinet.pedidos.application.port.in;

import com.dinet.pedidos.application.dto.ResultadoCarga;

import java.io.InputStream;

/**
 * Puerto de entrada (driving) para el caso de uso de carga de pedidos.
 * Define la operación principal del sistema.
 */
public interface CargarPedidosUseCase {

    /**
     * Ejecuta la carga masiva de pedidos desde un archivo CSV.
     *
     * @param archivoCSV     el stream del archivo CSV con los pedidos
     * @param idempotencyKey clave de idempotencia para evitar cargas duplicadas
     * @return el resultado de la carga con estadísticas y errores
     */
    ResultadoCarga ejecutar(InputStream archivoCSV, String idempotencyKey);
}
