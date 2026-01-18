package com.dinet.pedidos.infrastructure.rest.controller;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.dinet.pedidos.domain.exception.ClienteNoEncontradoException;
import com.dinet.pedidos.domain.exception.DomainException;
import com.dinet.pedidos.domain.exception.EstadoInvalidoException;
import com.dinet.pedidos.domain.exception.FechaEntregaInvalidaException;
import com.dinet.pedidos.domain.exception.NumeroPedidoInvalidoException;
import com.dinet.pedidos.domain.exception.PedidoDuplicadoException;
import com.dinet.pedidos.domain.exception.RefrigeracionNoSoportadaException;
import com.dinet.pedidos.domain.exception.ZonaNoEncontradaException;
import com.dinet.pedidos.infrastructure.rest.dto.ErrorResponse;

import jakarta.validation.ConstraintViolationException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private String getCorrelationId() {
        return MDC.get("correlationId");
    }

    @ExceptionHandler({
            ClienteNoEncontradoException.class,
            EstadoInvalidoException.class,
            FechaEntregaInvalidaException.class,
            NumeroPedidoInvalidoException.class,
            PedidoDuplicadoException.class,
            RefrigeracionNoSoportadaException.class,
            ZonaNoEncontradaException.class
    })
    public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
        logger.error("Error de dominio", ex);
        ErrorResponse error = new ErrorResponse(
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                Collections.emptyList(),
                getCorrelationId(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        logger.error("Error de validación", ex);
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        ErrorResponse error = new ErrorResponse(
                "ValidationError",
                "Error de validación de campos",
                details,
                getCorrelationId(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        logger.error("Violación de restricción", ex);
        List<String> details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();
        ErrorResponse error = new ErrorResponse(
                "ConstraintViolation",
                "Violación de restricción",
                details,
                getCorrelationId(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        logger.error("Error inesperado", ex);
        ErrorResponse error = new ErrorResponse(
                "InternalServerError",
                ex.getMessage() != null ? ex.getMessage() : "Error interno del servidor",
                Collections.emptyList(),
                getCorrelationId(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
