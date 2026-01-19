package com.dinet.pedidos.infrastructure.persistence.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.dinet.pedidos.domain.model.ClienteId;
import com.dinet.pedidos.domain.model.EstadoPedido;
import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.domain.model.Pedido;
import com.dinet.pedidos.domain.model.ZonaId;
import com.dinet.pedidos.infrastructure.persistence.entity.PedidoEntity;

class PedidoMapperTest {

    @Nested
    @DisplayName("toEntity: Dominio -> JPA Entity")
    class ToEntity {

        @Test
        @DisplayName("Debe mapear todos los campos correctamente a PedidoEntity")
        void debeMapearTodosLosCampos() {
            // Given
            UUID id = UUID.randomUUID();
            NumeroPedido numero = new NumeroPedido("PED123");
            ClienteId cliente = new ClienteId("CLI001");
            ZonaId zona = new ZonaId("ZONA1");
            LocalDate fechaEntrega = LocalDate.of(2026, 12, 31);
            EstadoPedido estado = EstadoPedido.CONFIRMADO;
            boolean requiereFrio = true;
            LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 10, 0);
            LocalDateTime updatedAt = LocalDateTime.of(2026, 1, 2, 15, 30);

            Pedido pedido = Pedido.reconstruct(
                    id, numero, cliente, zona, fechaEntrega, estado, requiereFrio, createdAt, updatedAt);

            // When
            PedidoEntity entity = PedidoMapper.toEntity(pedido);

            // Then
            assertNotNull(entity);
            assertEquals(id, entity.getId());
            assertEquals("PED123", entity.getNumeroPedido());
            assertEquals("CLI001", entity.getClienteId());
            assertEquals("ZONA1", entity.getZonaId());
            assertEquals(fechaEntrega, entity.getFechaEntrega());
            assertEquals(estado, entity.getEstado());
            assertEquals(requiereFrio, entity.getRefrigeracionRequerida());
            assertEquals(createdAt, entity.getCreatedAt());
            assertEquals(updatedAt, entity.getUpdatedAt());
        }

        @Test
        @DisplayName("Debe mapear boolean refrigeración false correctamente")
        void debeMapearRefrigeracionFalse() {
            // Given
            Pedido pedido = Pedido.reconstruct(
                    UUID.randomUUID(),
                    new NumeroPedido("PEDXYZ"),
                    new ClienteId("C1"),
                    new ZonaId("Z1"),
                    LocalDate.now().plusDays(1),
                    EstadoPedido.PENDIENTE,
                    false,
                    LocalDateTime.now(),
                    LocalDateTime.now());

            // When
            PedidoEntity entity = PedidoMapper.toEntity(pedido);

            // Then
            assertEquals(false, entity.getRefrigeracionRequerida());
        }
    }

    @Nested
    @DisplayName("toDomain: JPA Entity -> Dominio")
    class ToDomain {

        @Test
        @DisplayName("Debe reconstruir Pedido desde PedidoEntity")
        void debeReconstruirPedido() {
            // Given
            UUID id = UUID.randomUUID();
            LocalDate fechaEntrega = LocalDate.of(2026, 6, 15);
            LocalDateTime createdAt = LocalDateTime.of(2026, 1, 10, 8, 0);
            LocalDateTime updatedAt = LocalDateTime.of(2026, 1, 11, 9, 0);

            PedidoEntity entity = new PedidoEntity();
            entity.setId(id);
            entity.setNumeroPedido("ABC999");
            entity.setClienteId("CLI999");
            entity.setZonaId("ZONA5");
            entity.setFechaEntrega(fechaEntrega);
            entity.setEstado(EstadoPedido.ENTREGADO);
            entity.setRefrigeracionRequerida(false);
            entity.setCreatedAt(createdAt);
            entity.setUpdatedAt(updatedAt);

            // When
            Pedido pedido = PedidoMapper.toDomain(entity);

            // Then
            assertNotNull(pedido);
            assertEquals(id, pedido.getId());
            assertEquals("ABC999", pedido.getNumeroPedido().getValor());
            assertEquals("CLI999", pedido.getClienteId().getValor());
            assertEquals("ZONA5", pedido.getZonaId().getValor());
            assertEquals(fechaEntrega, pedido.getFechaEntrega());
            assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());
            assertEquals(false, pedido.isRequiereRefrigeracion());
            assertEquals(createdAt, pedido.getCreatedAt());
            assertEquals(updatedAt, pedido.getUpdatedAt());
        }

        @Test
        @DisplayName("Debe preservar refrigeración true al reconstruir")
        void debePreservarRefrigeracionTrue() {
            // Given
            PedidoEntity entity = new PedidoEntity();
            entity.setId(UUID.randomUUID());
            entity.setNumeroPedido("FRIO1");
            entity.setClienteId("C1");
            entity.setZonaId("Z1");
            entity.setFechaEntrega(LocalDate.now().plusDays(1));
            entity.setEstado(EstadoPedido.PENDIENTE);
            entity.setRefrigeracionRequerida(true);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());

            // When
            Pedido pedido = PedidoMapper.toDomain(entity);

            // Then
            assertEquals(true, pedido.isRequiereRefrigeracion());
        }
    }

    @Nested
    @DisplayName("Roundtrip: Dominio -> Entity -> Dominio")
    class Roundtrip {

        @Test
        @DisplayName("Debe preservar todos los datos en ida y vuelta")
        void debePreservarDatosEnRoundtrip() {
            // Given
            UUID id = UUID.randomUUID();
            NumeroPedido numero = new NumeroPedido("RND001");
            ClienteId cliente = new ClienteId("CLRT");
            ZonaId zona = new ZonaId("ZRT");
            LocalDate fechaEntrega = LocalDate.of(2027, 3, 20);
            EstadoPedido estado = EstadoPedido.CONFIRMADO;
            boolean requiereFrio = true;
            LocalDateTime createdAt = LocalDateTime.of(2026, 5, 5, 5, 5);
            LocalDateTime updatedAt = LocalDateTime.of(2026, 6, 6, 6, 6);

            Pedido original = Pedido.reconstruct(
                    id, numero, cliente, zona, fechaEntrega, estado, requiereFrio, createdAt, updatedAt);

            // When
            PedidoEntity entity = PedidoMapper.toEntity(original);
            Pedido reconstruido = PedidoMapper.toDomain(entity);

            // Then
            assertEquals(original.getId(), reconstruido.getId());
            assertEquals(original.getNumeroPedido(), reconstruido.getNumeroPedido());
            assertEquals(original.getClienteId(), reconstruido.getClienteId());
            assertEquals(original.getZonaId(), reconstruido.getZonaId());
            assertEquals(original.getFechaEntrega(), reconstruido.getFechaEntrega());
            assertEquals(original.getEstado(), reconstruido.getEstado());
            assertEquals(original.isRequiereRefrigeracion(), reconstruido.isRequiereRefrigeracion());
            assertEquals(original.getCreatedAt(), reconstruido.getCreatedAt());
            assertEquals(original.getUpdatedAt(), reconstruido.getUpdatedAt());
        }
    }
}
