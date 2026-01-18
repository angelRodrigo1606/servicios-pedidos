package com.dinet.pedidos.infrastructure.rest.controller;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dinet.pedidos.application.dto.ResultadoCarga;
import com.dinet.pedidos.application.port.in.CargarPedidosUseCase;
import com.dinet.pedidos.infrastructure.rest.dto.CargaResponse;
import com.dinet.pedidos.infrastructure.rest.dto.DtoMappers;
import com.dinet.pedidos.infrastructure.rest.dto.ErrorResponse;
import java.time.Instant;
import java.util.Collections;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;

@Tag(name = "Pedidos", description = "Operaciones de carga masiva de pedidos desde archivos CSV. " +
        "Todas las operaciones requieren autenticación JWT Bearer.")
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final CargarPedidosUseCase cargarPedidosUseCase;

    public PedidoController(CargarPedidosUseCase cargarPedidosUseCase) {
        this.cargarPedidosUseCase = cargarPedidosUseCase;
    }

    @Operation(summary = "Cargar pedidos desde archivo CSV", description = "Procesa un archivo CSV con información de pedidos. "
            +
            "Garantiza idempotencia mediante el header 'Idempotency-Key' y hash SHA-256 del contenido. " +
            "Si se reintenta con el mismo archivo (mismo key + hash), retorna el resultado en caché sin procesar de nuevo. "
            +
            "Maneja concurrencia mediante @Transactional(REQUIRES_NEW) en el registro de idempotencia.", security = @SecurityRequirement(name = "Bearer Authentication"), requestBody = @RequestBody(description = "Archivo CSV multipart/form-data", required = true, content = @Content(mediaType = "multipart/form-data")))
    @ApiResponse(responseCode = "200", description = "Carga procesada exitosamente o retornada de caché (idempotencia)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CargaResponse.class)))
    @ApiResponse(responseCode = "400", description = "Solicitud inválida: archivo vacío, sin Idempotency-Key, o no es CSV")
    @ApiResponse(responseCode = "401", description = "No autenticado: token JWT faltante o inválido")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor al procesar la carga")
    @PostMapping("/cargar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> cargarPedidos(
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
            @RequestParam("file") MultipartFile file) throws IOException {

        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse("BadRequest", "El archivo es nulo o está vacío",
                                Collections.emptyList(), correlationId, Instant.now()));
            }
            if (idempotencyKey == null || idempotencyKey.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse("BadRequest", "El header Idempotency-Key es requerido",
                                Collections.emptyList(), correlationId, Instant.now()));
            }
            if (file.getOriginalFilename() == null || !file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse("BadRequest", "Solo se permiten archivos con extensión .csv",
                                Collections.emptyList(), correlationId, Instant.now()));
            }

            ResultadoCarga resultado = cargarPedidosUseCase.ejecutar(file.getInputStream(), idempotencyKey);
            CargaResponse response = DtoMappers.toCargaResponse(resultado, correlationId);
            return ResponseEntity.ok(response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
