package com.dinet.pedidos.infrastructure.rest.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de carga de pedidos")
public record CargaResponse(
    @Schema(description = "Total de registros procesados") int totalProcesados,
    @Schema(description = "Total de registros guardados") int guardados,
    @Schema(description = "Total de registros con error") int conError,
    @Schema(description = "Lista de errores agrupados") List<ErrorDetalleResponse> errores,
    @Schema(description = "Identificador de correlación") String correlationId
) {}
