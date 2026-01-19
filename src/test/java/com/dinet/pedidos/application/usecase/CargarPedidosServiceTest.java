package com.dinet.pedidos.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.dinet.pedidos.application.dto.ResultadoCarga;
import com.dinet.pedidos.application.port.out.IdempotenciaPort;
import com.dinet.pedidos.domain.model.Cliente;
import com.dinet.pedidos.domain.model.ClienteId;
import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;
import com.dinet.pedidos.domain.port.ClienteRepository;
import com.dinet.pedidos.domain.port.PedidoRepository;
import com.dinet.pedidos.domain.port.ZonaRepository;
import com.dinet.pedidos.domain.service.ValidadorPedido;

@ExtendWith(MockitoExtension.class)
class CargarPedidosServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ZonaRepository zonaRepository;

    @Mock
    private IdempotenciaPort idempotenciaPort;

    @Spy
    private ValidadorPedido validadorPedido;

    @InjectMocks
    private CargarPedidosService service;

    private static final String CSV_VALIDO = """
            numero_pedido,cliente_id,fecha_entrega,estado,zona_id,refrigeracion_requerida
            PED001,CLI01,2026-12-31,PENDIENTE,Z1,false
            PED002,CLI01,2026-12-31,PENDIENTE,Z2,true
            """;

    @BeforeEach
    void setup() {
        // Inyectar batchSize manualmente ya que @Value no funciona en test unitario
        // puro
        ReflectionTestUtils.setField(service, "batchSize", 100);
    }

    @Test
    @DisplayName("Caso Éxito Completo: Procesa CSV válido y persiste pedidos")
    void procesarExitoso() {
        // Given
        InputStream is = new ByteArrayInputStream(CSV_VALIDO.getBytes());
        String key = "uuid-key";
        String hash = "hash123";

        // Mock Idempotencia
        when(idempotenciaPort.calcularHashSHA256(any())).thenReturn(hash);
        when(idempotenciaPort.verificarIdempotencia(key, hash)).thenReturn(false);

        // Mock Repositorios para referencias
        ClienteId cliId = new ClienteId("CLI01");
        ZonaId z1Id = new ZonaId("Z1");
        ZonaId z2Id = new ZonaId("Z2");

        // Mock Cliente/Zona encontrados
        Cliente cliente = new Cliente(cliId, true, LocalDateTime.now());
        Zona zona1 = new Zona(z1Id, true, LocalDateTime.now()); // Soporta frío
        Zona zona2 = new Zona(z2Id, true, LocalDateTime.now()); // Soporta frío

        when(clienteRepository.buscarPorIds(anySet())).thenReturn(Map.of(cliId, cliente));
        when(zonaRepository.buscarPorIds(anySet())).thenReturn(Map.of(z1Id, zona1, z2Id, zona2));

        // Mock Pedidos no existen
        when(pedidoRepository.existenPorNumerosPedidos(anyList())).thenReturn(Collections.emptyList());

        // When
        ResultadoCarga resultado = service.ejecutar(is, key);

        // Then
        assertTrue(resultado.isExitoso());
        assertEquals(2, resultado.getTotalProcesados());
        assertEquals(2, resultado.getExitosos());
        assertEquals(0, resultado.getFallidos());

        verify(pedidoRepository).guardarTodos(anyList()); // Se guardaron los pedidos
        verify(idempotenciaPort).registrarCarga(key, hash); // Se registró idempotencia
    }

    @Test
    @DisplayName("Caso Idempotencia: Retorna éxito inmediato si ya existe")
    void casoIdempotencia() {
        // Given
        InputStream is = new ByteArrayInputStream("dummy".getBytes());
        String key = "uuid- existente";
        String hash = "hash-existente";

        when(idempotenciaPort.calcularHashSHA256(any())).thenReturn(hash);
        when(idempotenciaPort.verificarIdempotencia(key, hash)).thenReturn(true);

        // When
        ResultadoCarga resultado = service.ejecutar(is, key);

        // Then
        assertTrue(resultado.isExitoso());
        assertEquals(0, resultado.getTotalProcesados());
        assertEquals("Carga ya procesada anteriormente (idempotencia)", resultado.getMensaje());

        verify(pedidoRepository, never()).guardarTodos(anyList()); // No debe procesar nada
    }

    @Test
    @DisplayName("Caso Validación: Falla si cliente no existe")
    void falloClienteNoEncontrado() {
        // Given
        String csv = """
                numero_pedido,cliente_id,fecha_entrega,estado,zona_id,refrigeracion_requerida
                PEDUnknown,CLI_UNKNOWN,2026-12-31,PENDIENTE,Z1,false
                """;
        InputStream is = new ByteArrayInputStream(csv.getBytes());
        String key = "uuid-error";
        String hash = "hash-error";

        when(idempotenciaPort.calcularHashSHA256(any())).thenReturn(hash);
        when(idempotenciaPort.verificarIdempotencia(key, hash)).thenReturn(false);

        // Mock Repositorios vacíos (no encuentran nada)
        when(clienteRepository.buscarPorIds(anySet())).thenReturn(Collections.emptyMap());
        when(zonaRepository.buscarPorIds(anySet())).thenReturn(Collections.emptyMap());

        // When
        ResultadoCarga resultado = service.ejecutar(is, key);

        // Then
        assertFalse(resultado.isExitoso());
        assertEquals(1, resultado.getTotalProcesados());
        assertEquals(0, resultado.getExitosos());
        assertEquals(1, resultado.getFallidos());

        // Verificar mensaje de error
        assertNotNull(resultado.getErrores());
        assertTrue(resultado.getErrores().get(0).getMensaje().contains("no encontrado"));

        verify(pedidoRepository, never()).guardarTodos(anyList());
    }

    @Test
    @DisplayName("Caso Validación: Falla si hay duplicados en DB")
    void falloDuplicadoDb() {
        // Given
        String csv = """
                numero_pedido,cliente_id,fecha_entrega,estado,zona_id,refrigeracion_requerida
                PEDEXISTE,CLI01,2026-12-31,PENDIENTE,Z1,false
                """;
        InputStream is = new ByteArrayInputStream(csv.getBytes());

        // Mocks básicos
        when(idempotenciaPort.calcularHashSHA256(any())).thenReturn("hash");
        when(idempotenciaPort.verificarIdempotencia(any(), any())).thenReturn(false);

        when(clienteRepository.buscarPorIds(anySet())).thenReturn(
                Map.of(new ClienteId("CLI01"), new Cliente(new ClienteId("CLI01"), true, LocalDateTime.now())));
        when(zonaRepository.buscarPorIds(anySet()))
                .thenReturn(Map.of(new ZonaId("Z1"), new Zona(new ZonaId("Z1"), true, LocalDateTime.now())));

        // Mock Duplicado encontrado
        when(pedidoRepository.existenPorNumerosPedidos(anyList()))
                .thenReturn(List.of(new NumeroPedido("PEDEXISTE")));

        // When
        ResultadoCarga resultado = service.ejecutar(is, "key");

        // Then
        assertFalse(resultado.isExitoso());
        assertTrue(resultado.getErrores().get(0).getMensaje().contains("ya existe en el sistema"));
    }
}
