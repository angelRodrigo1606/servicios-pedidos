package com.dinet.pedidos.domain.service;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dinet.pedidos.domain.exception.EstadoInvalidoException;
import com.dinet.pedidos.domain.exception.FechaEntregaInvalidaException;
import com.dinet.pedidos.domain.exception.NumeroPedidoInvalidoException;
import com.dinet.pedidos.domain.exception.RefrigeracionNoSoportadaException;
import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;

/**
 * Tests para ValidadorPedido.
 * Cubre validación de número de pedido, estado, fecha de entrega y refrigeración.
 * Cobertura objetivo: > 80%
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ValidadorPedido Tests")
class ValidadorPedidoTest {

    private ValidadorPedido validador;

    @Mock
    private Zona zonaMock;

    @BeforeEach
    void setUp() {
        validador = new ValidadorPedido();
    }

    // =====================================================================
    // Tests para validarNumeroPedido
    // =====================================================================

    @Test
    @DisplayName("Debe validar número de pedido válido (alfanumérico)")
    void testValidarNumeroPedidoValido() {
        // Arrange
        String[] numerosValidos = {"PED001", "PED123", "ABC", "123", "P1D2", "pedido123"};

        // Act & Assert - No debe lanzar excepción
        for (String numero : numerosValidos) {
            assertThatNoException()
                .as("Número de pedido válido: " + numero)
                .isThrownBy(() -> validador.validarNumeroPedido(numero));
        }
    }

    @Test
    @DisplayName("Debe rechazar número de pedido con espacios")
    void testValidarNumeroPedidoInvalido_conEspacios() {
        // Arrange
        String numeroPedidoConEspacios = "PED 001";

        // Act & Assert
        assertThatThrownBy(() -> validador.validarNumeroPedido(numeroPedidoConEspacios))
            .isInstanceOf(NumeroPedidoInvalidoException.class)
            .hasMessageContaining("alfanumérico");
    }

    @Test
    @DisplayName("Debe rechazar número de pedido vacío o nulo")
    void testValidarNumeroPedidoInvalido_vacio() {
        // Act & Assert
        assertThatThrownBy(() -> validador.validarNumeroPedido(""))
            .isInstanceOf(NumeroPedidoInvalidoException.class);

        assertThatThrownBy(() -> validador.validarNumeroPedido("   "))
            .isInstanceOf(NumeroPedidoInvalidoException.class);

        assertThatThrownBy(() -> validador.validarNumeroPedido(null))
            .isInstanceOf(NumeroPedidoInvalidoException.class);
    }

    @Test
    @DisplayName("Debe rechazar número de pedido con caracteres especiales")
    void testValidarNumeroPedidoInvalido_caracteresEspeciales() {
        // Arrange
        String[] numerosInvalidos = {
            "PED-001",
            "PED@001",
            "PED#001",
            "PED$001",
            "PED.001",
            "PED,001",
            "PED/001",
            "PED!001"
        };

        // Act & Assert
        for (String numero : numerosInvalidos) {
            assertThatThrownBy(() -> validador.validarNumeroPedido(numero))
                .as("Número con caracteres especiales: " + numero)
                .isInstanceOf(NumeroPedidoInvalidoException.class);
        }
    }

    // =====================================================================
    // Tests para validarEstado
    // =====================================================================

    @Test
    @DisplayName("Debe validar estado válido (PENDIENTE, CONFIRMADO, ENTREGADO)")
    void testValidarEstadoValido() {
        // Arrange
        String[] estadosValidos = {"PENDIENTE", "CONFIRMADO", "ENTREGADO"};

        // Act & Assert
        for (String estado : estadosValidos) {
            assertThatNoException()
                .as("Estado válido: " + estado)
                .isThrownBy(() -> validador.validarEstado(estado));
        }
    }

    @Test
    @DisplayName("Debe validar estado válido (case-insensitive)")
    void testValidarEstadoValido_caseInsensitive() {
        // Arrange
        String[] estadosValidos = {"pendiente", "confirmado", "entregado",
                                   "PENDIENTE", "Confirmado", "EnTrEgAdO"};

        // Act & Assert
        for (String estado : estadosValidos) {
            assertThatNoException()
                .as("Estado válido (case-insensitive): " + estado)
                .isThrownBy(() -> validador.validarEstado(estado));
        }
    }

    @Test
    @DisplayName("Debe rechazar estado inválido")
    void testValidarEstadoInvalido() {
        // Arrange
        String[] estadosInvalidos = {"INVALIDO", "EN_PROCESO", "ARCHIVADO", "ENVIADO", ""};

        // Act & Assert
        for (String estado : estadosInvalidos) {
            assertThatThrownBy(() -> validador.validarEstado(estado))
                .as("Estado inválido: " + estado)
                .isInstanceOf(EstadoInvalidoException.class);
        }
    }

    @Test
    @DisplayName("Debe rechazar estado nulo o en blanco")
    void testValidarEstadoInvalido_nulo() {
        // Act & Assert
        assertThatThrownBy(() -> validador.validarEstado(null))
            .isInstanceOf(EstadoInvalidoException.class);

        assertThatThrownBy(() -> validador.validarEstado(""))
            .isInstanceOf(EstadoInvalidoException.class);

        assertThatThrownBy(() -> validador.validarEstado("   "))
            .isInstanceOf(EstadoInvalidoException.class);
    }

    // =====================================================================
    // Tests para validarFechaEntrega
    // =====================================================================

    @Test
    @DisplayName("Debe validar fecha de entrega válida (fecha futura)")
    void testValidarFechaEntregaValida() {
        // Arrange
        LocalDate fechaFutura = LocalDate.now(ZoneId.of("America/Lima")).plusDays(1);

        // Act & Assert
        assertThatNoException()
            .isThrownBy(() -> validador.validarFechaEntrega(fechaFutura));
    }

    @Test
    @DisplayName("Debe validar fecha de entrega hoy")
    void testValidarFechaEntregaValida_hoy() {
        // Arrange
        LocalDate fechaHoy = LocalDate.now(ZoneId.of("America/Lima"));

        // Act & Assert - Hoy debería ser válido (no en el pasado)
        assertThatNoException()
            .isThrownBy(() -> validador.validarFechaEntrega(fechaHoy));
    }

    @Test
    @DisplayName("Debe rechazar fecha de entrega pasada")
    void testValidarFechaEntregaPasada_deberiaLanzarExcepcion() {
        // Arrange
        LocalDate fechaPasada = LocalDate.now(ZoneId.of("America/Lima")).minusDays(1);

        // Act & Assert
        assertThatThrownBy(() -> validador.validarFechaEntrega(fechaPasada))
            .isInstanceOf(FechaEntregaInvalidaException.class)
            .hasMessageContaining("anterior");
    }

    @Test
    @DisplayName("Debe rechazar fecha de entrega nula")
    void testValidarFechaEntregaInvalida_nula() {
        // Act & Assert
        assertThatThrownBy(() -> validador.validarFechaEntrega(null))
            .isInstanceOf(FechaEntregaInvalidaException.class);
    }

    @Test
    @DisplayName("Debe rechazar fecha de entrega muy antigua")
    void testValidarFechaEntregaInvalida_muyAntigua() {
        // Arrange
        LocalDate hace100Dias = LocalDate.now(ZoneId.of("America/Lima")).minusDays(100);

        // Act & Assert
        assertThatThrownBy(() -> validador.validarFechaEntrega(hace100Dias))
            .isInstanceOf(FechaEntregaInvalidaException.class);
    }

    // =====================================================================
    // Tests para validarRefrigeracion
    // =====================================================================

    @Test
    @DisplayName("Debe validar refrigeración cuando zona soporta y se requiere")
    void testValidarRefrigeracion_zonaConSoporte() {
        // Arrange
        zonaMock = new Zona(new ZonaId("Z1"), true, null);

        // Act & Assert
        assertThatNoException()
            .isThrownBy(() -> validador.validarRefrigeracion(true, zonaMock));
    }

    @Test
    @DisplayName("Debe validar refrigeración cuando no se requiere")
    void testValidarRefrigeracion_noRequerida() {
        // Arrange
        zonaMock = new Zona(new ZonaId("Z1"), false, null);

        // Act & Assert
        assertThatNoException()
            .isThrownBy(() -> validador.validarRefrigeracion(false, zonaMock));
    }

    @Test
    @DisplayName("Debe validar refrigeración cuando zona con soporte pero no se requiere")
    void testValidarRefrigeracion_zonaSoportaPeroNoRequerida() {
        // Arrange
        zonaMock = new Zona(new ZonaId("Z1"), true, null);

        // Act & Assert
        assertThatNoException()
            .isThrownBy(() -> validador.validarRefrigeracion(false, zonaMock));
    }

    @Test
    @DisplayName("Debe rechazar refrigeración cuando zona no soporta y se requiere")
    void testValidarRefrigeracion_zonaSinSoporte_deberiaLanzarExcepcion() {
        // Arrange
        zonaMock = new Zona(new ZonaId("Z2"), false, null);

        // Act & Assert
        assertThatThrownBy(() -> validador.validarRefrigeracion(true, zonaMock))
            .isInstanceOf(RefrigeracionNoSoportadaException.class)
            .hasMessageContaining("Z2");
    }

    @Test
    @DisplayName("Debe rechazar refrigeración cuando zona es nula")
    void testValidarRefrigeracion_zonaNula() {
        // Act & Assert
        assertThatThrownBy(() -> validador.validarRefrigeracion(true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("zona");
    }

    @Test
    @DisplayName("Debe rechazar refrigeración en múltiples zonas sin soporte")
    void testValidarRefrigeracion_multiplasZonasSinSoporte() {
        // Arrange
        String[] zonasIds = {"Z2", "Z3", "Z4"};

        // Act & Assert
        for (String zonaId : zonasIds) {
            Zona zona = new Zona(new ZonaId(zonaId), false, null);
            assertThatThrownBy(() -> validador.validarRefrigeracion(true, zona))
                .as("Zona sin soporte: " + zonaId)
                .isInstanceOf(RefrigeracionNoSoportadaException.class);
        }
    }
}
