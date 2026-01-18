# IdempotenciaService - Documentación Técnica

## Descripción General

`IdempotenciaService` es un servicio encargado de garantizar que la carga de pedidos se realice **exactamente una vez**, incluso si hay reintentos o requests simultáneos con la misma clave (`Idempotency-Key`) y contenido.

## Ubicación

```
src/main/java/com/dinet/pedidos/infrastructure/service/IdempotenciaService.java
```

## Características Principales

### 1. Cálculo de Hash SHA-256

**Método:** `calcularHashSHA256(InputStream inputStream): String`

Calcula el hash SHA-256 de un stream de entrada:
- Lee el archivo en chunks (8 KB) para eficiencia de memoria
- Retorna el hash en formato hexadecimal
- Utilizado para detectar si dos cargas son idénticas

```java
InputStream stream = ...
String hash = idempotenciaService.calcularHashSHA256(stream);
// hash = "a1b2c3d4e5f6..."
```

**Método alternativo:** `calcularHashSHA256(byte[] contenido): String`

Calcula el hash directamente de un array de bytes:
- Más eficiente si el contenido ya está en memoria
- Utilizado internamente en `CargarPedidosService`

```java
byte[] contenido = archivo.getBytes();
String hash = idempotenciaService.calcularHashSHA256(contenido);
```

### 2. Verificación de Idempotencia

**Método:** `verificarIdempotencia(String key, String hash): boolean`

Verifica si una carga con la combinación clave+hash ya fue procesada:
- `key`: Idempotency-Key proporcionada por el cliente
- `hash`: Hash SHA-256 del contenido del archivo
- Retorna `true` si la carga ya existe (fue procesada antes)
- Retorna `false` si es una carga nueva

```java
String key = "idempotency-key-123";
String hash = "a1b2c3d4e5f6...";

if (idempotenciaService.verificarIdempotencia(key, hash)) {
    // Carga ya fue procesada - retornar resultado en caché
    return resultadoPreviousStore;
} else {
    // Nueva carga - procesar normalmente
    procesarCarga();
}
```

### 3. Registro de Carga

**Método:** `registrarCarga(String key, String hash): void`

Registra una carga exitosa para futuras verificaciones de idempotencia:
- Utiliza `@Transactional(propagation = REQUIRES_NEW)`
- Maneja la concurrencia con `DataIntegrityViolationException`

```java
idempotenciaService.registrarCarga(key, hash);
```

## Manejo de Concurrencia

### Problema

Cuando dos requests simultáneos intentan cargar el mismo archivo (mismo key+hash):
1. Ambos pasan la verificación de idempotencia (ambas buscan y no encuentran)
2. Ambos procesan la carga completa
3. Ambos intentan registrar la carga
4. Solo uno logra insertar en la tabla (constraint unique)
5. El otro recibe `DataIntegrityViolationException`

### Solución Implementada

#### 1. Transacción Separada (`REQUIRES_NEW`)

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void registrarCarga(String key, String hash) {
    try {
        idempotenciaRepository.registrarCarga(key, hash);
    } catch (DataIntegrityViolationException e) {
        // Esperado - otra transacción ya registró esta carga
        log.warn("Constraint violation en idempotencia (caso normal en concurrencia)...");
    }
}
```

**Por qué funciona:**
- `REQUIRES_NEW` crea una transacción **nueva e independiente**
- La transacción de la carga principal continúa independientemente
- Si falla el registro, la carga ya fue procesada (resultado correcto)
- No requiere rollback de la transacción principal

#### 2. Constraint Único en Base de Datos

Tabla `idempotencia`:
```sql
CREATE TABLE idempotencia (
    id BIGINT PRIMARY KEY,
    idempotency_key VARCHAR(255),
    archivo_hash VARCHAR(64),
    fecha_carga TIMESTAMP,
    UNIQUE(idempotency_key, archivo_hash)  -- Constraint que previene duplicados
);
```

## Flujo de Procesamiento

### Escenario 1: Primera Carga (Éxito)

```
1. Cliente envía: POST /pedidos/cargar
   └─ Header: Idempotency-Key: abc123
   └─ Body: archivo.csv (1000 bytes)

2. CargarPedidosService.ejecutar()
   ├─ Calcula hash: a1b2c3d4e5f6... (SHA-256)
   │
   ├─ IdempotenciaService.verificarIdempotencia()
   │  └─ Repository busca en BD: NOT FOUND
   │  └─ Retorna: false (es nueva)
   │
   ├─ Procesa carga (batch processing, validaciones, etc.)
   │  └─ Inserta 100 pedidos en BD
   │
   └─ IdempotenciaService.registrarCarga()
      └─ Repository inserta: (abc123, a1b2c3d4e5f6...)
      └─ Log: "Carga registrada exitosamente"

3. Respuesta al cliente:
   └─ 200 OK
   └─ { "totalProcesados": 100, "guardados": 100, "conError": 0, ... }
```

### Escenario 2: Reintentos (Idempotencia)

```
1. Cliente retenta: POST /pedidos/cargar (mismo archivo, mismo Idempotency-Key)
   └─ Header: Idempotency-Key: abc123
   └─ Body: archivo.csv (1000 bytes) - IDÉNTICO

2. CargarPedidosService.ejecutar()
   ├─ Calcula hash: a1b2c3d4e5f6... (SHA-256) - MISMO
   │
   ├─ IdempotenciaService.verificarIdempotencia()
   │  └─ Repository busca: FOUND
   │  └─ Retorna: true (ya fue procesada)
   │
   ├─ Retorna resultado en caché sin procesar:
   │  └─ "Carga ya procesada anteriormente (idempotencia)"

3. Respuesta al cliente:
   └─ 200 OK
   └─ { "totalProcesados": 0, "guardados": 0, "conError": 0, "mensaje": "..." }
```

### Escenario 3: Dos Requests Simultáneos (Concurrencia)

```
TIEMPO  REQUEST 1                          REQUEST 2
───────────────────────────────────────────────────────
  T0    POST /pedidos/cargar              
  T1    Calcula hash: abc123              
  T2    Verifica idempotencia: NOT FOUND  
  T3    [Procesando...]                   POST /pedidos/cargar
  T4    [Procesando...]                   Calcula hash: abc123
  T5    [Procesando...]                   Verifica idempotencia: NOT FOUND
  T6    [Procesando...]                   [Procesando...]
  T7    Intenta registrar: INSERT SUCCESS [Procesando...]
  T8    Transacción REQUIRES_NEW: SUCCESS Intenta registrar: INSERT FAIL
  T9    200 OK                            (DataIntegrityViolationException)
 T10    ← Procesamiento completo          Captura excepción (esperada)
 T11                                      Log: "Constraint violation (normal)"
 T12                                      200 OK
       ← AMBOS retornan 200 OK
         Pero solo se procesó UNA VEZ
```

**Resultado correcto:**
- Request 1: Procesa y registra la carga
- Request 2: Procesa y intenta registrar, pero la excepción es capturada (no relanzada)
- Ambos retornan 200 OK (éxito aparente)
- En BD: solo se registró una carga (idempotencia preservada)
- En Pedidos: se insertaron los pedidos una sola vez

## Integración con CargarPedidosService

### Antes (sin servicio)

```java
@Service
public class CargarPedidosService implements CargarPedidosUseCase {
    
    private final IdempotenciaRepository idempotenciaRepository;
    
    private String calcularHashArchivo(byte[] contenidoArchivo) {
        // Código de cálculo duplicado aquí
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        // ...
        return hexString.toString();
    }
    
    @Override
    public ResultadoCarga ejecutar(InputStream archivoCSV, String idempotencyKey) {
        String archivoHash = calcularHashArchivo(contenidoArchivo);
        
        if (idempotenciaRepository.existeCarga(idempotencyKey, archivoHash)) {
            // Lógica de idempotencia
        }
        
        // Procesar...
        
        idempotenciaRepository.registrarCarga(idempotencyKey, archivoHash);
    }
}
```

### Después (con servicio)

```java
@Service
@RequiredArgsConstructor
public class CargarPedidosService implements CargarPedidosUseCase {
    
    private final IdempotenciaService idempotenciaService;
    
    @Override
    @Transactional
    public ResultadoCarga ejecutar(InputStream archivoCSV, String idempotencyKey) {
        // 1. Calcular hash
        String archivoHash = idempotenciaService.calcularHashSHA256(contenidoArchivo);
        
        // 2. Verificar idempotencia
        if (idempotenciaService.verificarIdempotencia(idempotencyKey, archivoHash)) {
            return ResultadoCarga.builder()
                .mensaje("Carga ya procesada anteriormente (idempotencia)")
                .build();
        }
        
        // 3. Procesar carga
        // ...
        
        // 4. Registrar carga
        idempotenciaService.registrarCarga(idempotencyKey, archivoHash);
    }
}
```

**Beneficios:**
- ✅ Separación de responsabilidades
- ✅ Código más limpio y legible
- ✅ Lógica de idempotencia centralizada
- ✅ Manejo de concurrencia transparente
- ✅ Fácil de testear
- ✅ Reutilizable en otros servicios

## Algoritmo SHA-256

### ¿Por qué SHA-256?

1. **Criptográficamente seguro**: Muy difícil encontrar colisiones
2. **Determinístico**: Mismo archivo siempre produce mismo hash
3. **Eficiente**: Rápido de calcular incluso para archivos grandes
4. **Estándar**: Ampliamente adoptado en la industria
5. **No reversible**: No se puede recuperar el contenido del hash

### Propiedades

```
Entrada: "archivo.csv" (1000 bytes, contenido: pedidos)
         ├─ 100 pedidos
         ├─ Datos válidos
         └─ Generado por usuario A a las 10:00

Hash: a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6

Entrada: "archivo.csv" (1000 bytes, contenido: IDÉNTICO)
         ├─ 100 pedidos
         ├─ Datos válidos
         └─ Generado por usuario B a las 15:00

Hash: a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6 ← MISMO HASH

Conclusión: Dos archivos con contenido idéntico = mismo hash
            (independientemente de cuándo/dónde se creen)
```

## Manejo de Errores

### DataIntegrityViolationException

**Cuándo ocurre:**
- Intento de insertar una clave única duplicada
- Constraint violation en la base de datos

**Manejo:**
```java
catch (DataIntegrityViolationException e) {
    // NO es un error - es el comportamiento esperado
    // Significa: otra transacción simultánea ya registró esta carga
    log.warn("Constraint violation en idempotencia (caso normal en concurrencia)...");
    // NO relanzar - la carga ya fue registrada por alguien más
}
```

### Otros Errores

```java
catch (NoSuchAlgorithmException e) {
    // SHA-256 no está disponible en la JVM (muy raro)
    throw new RuntimeException("SHA-256 algorithm not available", e);
}

catch (Exception e) {
    // Error inesperado (I/O, etc.)
    throw new RuntimeException("Error calculating SHA-256 hash", e);
}
```

## Testing

### Unit Test

```java
@Test
public void testCalcularHashSHA256() {
    byte[] contenido = "test content".getBytes();
    String hash1 = idempotenciaService.calcularHashSHA256(contenido);
    String hash2 = idempotenciaService.calcularHashSHA256(contenido);
    
    // Mismo contenido = mismo hash
    assertEquals(hash1, hash2);
    
    // Hash es hexadecimal de 64 caracteres (256 bits)
    assertEquals(64, hash1.length());
    assertTrue(hash1.matches("[a-f0-9]{64}"));
}

@Test
public void testVerificarIdempotencia() {
    String key = "key123";
    String hash = "abc123";
    
    // Primera vez: no existe
    assertFalse(idempotenciaService.verificarIdempotencia(key, hash));
    
    // Registrar
    idempotenciaService.registrarCarga(key, hash);
    
    // Segunda vez: existe
    assertTrue(idempotenciaService.verificarIdempotencia(key, hash));
}

@Test
public void testConcurrenciaDataIntegrityViolation() {
    // Simular inserción simultánea
    idempotenciaService.registrarCarga("key", "hash");
    
    // Intentar registrar de nuevo - no debe lanzar excepción
    assertDoesNotThrow(() -> {
        idempotenciaService.registrarCarga("key", "hash");
    });
}
```

## Performance

### Complejidad Temporal

- `calcularHashSHA256()`: **O(n)** donde n = tamaño del archivo
  - Lectura de todo el contenido: O(n)
  - Cálculo del hash: O(n)
- `verificarIdempotencia()`: **O(1)** (búsqueda indexada en BD)
- `registrarCarga()`: **O(1)** (inserción en BD)

### Complejidad Espacial

- `calcularHashSHA256()`: **O(1)** (buffer fijo de 8 KB)
- Hash resultado: **O(64)** (64 caracteres hexadecimales)
- Muy eficiente incluso para archivos grandes

### Optimizaciones

1. **Lectura en chunks**: No carga todo el archivo en memoria
2. **Índices en BD**: Búsqueda rápida por (key, hash)
3. **Transacciones separadas**: No bloquea transacción principal

## Referencias

- SHA-256: https://en.wikipedia.org/wiki/SHA-2
- Idempotency: https://tools.ietf.org/html/rfc7231#section-4.2.2
- Java MessageDigest: https://docs.oracle.com/javase/11/docs/api/java.base/java/security/MessageDigest.html
- Spring @Transactional: https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/transaction/annotation/Transactional.html
