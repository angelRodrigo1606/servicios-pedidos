package com.dinet.pedidos.infrastructure.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema; // The import io.swagger cannot be resolved
import java.time.Instant;
import java.util.List;

@Schema(description = "Respuesta de error") // Schema cannot be resolved to a type
public record ErrorResponse(
    @Schema(description = "Código de error") String code,
    @Schema(description = "Mensaje de error") String message,
    @Schema(description = "Detalles del error") List<String> details,
    @Schema(description = "Identificador de correlación") String correlationId,
    @Schema(description = "Timestamp del error") Instant timestamp
) {}
