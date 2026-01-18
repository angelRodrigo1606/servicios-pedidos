package com.dinet.pedidos.infrastructure.rest.dto;

import java.util.Collections;
import java.util.stream.Collectors;

import com.dinet.pedidos.application.dto.ErrorCarga;
import com.dinet.pedidos.application.dto.ResultadoCarga;

public class DtoMappers {
    public static CargaResponse toCargaResponse(ResultadoCarga resultado, String correlationId) {
        return new CargaResponse(
            resultado.getTotalProcesados(),
            resultado.getExitosos(),
            resultado.getFallidos(),
            resultado.getErrores() != null 
                ? resultado.getErrores().stream()
                    .map(DtoMappers::toErrorDetalleResponse)
                    .collect(Collectors.toList())
                : Collections.emptyList(),
            correlationId
        );
    }

    public static ErrorDetalleResponse toErrorDetalleResponse(ErrorCarga error) {
        return new ErrorDetalleResponse(
            error.getTipoError(),
            error.getMensaje(),
            error.getLinea()
        );
    }
}
