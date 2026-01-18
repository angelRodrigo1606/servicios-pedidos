package com.dinet.pedidos.domain.service;

import com.dinet.pedidos.domain.exception.EstadoInvalidoException;
import com.dinet.pedidos.domain.exception.FechaEntregaInvalidaException;
import com.dinet.pedidos.domain.exception.NumeroPedidoInvalidoException;
import com.dinet.pedidos.domain.exception.RefrigeracionNoSoportadaException;
import com.dinet.pedidos.domain.model.EstadoPedido;
import com.dinet.pedidos.domain.model.Zona;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Servicio de dominio para validar pedidos.
 * Contiene las reglas de negocio de validación.
 */
public class ValidadorPedido {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private static final String PATRON_ALFANUMERICO = "^[a-zA-Z0-9]+$";

    /**
     * Valida que el número de pedido sea alfanumérico.
     *
     * @param numero el número de pedido a validar
     * @throws NumeroPedidoInvalidoException si el número no es válido
     */
    public void validarNumeroPedido(String numero) {
        if (numero == null || numero.isBlank()) {
            throw new NumeroPedidoInvalidoException(numero, "no puede ser nulo o vacío");
        }

        if (!numero.matches(PATRON_ALFANUMERICO)) {
            throw new NumeroPedidoInvalidoException(numero, "debe ser alfanumérico (solo letras y números)");
        }
    }

    /**
     * Valida que el estado sea válido según el enum EstadoPedido.
     *
     * @param estado el estado a validar
     * @throws EstadoInvalidoException si el estado no es válido
     */
    public void validarEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new EstadoInvalidoException("El estado no puede ser nulo o vacío");
        }

        try {
            EstadoPedido.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new EstadoInvalidoException(estado);
        }
    }

    /**
     * Valida que la fecha de entrega no sea en el pasado.
     * Considera la zona horaria America/Lima.
     *
     * @param fecha la fecha de entrega a validar
     * @throws FechaEntregaInvalidaException si la fecha no es válida
     */
    public void validarFechaEntrega(LocalDate fecha) {
        if (fecha == null) {
            throw new FechaEntregaInvalidaException("La fecha de entrega no puede ser nula");
        }

        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        if (fecha.isBefore(hoy)) {
            throw new FechaEntregaInvalidaException(fecha, hoy);
        }
    }

    /**
     * Valida que si el pedido requiere refrigeración, la zona la soporte.
     *
     * @param requiereRefrigeracion si el pedido requiere refrigeración
     * @param zona la zona de entrega
     * @throws RefrigeracionNoSoportadaException si requiere refrigeración pero la zona no la soporta
     */
    public void validarRefrigeracion(boolean requiereRefrigeracion, Zona zona) {
        if (zona == null) {
            throw new IllegalArgumentException("La zona no puede ser nula");
        }

        if (requiereRefrigeracion && !zona.isSoporteRefrigeracion()) {
            throw new RefrigeracionNoSoportadaException(zona.getId());
        }
    }
}
