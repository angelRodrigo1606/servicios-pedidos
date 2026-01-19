package com.dinet.pedidos.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.dinet.pedidos.domain.exception.EstadoInvalidoException;
import com.dinet.pedidos.domain.exception.FechaEntregaInvalidaException;
import com.dinet.pedidos.domain.exception.NumeroPedidoInvalidoException;
import com.dinet.pedidos.domain.exception.RefrigeracionNoSoportadaException;
import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;

class ValidadorPedidoTest {

    private ValidadorPedido validador;
    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @BeforeEach
    void setUp() {
        validador = new ValidadorPedido();
    }

    @Nested
    @DisplayName("1. Validar Número de Pedido")
    class ValidarNumeroPedido {

        @Test
        @DisplayName("Debe lanzar excepción si el número es nulo")
        void debeLanzarExcepcionSiEsNulo() {
            NumeroPedidoInvalidoException ex = assertThrows(NumeroPedidoInvalidoException.class,
                    () -> validador.validarNumeroPedido(null));
            assertTrue(ex.getMessage().contains("no puede ser nulo o vacío"));
        }

        @ParameterizedTest
        @ValueSource(strings = { "", "   " })
        @DisplayName("Debe lanzar excepción si el número está vacío o en blanco")
        void debeLanzarExcepcionSiEsVacio(String numero) {
            NumeroPedidoInvalidoException ex = assertThrows(NumeroPedidoInvalidoException.class,
                    () -> validador.validarNumeroPedido(numero));
            assertTrue(ex.getMessage().contains("no puede ser nulo o vacío"));
        }

        @ParameterizedTest
        @ValueSource(strings = { "PED-001", "PED_001", "PED 001", "PED.001" })
        @DisplayName("Debe lanzar excepción si contiene caracteres especiales")
        void debeLanzarExcepcionSiTieneCaracteresEspeciales(String numero) {
            NumeroPedidoInvalidoException ex = assertThrows(NumeroPedidoInvalidoException.class,
                    () -> validador.validarNumeroPedido(numero));
            assertTrue(ex.getMessage().contains("debe ser alfanumérico"));
        }

        @ParameterizedTest
        @ValueSource(strings = { "PED001", "12345", "A1B2C3", "ped001" })
        @DisplayName("Debe pasar si es alfanumérico")
        void debePasarSiEsAlfanumerico(String numero) {
            assertDoesNotThrow(() -> validador.validarNumeroPedido(numero));
        }
    }

    @Nested
    @DisplayName("2. Validar Fecha de Entrega")
    class ValidarFechaEntrega {

        @Test
        @DisplayName("Debe lanzar excepción si fecha es nula")
        void debeLanzarExcepcionSiEsNula() {
            FechaEntregaInvalidaException ex = assertThrows(FechaEntregaInvalidaException.class,
                    () -> validador.validarFechaEntrega(null));
            assertEquals("La fecha de entrega no puede ser nula", ex.getMessage());
        }

        @Test
        @DisplayName("Debe lanzar excepción si la fecha es pasada")
        void debeLanzarExcepcionSiEsPasada() {
            LocalDate ayer = LocalDate.now(ZONA_LIMA).minusDays(1);

            FechaEntregaInvalidaException ex = assertThrows(FechaEntregaInvalidaException.class,
                    () -> validador.validarFechaEntrega(ayer));
            assertTrue(ex.getMessage().contains("no puede ser anterior a la fecha actual"));
        }

        @Test
        @DisplayName("Debe pasar si la fecha es hoy")
        void debePasarSiEsHoy() {
            LocalDate hoy = LocalDate.now(ZONA_LIMA);
            assertDoesNotThrow(() -> validador.validarFechaEntrega(hoy));
        }

        @Test
        @DisplayName("Debe pasar si la fecha es futura")
        void debePasarSiEsFutura() {
            LocalDate agno3000 = LocalDate.of(3000, 1, 1);
            assertDoesNotThrow(() -> validador.validarFechaEntrega(agno3000));
        }
    }

    @Nested
    @DisplayName("3. Validar Refrigeración")
    class ValidarRefrigeracion {

        @Test
        @DisplayName("Debe lanzar excepción si zona es nula")
        void debeLanzarExcepcionSiZonaEsNula() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> validador.validarRefrigeracion(true, null));
            assertEquals("La zona no puede ser nula", ex.getMessage());
        }

        @Test
        @DisplayName("Debe lanzar error si requiere frío y zona no soporta")
        void debeLanzarErrorSiRequeireFrioYZonaNoSoporta() {
            // Given
            Zona zonaSinFrio = new Zona(new ZonaId("Z3"), false, java.time.LocalDateTime.now());

            // When/Then
            RefrigeracionNoSoportadaException ex = assertThrows(RefrigeracionNoSoportadaException.class,
                    () -> validador.validarRefrigeracion(true, zonaSinFrio));
            assertTrue(ex.getMessage().contains("no soporta refrigeración"));
        }

        @Test
        @DisplayName("Debe pasar si requiere frío y zona soporta")
        void debePasarSiRequiereFrioYZonaSoporta() {
            // Given
            Zona zonaConFrio = new Zona(new ZonaId("Z1"), true, java.time.LocalDateTime.now());

            // When/Then
            assertDoesNotThrow(() -> validador.validarRefrigeracion(true, zonaConFrio));
        }

        @Test
        @DisplayName("Debe pasar si no requiere frío, aunque zona no soporte")
        void debePasarSiNoRequiereFrioYZonaNoSoporta() {
            // Given
            Zona zonaSinFrio = new Zona(new ZonaId("Z3"), false, java.time.LocalDateTime.now());

            // When/Then
            assertDoesNotThrow(() -> validador.validarRefrigeracion(false, zonaSinFrio));
        }
    }

    @Nested
    @DisplayName("4. Validar Estado")
    class ValidarEstado {

        @Test
        @DisplayName("Debe lanzar excepción si es nulo o vacío")
        void debeLanzarExcepcionSiNulo() {
            EstadoInvalidoException ex = assertThrows(EstadoInvalidoException.class, () -> validador.validarEstado(""));
            assertTrue(ex.getMessage().contains("El estado no puede ser nulo o vacío"));
        }

        @Test
        @DisplayName("Debe lanzar excepción si el estado no existe")
        void debeLanzarExcepcionSiNoExiste() {
            EstadoInvalidoException ex = assertThrows(EstadoInvalidoException.class,
                    () -> validador.validarEstado("INEXISTENTE"));
            // El mensaje podría ser el nombre del estado inválido
            assertTrue(ex.getMessage().contains("INEXISTENTE"));
        }

        @ParameterizedTest
        @ValueSource(strings = { "PENDIENTE", "pendiente", " Pendiente " })
        @DisplayName("Debe aceptar estados válidos ignorando case y espacios")
        void debeAceptarEstadosValidos(String estadoInput) {
            assertDoesNotThrow(() -> validador.validarEstado(estadoInput));
        }
    }
}
