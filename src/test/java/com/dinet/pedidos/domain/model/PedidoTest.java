package com.dinet.pedidos.domain.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests para el agregado Pedido.
 * Cubre creación, validaciones y operaciones básicas.
 * Cobertura objetivo: > 80%
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pedido Tests")
class PedidoTest {

    private NumeroPedido numeroPedido;
    private ClienteId clienteId;
    private ZonaId zonaId;
    private LocalDate fechaValida;

    @BeforeEach
    void setUp() {
        numeroPedido = new NumeroPedido("PED001");
        clienteId = new ClienteId("1");
        zonaId = new ZonaId("Z1");
        fechaValida = LocalDate.now(ZoneId.of("America/Lima")).plusDays(5);
    }

    // =====================================================================
    // Tests para crear Pedido
    // =====================================================================

    @Test
    @DisplayName("Debe crear un pedido válido con todos los parámetros correctos")
    void testCrearPedidoValido() {
        // Act
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        // Assert
        assertThat(pedido)
            .isNotNull();
        assertThat(pedido.getId())
            .isNotNull()
            .isInstanceOf(UUID.class);
        assertThat(pedido.getNumeroPedido())
            .isEqualTo(numeroPedido);
        assertThat(pedido.getClienteId())
            .isEqualTo(clienteId);
        assertThat(pedido.getZonaId())
            .isEqualTo(zonaId);
        assertThat(pedido.getFechaEntrega())
            .isEqualTo(fechaValida);
        assertThat(pedido.getEstado())
            .isEqualTo(EstadoPedido.PENDIENTE);
        assertThat(pedido.isRequiereRefrigeracion())
            .isFalse();
        assertThat(pedido.getCreatedAt())
            .isNotNull();
        assertThat(pedido.getUpdatedAt())
            .isNotNull();
    }

    @Test
    @DisplayName("Debe crear pedido con refrigeración cuando se especifica")
    void testCrearPedidoConRefrigeracion() {
        // Act
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                true
        );

        // Assert
        assertThat(pedido.isRequiereRefrigeracion())
            .isTrue();
    }

    @Test
    @DisplayName("Debe rechazar creación de pedido con fecha en el pasado")
    void testCrearPedido_conFechaPasada_deberiaLanzarExcepcion() {
        // Arrange
        LocalDate fechaPasada = LocalDate.now(ZoneId.of("America/Lima")).minusDays(1);

        // Act & Assert
        assertThatThrownBy(() -> Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaPasada,
                false
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("pasado");
    }

    @Test
    @DisplayName("Debe rechazar creación de pedido con fecha nula")
    void testCrearPedido_conFechaNula_deberiaLanzarExcepcion() {
        // Act & Assert
        assertThatThrownBy(() -> Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                null,
                false
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("fecha");
    }

    @Test
    @DisplayName("Debe rechazar creación de pedido con número nulo")
    void testCrearPedido_conNumeroPedidoNulo_deberiaLanzarExcepcion() {
        // Act & Assert
        assertThatThrownBy(() -> Pedido.crear(
                null,
                clienteId,
                zonaId,
                fechaValida,
                false
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("número de pedido");
    }

    @Test
    @DisplayName("Debe rechazar creación de pedido con cliente nulo")
    void testCrearPedido_conClienteNulo_deberiaLanzarExcepcion() {
        // Act & Assert
        assertThatThrownBy(() -> Pedido.crear(
                numeroPedido,
                null,
                zonaId,
                fechaValida,
                false
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cliente");
    }

    @Test
    @DisplayName("Debe rechazar creación de pedido con zona nula")
    void testCrearPedido_conZonaNula_deberiaLanzarExcepcion() {
        // Act & Assert
        assertThatThrownBy(() -> Pedido.crear(
                numeroPedido,
                clienteId,
                null,
                fechaValida,
                false
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("zona");
    }

    @Test
    @DisplayName("Debe crear pedido con fecha hoy")
    void testCrearPedido_conFechaHoy() {
        // Arrange
        LocalDate fechaHoy = LocalDate.now(ZoneId.of("America/Lima"));

        // Act
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaHoy,
                false
        );

        // Assert
        assertThat(pedido).isNotNull();
        assertThat(pedido.getFechaEntrega()).isEqualTo(fechaHoy);
    }

    // =====================================================================
    // Tests para Equals y HashCode
    // =====================================================================

    @Test
    @DisplayName("Dos pedidos con el mismo número de pedido deben ser iguales")
    void testEquals_conMismoNumeroPedido() {
        // Arrange
        Pedido pedido1 = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        UUID idPedido1 = pedido1.getId();

        Pedido pedido2 = Pedido.reconstruct(
                idPedido1,
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                EstadoPedido.PENDIENTE,
                false,
                pedido1.getCreatedAt(),
                pedido1.getUpdatedAt()
        );

        // Act & Assert
        assertThat(pedido1)
            .isEqualTo(pedido2);
    }

    @Test
    @DisplayName("Dos pedidos con diferente número de pedido no deben ser iguales")
    void testNotEquals_conDiferenteNumeroPedido() {
        // Arrange
        Pedido pedido1 = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        NumeroPedido otroPedido = new NumeroPedido("PED002");
        Pedido pedido2 = Pedido.crear(
                otroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        // Act & Assert
        assertThat(pedido1)
            .isNotEqualTo(pedido2);
    }

    @Test
    @DisplayName("HashCode debe ser consistente para el mismo pedido")
    void testHashCode_consistente() {
        // Arrange
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        int hashCode1 = pedido.hashCode();
        int hashCode2 = pedido.hashCode();

        // Act & Assert
        assertThat(hashCode1)
            .isEqualTo(hashCode2);
    }

    @Test
    @DisplayName("Dos pedidos iguales deben tener el mismo hashCode")
    void testHashCode_paraObjetosIguales() {
        // Arrange
        Pedido pedido1 = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        UUID idPedido1 = pedido1.getId();

        Pedido pedido2 = Pedido.reconstruct(
                idPedido1,
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                EstadoPedido.PENDIENTE,
                false,
                pedido1.getCreatedAt(),
                pedido1.getUpdatedAt()
        );

        // Act & Assert
        assertThat(pedido1.hashCode())
            .isEqualTo(pedido2.hashCode());
    }

    // =====================================================================
    // Tests para operaciones de cambio de estado
    // =====================================================================

    @Test
    @DisplayName("Debe confirmar un pedido en estado PENDIENTE")
    void testConfirmarPedido_desdePendiente() {
        // Arrange
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        // Act
        pedido.confirmar();

        // Assert
        assertThat(pedido.getEstado())
            .isEqualTo(EstadoPedido.CONFIRMADO);
    }

    @Test
    @DisplayName("Debe rechazar confirmación de pedido que no está PENDIENTE")
    void testConfirmarPedido_noEsPendiente_deberiaLanzarExcepcion() {
        // Arrange
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );
        pedido.confirmar(); // Lo ponemos en CONFIRMADO

        // Act & Assert
        assertThatThrownBy(pedido::confirmar)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("PENDIENTE");
    }

    @Test
    @DisplayName("Debe entregar un pedido en estado CONFIRMADO")
    void testEntregarPedido_desdeConfirmado() {
        // Arrange
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );
        pedido.confirmar();

        // Act
        pedido.entregar();

        // Assert
        assertThat(pedido.getEstado())
            .isEqualTo(EstadoPedido.ENTREGADO);
    }

    @Test
    @DisplayName("Debe rechazar entrega de pedido que no está CONFIRMADO")
    void testEntregarPedido_noEsConfirmado_deberiaLanzarExcepcion() {
        // Arrange
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        // Act & Assert
        assertThatThrownBy(pedido::entregar)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("CONFIRMADO");
    }

    @Test
    @DisplayName("Debe actualizar timestamp al confirmar pedido")
    void testConfirmarPedido_actualizaTimestamp() {
        // Arrange
        Pedido pedido = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );
        var timestampAnterior = pedido.getUpdatedAt();

        // Act
        try {
            Thread.sleep(10); // Pequeña pausa para que cambie el timestamp
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        pedido.confirmar();

        // Assert
        assertThat(pedido.getUpdatedAt())
            .isAfter(timestampAnterior);
    }

    // =====================================================================
    // Tests para reconstruct
    // =====================================================================

    @Test
    @DisplayName("Debe reconstruir un pedido desde persistencia sin validar reglas")
    void testReconstruct_sinValidar() {
        // Arrange
        UUID id = UUID.randomUUID();
        LocalDate fechaPasada = LocalDate.now(ZoneId.of("America/Lima")).minusDays(10);
        Pedido pedidoTemp = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        // Act - reconstruct no valida, puede reconstruir con fecha en pasado
        Pedido pedido = Pedido.reconstruct(
                id,
                numeroPedido,
                clienteId,
                zonaId,
                fechaPasada,
                EstadoPedido.ENTREGADO,
                true,
                pedidoTemp.getCreatedAt(),
                pedidoTemp.getUpdatedAt()
        );

        // Assert
        assertThat(pedido.getId()).isEqualTo(id);
        assertThat(pedido.getFechaEntrega()).isEqualTo(fechaPasada);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.ENTREGADO);
    }

    @Test
    @DisplayName("Debe reconstruir un pedido con estado ENTREGADO")
    void testReconstruct_conEstadoEntregado() {
        // Arrange
        UUID id = UUID.randomUUID();
        Pedido pedidoTemp = Pedido.crear(
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                false
        );

        // Act
        Pedido pedido = Pedido.reconstruct(
                id,
                numeroPedido,
                clienteId,
                zonaId,
                fechaValida,
                EstadoPedido.ENTREGADO,
                false,
                pedidoTemp.getCreatedAt(),
                pedidoTemp.getUpdatedAt()
        );

        // Assert
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.ENTREGADO);
    }
}
