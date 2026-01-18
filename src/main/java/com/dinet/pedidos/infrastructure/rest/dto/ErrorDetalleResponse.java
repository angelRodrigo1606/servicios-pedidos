package com.dinet.pedidos.infrastructure.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detalle de error de carga")
public record ErrorDetalleResponse(
    @Schema(description = "Código de error") String code,
    @Schema(description = "Mensaje de error") String message,
    @Schema(description = "Fila del archivo") int row
) {}
