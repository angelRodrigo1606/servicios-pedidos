package com.dinet.pedidos.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @Nested
    @DisplayName("1. Factory Method crear()")
    class FactoryMethod {

        @Test
        @DisplayName("Debe crear un pedido con estado inicial PENDIENTE y IDs válidos")
        void debeCrearPedidoCorrectamente() {
            // Given
            NumeroPedido numero = new NumeroPedido("PED001");
            ClienteId cliente = new ClienteId("CLI001");
            ZonaId zona = new ZonaId("ZONA1");
            LocalDate fechaEntrega = LocalDate.now(ZONA_LIMA).plusDays(1);
            boolean requiereRefrigeracion = true;

            // When
            Pedido pedido = Pedido.crear(numero, cliente, zona, fechaEntrega, requiereRefrigeracion);

            // Then
            assertNotNull(pedido.getId(), "El ID no debe ser nulo");
            assertEquals(numero, pedido.getNumeroPedido());
            assertEquals(cliente, pedido.getClienteId());
            assertEquals(zona, pedido.getZonaId());
            assertEquals(fechaEntrega, pedido.getFechaEntrega());
            assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado(), "El estado inicial debe ser PENDIENTE");
            assertTrue(pedido.isRequiereRefrigeracion());
            assertNotNull(pedido.getCreatedAt());
            assertNotNull(pedido.getUpdatedAt());
        }

        @Test
        @DisplayName("Debe lanzar excepción si fecha de entrega es en el pasado")
        void debeLanzarExcepcionFechaPasada() {
            // Given
            NumeroPedido numero = new NumeroPedido("PED002");
            ClienteId cliente = new ClienteId("CLI001");
            ZonaId zona = new ZonaId("ZONA1");
            LocalDate fechaPasada = LocalDate.now(ZONA_LIMA).minusDays(1);

            // When/Then
            assertThrows(IllegalArgumentException.class, () -> Pedido.crear(numero, cliente, zona, fechaPasada, false));
        }
    }

    @Nested
    @DisplayName("2. Transición confirmar()")
    class Confirmar {

        @Test
        @DisplayName("Debe cambiar estado a CONFIRMADO si está en PENDIENTE")
        void debeConfirmarSiPendiente() {
            // Given
            Pedido pedido = crearPedidoBase(EstadoPedido.PENDIENTE);
            LocalDateTime fechaModificacionPrevia = pedido.getUpdatedAt();

            // When
            pedido.confirmar();

            // Then
            assertEquals(EstadoPedido.CONFIRMADO, pedido.getEstado());
            assertTrue(pedido.getUpdatedAt().isAfter(fechaModificacionPrevia)
                    || pedido.getUpdatedAt().isEqual(fechaModificacionPrevia),
                    "updatedAt debe actualizarse");
        }

        @Test
        @DisplayName("Debe lanzar IllegalStateException si ya está CONFIRMADO")
        void debeFallarSiYaConfirmado() {
            // Given
            Pedido pedido = crearPedidoBase(EstadoPedido.CONFIRMADO);

            // When/Then
            assertThrows(IllegalStateException.class, pedido::confirmar);
        }

        @Test
        @DisplayName("Debe lanzar IllegalStateException si está ENTREGADO")
        void debeFallarSiEntregado() {
            // Given
            Pedido pedido = crearPedidoBase(EstadoPedido.ENTREGADO);

            // When/Then
            assertThrows(IllegalStateException.class, pedido::confirmar);
        }
    }

    @Nested
    @DisplayName("3. Transición entregar()")
    class Entregar {

        @Test
        @DisplayName("Debe cambiar estado a ENTREGADO si está en CONFIRMADO")
        void debeEntregarSiConfirmado() {
            // Given
            Pedido pedido = crearPedidoBase(EstadoPedido.CONFIRMADO);
            LocalDateTime fechaModificacionPrevia = pedido.getUpdatedAt();

            // When
            pedido.entregar();

            // Then
            assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());
            assertTrue(pedido.getUpdatedAt().isAfter(fechaModificacionPrevia)
                    || pedido.getUpdatedAt().isEqual(fechaModificacionPrevia),
                    "updatedAt debe actualizarse");
        }

        @Test
        @DisplayName("Debe lanzar IllegalStateException si está en PENDIENTE")
        void debeFallarSiPendiente() {
            // Given
            Pedido pedido = crearPedidoBase(EstadoPedido.PENDIENTE);

            // When/Then
            assertThrows(IllegalStateException.class, pedido::entregar);
        }

        @Test
        @DisplayName("Debe lanzar IllegalStateException si ya está ENTREGADO")
        void debeFallarSiYaEntregado() {
            // Given
            Pedido pedido = crearPedidoBase(EstadoPedido.ENTREGADO);

            // When/Then
            assertThrows(IllegalStateException.class, pedido::entregar);
        }
    }

    // Helper para crear pedidos en estado específico usando reconstruct
    private Pedido crearPedidoBase(EstadoPedido estado) {
        return Pedido.reconstruct(
                java.util.UUID.randomUUID(),
                new NumeroPedido("PEDATEST"),
                new ClienteId("CLI001"),
                new ZonaId("ZONA1"),
                LocalDate.now(ZONA_LIMA).plusDays(5),
                estado,
                false,
                LocalDateTime.now(ZONA_LIMA).minusHours(1),
                LocalDateTime.now(ZONA_LIMA).minusHours(1));
    }
}
