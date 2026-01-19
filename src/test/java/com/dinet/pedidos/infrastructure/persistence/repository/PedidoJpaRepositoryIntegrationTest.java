package com.dinet.pedidos.infrastructure.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.dinet.pedidos.domain.model.EstadoPedido;
import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.infrastructure.persistence.entity.PedidoEntity;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PedidoJpaRepositoryIntegrationTest {

    @Autowired
    private PedidoJpaRepository repository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Debe guardar un pedido correctamente")
    void debeGuardarPedido() {
        // Given
        PedidoEntity entity = crearPedidoEntity("PED001");

        // When
        PedidoEntity saved = repository.save(entity);

        // Then
        assertNotNull(saved.getId());
        assertEquals("PED001", saved.getNumeroPedido());

        // Verificar que está en la BD
        assertTrue(repository.existsById(saved.getId()));
    }

    @Test
    @DisplayName("Debe guardar múltiples pedidos con saveAll")
    void debeGuardarMultiplesPedidos() {
        // Given
        PedidoEntity p1 = crearPedidoEntity("BATCH001");
        PedidoEntity p2 = crearPedidoEntity("BATCH002");
        PedidoEntity p3 = crearPedidoEntity("BATCH003");

        // When
        List<PedidoEntity> saved = repository.saveAll(List.of(p1, p2, p3));

        // Then
        assertEquals(3, saved.size());
        assertEquals(3, repository.count());
    }

    @Test
    @DisplayName("Debe fallar al guardar pedido con numero_pedido duplicado")
    void debeFallarConNumeroDuplicado() {
        // Given
        PedidoEntity p1 = crearPedidoEntity("DUPLICADO");
        repository.saveAndFlush(p1);

        PedidoEntity p2 = crearPedidoEntity("DUPLICADO");

        // When/Then
        assertThrows(DataIntegrityViolationException.class, () -> {
            repository.saveAndFlush(p2);
        });
    }

    @Test
    @DisplayName("existsByNumeroPedido debe retornar true si existe")
    void existsByNumeroPedidoTrue() {
        // Given
        PedidoEntity entity = crearPedidoEntity("EXISTE001");
        repository.saveAndFlush(entity);

        // When
        boolean exists = repository.existsByNumeroPedido("EXISTE001");

        // Then
        assertTrue(exists);
    }

    @Test
    @DisplayName("existsByNumeroPedido debe retornar false si no existe")
    void existsByNumeroPedidoFalse() {
        // When
        boolean exists = repository.existsByNumeroPedido("NOEXISTE");

        // Then
        assertFalse(exists);
    }

    @Test
    @DisplayName("findByNumeroPedidoInAndReturnNumeroPedido debe retornar solo los existentes")
    void findByNumeroPedidoInRetornaExistentes() {
        // Given
        repository.saveAndFlush(crearPedidoEntity("A1"));
        repository.saveAndFlush(crearPedidoEntity("B2"));
        repository.saveAndFlush(crearPedidoEntity("C3"));

        // When
        List<NumeroPedido> encontrados = repository.findByNumeroPedidoInAndReturnNumeroPedido(
                List.of("A1", "B2", "NOEXISTE", "C3"));

        // Then
        assertEquals(3, encontrados.size());
        assertTrue(encontrados.stream().anyMatch(n -> n.getValor().equals("A1")));
        assertTrue(encontrados.stream().anyMatch(n -> n.getValor().equals("B2")));
        assertTrue(encontrados.stream().anyMatch(n -> n.getValor().equals("C3")));
    }

    @Test
    @DisplayName("findByNumeroPedidoInAndReturnNumeroPedido con lista vacía retorna vacío")
    void findByNumeroPedidoInConListaVacia() {
        // When
        List<NumeroPedido> encontrados = repository.findByNumeroPedidoInAndReturnNumeroPedido(List.of());

        // Then
        assertTrue(encontrados.isEmpty());
    }

    // Helper para crear entidades de prueba
    private PedidoEntity crearPedidoEntity(String numeroPedido) {
        PedidoEntity entity = new PedidoEntity();
        entity.setId(UUID.randomUUID());
        entity.setNumeroPedido(numeroPedido);
        entity.setClienteId("CLI001");
        entity.setZonaId("ZONA1");
        entity.setFechaEntrega(LocalDate.now().plusDays(5));
        entity.setEstado(EstadoPedido.PENDIENTE);
        entity.setRefrigeracionRequerida(false);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return entity;
    }
}
