package com.dinet.pedidos.domain.exception;

/**
 * Enum que representa los diferentes tipos de errores de dominio.
 */
public enum TipoError {
    CLIENTE_NO_ENCONTRADO,
    ZONA_INVALIDA,
    FECHA_INVALIDA,
    ESTADO_INVALIDO,
    DUPLICADO,
    CADENA_FRIO_NO_SOPORTADA,
    NUMERO_PEDIDO_INVALIDO
}
