package com.dinet.pedidos.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Agregado raíz que representa un Pedido en el dominio.
 * Encapsula las reglas de negocio y validaciones del pedido.
 */
@Getter
@EqualsAndHashCode(of = "id")
public class Pedido {
    private final UUID id;
    private final NumeroPedido numeroPedido;
    private final ClienteId clienteId;
    private final ZonaId zonaId;
    private final LocalDate fechaEntrega;
    @Setter(AccessLevel.PACKAGE)
    private EstadoPedido estado;
    private final boolean requiereRefrigeracion;
    private final LocalDateTime createdAt;
    @Setter(AccessLevel.PACKAGE)
    private LocalDateTime updatedAt;

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    /**
     * Constructor privado para forzar el uso del factory method.
     */
    private Pedido(
            UUID id,
            NumeroPedido numeroPedido,
            ClienteId clienteId,
            ZonaId zonaId,
            LocalDate fechaEntrega,
            EstadoPedido estado,
            boolean requiereRefrigeracion,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.numeroPedido = numeroPedido;
        this.clienteId = clienteId;
        this.zonaId = zonaId;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
        this.requiereRefrigeracion = requiereRefrigeracion;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method para crear un nuevo pedido.
     * Valida las reglas de negocio antes de crear la instancia.
     *
     * @param numeroPedido el número de pedido
     * @param clienteId el identificador del cliente
     * @param zonaId el identificador de la zona
     * @param fechaEntrega la fecha de entrega
     * @param requiereRefrigeracion si el pedido requiere refrigeración
     * @return una nueva instancia de Pedido
     * @throws IllegalArgumentException si alguna validación falla
     */
    public static Pedido crear(
            NumeroPedido numeroPedido,
            ClienteId clienteId,
            ZonaId zonaId,
            LocalDate fechaEntrega,
            boolean requiereRefrigeracion
    ) {
        validarFechaEntrega(fechaEntrega);
        validarParametrosNoNulos(numeroPedido, clienteId, zonaId, fechaEntrega);

        LocalDateTime ahora = LocalDateTime.now(ZONA_LIMA);
        return new Pedido(
                UUID.randomUUID(),
                numeroPedido,
                clienteId,
                zonaId,
                fechaEntrega,
                EstadoPedido.PENDIENTE,
                requiereRefrigeracion,
                ahora,
                ahora
        );
    }

    /**
     * Factory method para reconstruir un pedido desde la persistencia.
     * Se utiliza al cargar desde la base de datos sin validar reglas de negocio.
     */
    public static Pedido reconstruct(
            UUID id,
            NumeroPedido numeroPedido,
            ClienteId clienteId,
            ZonaId zonaId,
            LocalDate fechaEntrega,
            EstadoPedido estado,
            boolean requiereRefrigeracion,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new Pedido(
                id,
                numeroPedido,
                clienteId,
                zonaId,
                fechaEntrega,
                estado,
                requiereRefrigeracion,
                createdAt,
                updatedAt
        );
    }

    /**
     * Valida que la fecha de entrega no sea en el pasado.
     */
    private static void validarFechaEntrega(LocalDate fechaEntrega) {
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("La fecha de entrega no puede ser nula");
        }

        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        if (fechaEntrega.isBefore(hoy)) {
            throw new IllegalArgumentException(
                    String.format("La fecha de entrega no puede ser en el pasado. Fecha proporcionada: %s, Fecha actual: %s",
                            fechaEntrega, hoy)
            );
        }
    }

    /**
     * Valida que los parámetros obligatorios no sean nulos.
     */
    private static void validarParametrosNoNulos(
            NumeroPedido numeroPedido,
            ClienteId clienteId,
            ZonaId zonaId,
            LocalDate fechaEntrega
    ) {
        if (numeroPedido == null) {
            throw new IllegalArgumentException("El número de pedido no puede ser nulo");
        }
        if (clienteId == null) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser nulo");
        }
        if (zonaId == null) {
            throw new IllegalArgumentException("El identificador de la zona no puede ser nulo");
        }
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("La fecha de entrega no puede ser nula");
        }
    }

    /**
     * Cambia el estado del pedido a CONFIRMADO.
     */
    public void confirmar() {
        if (this.estado != EstadoPedido.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden confirmar pedidos en estado PENDIENTE");
        }
        this.estado = EstadoPedido.CONFIRMADO;
        this.updatedAt = LocalDateTime.now(ZONA_LIMA);
    }

    /**
     * Cambia el estado del pedido a ENTREGADO.
     */
    public void entregar() {
        if (this.estado != EstadoPedido.CONFIRMADO) {
            throw new IllegalStateException("Solo se pueden entregar pedidos en estado CONFIRMADO");
        }
        this.estado = EstadoPedido.ENTREGADO;
        this.updatedAt = LocalDateTime.now(ZONA_LIMA);
    }
}
