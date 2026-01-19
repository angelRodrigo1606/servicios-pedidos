package com.dinet.pedidos.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValueObjectsTest {

    @Nested
    @DisplayName("NumeroPedido Value Object")
    class NumeroPedidoTest {

        @Test
        @DisplayName("Debe crear instancia con valor válido")
        void debeCrearInstanciaValida() {
            NumeroPedido numero = new NumeroPedido("PED123");
            assertEquals("PED123", numero.getValor());
        }

        @Test
        @DisplayName("Debe lanzar excepción si es nulo")
        void debeFallarSiNulo() {
            assertThrows(IllegalArgumentException.class, () -> new NumeroPedido(null));
        }

        @ParameterizedTest
        @ValueSource(strings = { "", "   " })
        @DisplayName("Debe lanzar excepción si está vacío o en blanco")
        void debeFallarSiVacio(String valor) {
            assertThrows(IllegalArgumentException.class, () -> new NumeroPedido(valor));
        }

        @ParameterizedTest
        @ValueSource(strings = { "PED-123", "PED_123", "PED.123" })
        @DisplayName("Debe lanzar excepción si contiene caracteres no alfanuméricos")
        void debeFallarSiCaracteresInvalidos(String valor) {
            assertThrows(IllegalArgumentException.class, () -> new NumeroPedido(valor));
        }

        @Test
        @DisplayName("Debe ser igual a otro objeto con el mismo valor")
        void debeRespetarIgualdad() {
            NumeroPedido n1 = new NumeroPedido("A1");
            NumeroPedido n2 = new NumeroPedido("A1");
            NumeroPedido n3 = new NumeroPedido("B2");

            assertEquals(n1, n2);
            assertEquals(n1.hashCode(), n2.hashCode());
            assertNotEquals(n1, n3);
        }
    }

    @Nested
    @DisplayName("ClienteId Value Object")
    class ClienteIdTest {

        @Test
        @DisplayName("Debe crear instancia válida")
        void debeCrearInstanciaValida() {
            ClienteId id = new ClienteId("CLI1");
            assertEquals("CLI1", id.getValor());
        }

        @Test
        @DisplayName("Debe lanzar excepción si es nulo")
        void debeFallarSiNulo() {
            assertThrows(IllegalArgumentException.class, () -> new ClienteId(null));
        }

        @ParameterizedTest
        @ValueSource(strings = { "", "   " })
        @DisplayName("Debe lanzar excepción si está vacío")
        void debeFallarSiVacio(String valor) {
            assertThrows(IllegalArgumentException.class, () -> new ClienteId(valor));
        }

        @Test
        @DisplayName("Debe verificar igualdad")
        void debeVerificarIgualdad() {
            ClienteId c1 = new ClienteId("1");
            ClienteId c2 = new ClienteId("1");
            assertEquals(c1, c2);
        }
    }

    @Nested
    @DisplayName("ZonaId Value Object")
    class ZonaIdTest {

        @Test
        @DisplayName("Debe crear instancia válida")
        void debeCrearInstanciaValida() {
            ZonaId id = new ZonaId("Z1");
            assertEquals("Z1", id.getValor());
        }

        @Test
        @DisplayName("Debe lanzar excepción si es nulo")
        void debeFallarSiNulo() {
            assertThrows(IllegalArgumentException.class, () -> new ZonaId(null));
        }

        @ParameterizedTest
        @ValueSource(strings = { "", "   " })
        @DisplayName("Debe lanzar excepción si está vacío")
        void debeFallarSiVacio(String valor) {
            assertThrows(IllegalArgumentException.class, () -> new ZonaId(valor));
        }

        @Test
        @DisplayName("Debe verificar igualdad")
        void debeVerificarIgualdad() {
            ZonaId z1 = new ZonaId("A");
            ZonaId z2 = new ZonaId("A");
            assertEquals(z1, z2);
        }
    }
}
