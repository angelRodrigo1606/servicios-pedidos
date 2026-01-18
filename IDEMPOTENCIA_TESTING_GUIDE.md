# IdempotenciaService Testing Guide

## Overview

Esta guía proporciona ejemplos de pruebas para validar el comportamiento del `IdempotenciaService`, incluyendo pruebas unitarias, de integración y de concurrencia.

## 1. Unit Tests - Cálculo de Hash

### Test: Mismo contenido produce mismo hash

```java
@SpringBootTest
@AutoConfigureMockMvc
class IdempotenciaServiceHashTest {
    
    @Autowired
    private IdempotenciaService idempotenciaService;
    
    @Test
    public void testCalcularHashSHA256_SameContentSameHash() {
        // Arrange
        byte[] contenido = "test content".getBytes(StandardCharsets.UTF_8);
        
        // Act
        String hash1 = idempotenciaService.calcularHashSHA256(contenido);
        String hash2 = idempotenciaService.calcularHashSHA256(contenido);
        
        // Assert
        assertEquals(hash1, hash2, "Mismo contenido debe producir mismo hash");
    }
    
    @Test
    public void testCalcularHashSHA256_DifferentContentDifferentHash() {
        // Arrange
        byte[] contenido1 = "contenido 1".getBytes(StandardCharsets.UTF_8);
        byte[] contenido2 = "contenido 2".getBytes(StandardCharsets.UTF_8);
        
        // Act
        String hash1 = idempotenciaService.calcularHashSHA256(contenido1);
        String hash2 = idempotenciaService.calcularHashSHA256(contenido2);
        
        // Assert
        assertNotEquals(hash1, hash2, "Diferente contenido debe producir diferente hash");
    }
    
    @Test
    public void testCalcularHashSHA256_FormatIsHexadecimal() {
        // Arrange
        byte[] contenido = "test".getBytes(StandardCharsets.UTF_8);
        
        // Act
        String hash = idempotenciaService.calcularHashSHA256(contenido);
        
        // Assert
        assertEquals(64, hash.length(), "Hash SHA-256 debe tener 64 caracteres hexadecimales");
        assertTrue(hash.matches("[a-f0-9]{64}"), "Hash debe ser hexadecimal (a-f, 0-9)");
    }
}
```

### Test: Lectura desde InputStream

```java
@Test
public void testCalcularHashSHA256_FromInputStream() throws IOException {
    // Arrange
    String contenido = "test content from stream";
    InputStream inputStream = new ByteArrayInputStream(
        contenido.getBytes(StandardCharsets.UTF_8)
    );
    byte[] bytes = contenido.getBytes(StandardCharsets.UTF_8);
    
    // Act
    String hashFromStream = idempotenciaService.calcularHashSHA256(inputStream);
    String hashFromBytes = idempotenciaService.calcularHashSHA256(bytes);
    
    // Assert
    assertEquals(hashFromStream, hashFromBytes, 
        "Hash desde InputStream debe coincidir con hash desde bytes");
}

@Test
public void testCalcularHashSHA256_LargeFile() throws IOException {
    // Arrange: Crear archivo de 10 MB
    byte[] contenido = new byte[10 * 1024 * 1024];
    Random random = new Random(12345);
    random.nextBytes(contenido);
    
    // Act
    String hash = idempotenciaService.calcularHashSHA256(contenido);
    
    // Assert
    assertNotNull(hash);
    assertEquals(64, hash.length());
}
```

## 2. Integration Tests - Idempotencia

### Test: Verificación de idempotencia

```java
@SpringBootTest
@Transactional
class IdempotenciaServiceIntegrationTest {
    
    @Autowired
    private IdempotenciaService idempotenciaService;
    
    @Autowired
    private IdempotenciaRepository idempotenciaRepository;
    
    @Test
    public void testVerificarIdempotencia_FirstLoad() {
        // Arrange
        String key = "test-key-" + UUID.randomUUID();
        String hash = "test-hash-" + UUID.randomUUID();
        
        // Act
        boolean existe = idempotenciaService.verificarIdempotencia(key, hash);
        
        // Assert
        assertFalse(existe, "Primera carga no debe existir en base de datos");
    }
    
    @Test
    public void testVerificarIdempotencia_AfterRegister() {
        // Arrange
        String key = "test-key-" + UUID.randomUUID();
        String hash = "test-hash-" + UUID.randomUUID();
        
        // Act - Primera verificación
        boolean existe1 = idempotenciaService.verificarIdempotencia(key, hash);
        
        // Act - Registrar carga
        idempotenciaService.registrarCarga(key, hash);
        
        // Act - Segunda verificación
        boolean existe2 = idempotenciaService.verificarIdempotencia(key, hash);
        
        // Assert
        assertFalse(existe1, "Primera verificación debe retornar false");
        assertTrue(existe2, "Segunda verificación debe retornar true");
    }
    
    @Test
    public void testVerificarIdempotencia_DifferentKeyDifferentHash() {
        // Arrange
        String key1 = "key-1";
        String hash1 = "hash-1";
        String key2 = "key-2";
        String hash2 = "hash-2";
        
        // Act
        idempotenciaService.registrarCarga(key1, hash1);
        boolean existe = idempotenciaService.verificarIdempotencia(key2, hash2);
        
        // Assert
        assertFalse(existe, "Key/hash diferente no debe coincidir");
    }
    
    @Test
    public void testVerificarIdempotencia_SameKeySameContent() {
        // Arrange: Archivo cargado dos veces con mismo key y contenido
        String key = "test-key";
        byte[] contenido = "contenido1".getBytes();
        String hash = idempotenciaService.calcularHashSHA256(contenido);
        
        // Act - Primera carga
        idempotenciaService.registrarCarga(key, hash);
        boolean existe1 = idempotenciaService.verificarIdempotencia(key, hash);
        
        // Act - Segunda carga idéntica
        boolean existe2 = idempotenciaService.verificarIdempotencia(key, hash);
        
        // Assert
        assertTrue(existe1, "Primera verificación después de registrar");
        assertTrue(existe2, "Segunda verificación debe encontrar la carga");
    }
}
```

## 3. Concurrency Tests - Manejo de Concurrencia

### Test: Dos threads simultáneos

```java
@SpringBootTest
@Transactional
class IdempotenciaServiceConcurrencyTest {
    
    @Autowired
    private IdempotenciaService idempotenciaService;
    
    @Autowired
    private IdempotenciaRepository idempotenciaRepository;
    
    @Test
    public void testConcurrentRegistration_BothThreadsSameKeyHash() throws InterruptedException {
        // Arrange
        String key = "concurrent-key-" + UUID.randomUUID();
        String hash = "concurrent-hash-" + UUID.randomUUID();
        
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(2);
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());
        
        // Act - Thread 1
        Thread thread1 = new Thread(() -> {
            try {
                startLatch.await(); // Esperar a que ambos threads estén listos
                idempotenciaService.registrarCarga(key, hash);
            } catch (Exception e) {
                exceptions.add(e);
            } finally {
                endLatch.countDown();
            }
        });
        
        // Act - Thread 2
        Thread thread2 = new Thread(() -> {
            try {
                startLatch.await(); // Esperar a que ambos threads estén listos
                idempotenciaService.registrarCarga(key, hash);
            } catch (Exception e) {
                exceptions.add(e);
            } finally {
                endLatch.countDown();
            }
        });
        
        // Act - Iniciar threads simultáneamente
        thread1.start();
        thread2.start();
        startLatch.countDown();
        endLatch.await();
        
        // Assert
        assertTrue(exceptions.isEmpty(), 
            "No debe haber excepciones lanzadas: " + exceptions);
        
        // Verificar que solo se registró una carga
        long count = idempotenciaRepository.countByIdempotencyKeyAndArchivoHash(key, hash);
        assertEquals(1, count, "Solo debe haber una carga registrada");
    }
    
    @Test
    public void testConcurrentRegistration_MultipleThreadsSameData() throws InterruptedException {
        // Arrange
        String key = "multi-thread-key-" + UUID.randomUUID();
        String hash = "multi-thread-hash-" + UUID.randomUUID();
        int threadCount = 5;
        
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());
        
        // Act - Crear múltiples threads
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    idempotenciaService.registrarCarga(key, hash);
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }
        
        startLatch.countDown();
        endLatch.await();
        
        // Assert
        assertTrue(exceptions.isEmpty(), 
            "No debe haber excepciones: " + exceptions);
        
        long count = idempotenciaRepository.countByIdempotencyKeyAndArchivoHash(key, hash);
        assertEquals(1, count, "Solo debe haber una carga después de 5 threads simultáneos");
    }
    
    @Test
    public void testIdempotenciaWithDifferentContent_ConcurrentLoad() throws InterruptedException {
        // Arrange
        String key = "different-content-key";
        byte[] contenido1 = "contenido-1".getBytes();
        byte[] contenido2 = "contenido-2".getBytes();
        String hash1 = idempotenciaService.calcularHashSHA256(contenido1);
        String hash2 = idempotenciaService.calcularHashSHA256(contenido2);
        
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(2);
        
        // Act - Thread 1: registra con hash1
        new Thread(() -> {
            try {
                startLatch.await();
                idempotenciaService.registrarCarga(key, hash1);
            } finally {
                endLatch.countDown();
            }
        }).start();
        
        // Act - Thread 2: registra con hash2
        new Thread(() -> {
            try {
                startLatch.await();
                idempotenciaService.registrarCarga(key, hash2);
            } finally {
                endLatch.countDown();
            }
        }).start();
        
        startLatch.countDown();
        endLatch.await();
        
        // Assert - Ambas cargas deben existir (son diferentes)
        assertTrue(idempotenciaService.verificarIdempotencia(key, hash1));
        assertTrue(idempotenciaService.verificarIdempotencia(key, hash2));
    }
}
```

### Test: Simulación de CargarPedidosService

```java
@SpringBootTest
@Transactional
class IdempotenciaServiceWithCargarPedidosTest {
    
    @Autowired
    private CargarPedidosService cargarPedidosService;
    
    @Autowired
    private IdempotenciaService idempotenciaService;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Test
    public void testCargarPedidos_FirstLoad() throws IOException {
        // Arrange
        String csv = "numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id\n" +
                     "PED001,1,2024-12-31,CONGELADO,Z1";
        String idempotencyKey = "cargar-" + UUID.randomUUID();
        InputStream inputStream = new ByteArrayInputStream(csv.getBytes());
        
        // Act
        ResultadoCarga resultado = cargarPedidosService.ejecutar(inputStream, idempotencyKey);
        
        // Assert
        assertTrue(resultado.isExitosa(), "Primera carga debe ser exitosa");
        assertEquals(1, resultado.getTotalGuardados());
    }
    
    @Test
    public void testCargarPedidos_DuplicateLoadRetry() throws IOException {
        // Arrange
        String csv = "numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id\n" +
                     "PED001,1,2024-12-31,CONGELADO,Z1";
        String idempotencyKey = "cargar-" + UUID.randomUUID();
        
        // Act - Primera carga
        ResultadoCarga resultado1 = cargarPedidosService.ejecutar(
            new ByteArrayInputStream(csv.getBytes()), 
            idempotencyKey
        );
        
        long countAfterFirst = pedidoRepository.count();
        
        // Act - Segunda carga idéntica (reintentos)
        ResultadoCarga resultado2 = cargarPedidosService.ejecutar(
            new ByteArrayInputStream(csv.getBytes()), 
            idempotencyKey
        );
        
        long countAfterSecond = pedidoRepository.count();
        
        // Assert
        assertTrue(resultado1.isExitosa());
        assertEquals(1, resultado1.getTotalGuardados());
        
        // Segunda carga no debe procesar de nuevo
        assertEquals(0, resultado2.getTotalGuardados(), "No debe guardar duplicados");
        assertEquals(countAfterFirst, countAfterSecond, "Count no debe cambiar");
    }
    
    @Test
    public void testCargarPedidos_ConcurrentLoadsSameFile() throws InterruptedException, IOException {
        // Arrange
        String csv = "numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id\n" +
                     "PED001,1,2024-12-31,CONGELADO,Z1\n" +
                     "PED002,1,2024-12-31,CONGELADO,Z1";
        String idempotencyKey = "concurrent-load-" + UUID.randomUUID();
        
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(2);
        List<ResultadoCarga> resultados = Collections.synchronizedList(new ArrayList<>());
        
        // Act - Thread 1
        new Thread(() -> {
            try {
                startLatch.await();
                ResultadoCarga r = cargarPedidosService.ejecutar(
                    new ByteArrayInputStream(csv.getBytes()), 
                    idempotencyKey
                );
                resultados.add(r);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                endLatch.countDown();
            }
        }).start();
        
        // Act - Thread 2
        new Thread(() -> {
            try {
                startLatch.await();
                ResultadoCarga r = cargarPedidosService.ejecutar(
                    new ByteArrayInputStream(csv.getBytes()), 
                    idempotencyKey
                );
                resultados.add(r);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                endLatch.countDown();
            }
        }).start();
        
        startLatch.countDown();
        endLatch.await();
        
        // Assert
        assertEquals(2, resultados.size());
        
        // Ambos deben ser exitosos
        assertTrue(resultados.stream().allMatch(ResultadoCarga::isExitosa));
        
        // Pero solo uno debe haber procesado (el otro retorna 0 guardados)
        long totalGuardados = resultados.stream()
            .mapToLong(ResultadoCarga::getTotalGuardados)
            .sum();
        
        assertEquals(2, totalGuardados, 
            "Total guardados en ambos requests debe ser 2 (solo una vez)");
    }
}
```

## 4. Pruebas Manuales con cURL

### Test 1: Primera carga

```bash
# Crear archivo de prueba
cat > pedidos.csv << 'EOF'
numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id
PED001,1,2024-12-31,CONGELADO,Z1
PED002,1,2024-12-31,FRESCO,Z2
EOF

# Obtener token de test
TOKEN=$(curl -s http://localhost:8080/api/test/quick-token | jq -r '.access_token')

# Primera carga
curl -X POST http://localhost:8080/api/pedidos/cargar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: load-001" \
  -F "archivo=@pedidos.csv" | jq .

# Respuesta esperada:
# {
#   "exitosa": true,
#   "totalGuardados": 2,
#   "conError": 0,
#   "detalleErrores": [],
#   "mensaje": "Carga completada exitosamente"
# }
```

### Test 2: Reintentos (idempotencia)

```bash
# Mismo archivo, mismo Idempotency-Key
curl -X POST http://localhost:8080/api/pedidos/cargar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: load-001" \
  -F "archivo=@pedidos.csv" | jq .

# Respuesta esperada:
# {
#   "exitosa": true,
#   "totalGuardados": 0,
#   "conError": 0,
#   "detalleErrores": [],
#   "mensaje": "Carga ya procesada anteriormente (idempotencia)"
# }
```

### Test 3: Concurrencia (requests simultáneos)

```bash
#!/bin/bash

# Obtener token
TOKEN=$(curl -s http://localhost:8080/api/test/quick-token | jq -r '.access_token')

# Ejecutar 5 requests simultáneamente
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/pedidos/cargar \
    -H "Authorization: Bearer $TOKEN" \
    -H "Idempotency-Key: concurrent-load-001" \
    -F "archivo=@pedidos.csv" &
done

wait

# Verificar en BD:
# SELECT * FROM idempotencia WHERE idempotency_key = 'concurrent-load-001';
# → Solo debe haber UN registro

# Verificar pedidos:
# SELECT COUNT(*) FROM pedidos WHERE numero_pedido IN ('PED001', 'PED002');
# → Debe haber SOLO 2 registros (no 10, ni 5)
```

### Test 4: Mismo Idempotency-Key, diferente contenido

```bash
# Crear segundo archivo
cat > pedidos2.csv << 'EOF'
numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id
PED003,2,2024-12-31,CONGELADO,Z3
EOF

# Cargar con primer archivo
curl -X POST http://localhost:8080/api/pedidos/cargar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: load-002" \
  -F "archivo=@pedidos.csv" | jq .

# Cargar con segundo archivo pero MISMO Idempotency-Key
curl -X POST http://localhost:8080/api/pedidos/cargar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: load-002" \
  -F "archivo=@pedidos2.csv" | jq .

# Respuesta esperada: ambas cargas se procesan
# (porque el contenido es diferente → hash diferente)
```

## 5. Verificación en Base de Datos

### Consultas SQL

```sql
-- Ver todas las cargas registradas
SELECT * FROM idempotencia;

-- Buscar cargas con cierta clave
SELECT * FROM idempotencia 
WHERE idempotency_key = 'load-001';

-- Contar cargas por clave
SELECT idempotency_key, COUNT(*) as count 
FROM idempotencia 
GROUP BY idempotency_key;

-- Verificar integridad: no debe haber duplicados (key, hash)
SELECT idempotency_key, archivo_hash, COUNT(*) as count 
FROM idempotencia 
GROUP BY idempotency_key, archivo_hash 
HAVING COUNT(*) > 1;

-- Resultado esperado: ningún registro (constraint unique en efecto)

-- Ver pedidos cargados
SELECT COUNT(*) FROM pedidos;

-- Ver pedidos con numero específico
SELECT * FROM pedidos WHERE numero_pedido IN ('PED001', 'PED002');
```

## 6. Métricas y Monitoreo

### Endpoints de métricas

```bash
# Métricas de Actuator
curl http://localhost:8080/actuator/metrics | jq .

# Métricas específicas de transacciones
curl http://localhost:8080/actuator/metrics/jpa.transactions | jq .

# Métricas de la aplicación
curl http://localhost:8080/actuator/metrics/app.idempotencia | jq .
```

### Logs esperados

```
[INFO] Iniciando cálculo de hash SHA-256 para carga...
[INFO] Hash calculado exitosamente: a1b2c3d4e5f6...
[INFO] Verificando idempotencia con key='load-001', hash='a1b2c3d4e5f6...'
[INFO] Carga no existe - procesando nueva carga
[INFO] Registrando carga en BD con @Transactional(REQUIRES_NEW)
[INFO] Carga registrada exitosamente en tabla idempotencia
[INFO] Procesamiento completado exitosamente

# Segundo intento (idempotencia)
[INFO] Verificando idempotencia con key='load-001', hash='a1b2c3d4e5f6...'
[INFO] Carga ya existe - retornando resultado en caché

# Concurrencia
[WARN] Constraint violation en idempotencia (caso normal en concurrencia)
[WARN] Carga ya fue registrada por otra transacción simultánea
```

## Checklist de Validación

- [ ] Hash SHA-256 es determinístico (mismo contenido = mismo hash)
- [ ] Hash es hexadecimal de 64 caracteres
- [ ] Primera carga se registra correctamente
- [ ] Reintentos retornan resultado sin procesar de nuevo
- [ ] Diferentes contenidos (diferentes hashes) se procesan por separado
- [ ] Requests simultáneos con mismo key+hash solo procesan UNA VEZ
- [ ] No hay excepciones lanzadas en casos de concurrencia
- [ ] DataIntegrityViolationException es capturada internamente
- [ ] Base de datos mantiene constraint unique en (idempotency_key, archivo_hash)
- [ ] Logs indican correctamente cada paso del proceso
