package com.dinet.pedidos.application.dto;

import com.dinet.pedidos.domain.exception.TipoError;

import java.util.List;

/**
 * Record que representa errores agrupados por tipo.
 */
public record ErrorAgrupado(
        TipoError tipo,
        int cantidad,
        List<Integer> lineas
) {
    /**
     * Constructor que valida que la cantidad coincida con el tamaño de la lista.
     */
    public ErrorAgrupado {
        if (lineas == null) {
            throw new IllegalArgumentException("La lista de líneas no puede ser nula");
        }
        if (cantidad != lineas.size()) {
            throw new IllegalArgumentException(
                    String.format("La cantidad (%d) no coincide con el número de líneas (%d)", 
                            cantidad, lineas.size())
            );
        }
    }
    
    /**
     * Crea un ErrorAgrupado a partir de una lista de líneas.
     */
    public static ErrorAgrupado crear(TipoError tipo, List<Integer> lineas) {
        return new ErrorAgrupado(tipo, lineas.size(), lineas);
    }
}
