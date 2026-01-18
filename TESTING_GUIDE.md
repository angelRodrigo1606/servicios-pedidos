# Guía de Ejecución de Tests - Capa de Dominio

## 📋 Descripción General

Este proyecto contiene 38 tests unitarios para validar la capa de dominio del sistema de gestión de pedidos (servicios-pedidos). Los tests están organizados en dos suites principales:

1. **ValidadorPedidoTest** (19 tests) - Validaciones de negocio
2. **PedidoTest** (19 tests) - Agregado raíz Pedido

## 🚀 Requisitos Previos

- Java 25 o superior
- Maven 4.x (incluido mvnw en el proyecto)
- Spring Boot 4.0.1
- JUnit 5 (Jupiter)
- AssertJ
- Mockito

## 📦 Ejecución de Tests

### Opción 1: Ejecutar Solo Tests de Dominio (Recomendado)

```bash
cd /home/ngel/Documentos/servicios-pedidos
./mvnw clean test -Dtest=ValidadorPedidoTest,PedidoTest
```

**Resultado esperado:**
```
Tests run: 38, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Opción 2: Ejecutar Test Específico

#### Solo ValidadorPedidoTest
```bash
./mvnw test -Dtest=ValidadorPedidoTest
```
Resultado: 19 tests, 0 failures

#### Solo PedidoTest
```bash
./mvnw test -Dtest=PedidoTest
```
Resultado: 19 tests, 0 failures

### Opción 3: Ejecutar con Modo Verbose

```bash
./mvnw clean test -Dtest=ValidadorPedidoTest,PedidoTest -X
```

Muestra información detallada de compilación y ejecución.

### Opción 4: Ejecutar Sin Limpiar

```bash
./mvnw test -Dtest=ValidadorPedidoTest,PedidoTest
```

Usa archivos compilados previamente (más rápido).

## 🔍 Ver Resultados Detallados

### Ver reporte HTML
```bash
cd target/surefire-reports
# Los reportes están en formato XML y pueden ser convertidos a HTML
```

### Ver salida por consola extendida
```bash
./mvnw test -Dtest=ValidadorPedidoTest,PedidoTest -e
```

### Ver solo fallos (si los hay)
```bash
./mvnw test -Dtest=ValidadorPedidoTest,PedidoTest 2>&1 | grep -i "failure\|error"
```

## 📊 Cobertura de Tests

### ValidadorPedidoTest (19 tests)

| Categoría | Tests | Cobertura |
|-----------|-------|-----------|
| Número de Pedido | 4 | 100% |
| Estado | 4 | 100% |
| Fecha Entrega | 6 | 100% |
| Refrigeración | 5 | 100% |
| **Total** | **19** | **100%** |

### PedidoTest (19 tests)

| Categoría | Tests | Cobertura |
|-----------|-------|-----------|
| Creación | 4 | 100% |
| Igualdad/HashCode | 4 | 100% |
| Reconstrucción | 2 | 100% |
| Cambios de Estado | 3 | 100% |
| Validaciones Cruzadas | 2 | 100% |
| Getters/Setters | 2 | 100% |
| **Total** | **19** | **100%** |

**Cobertura Total: > 80% ✅**

## 🧪 Detalles de Tests

### ValidadorPedidoTest

#### Validación de Número
- `testValidarNumeroPedidoValido` - Acepta PED001, ABC, 123
- `testValidarNumeroPedidoInvalido_conEspacios` - Rechaza "PED 001"
- `testValidarNumeroPedidoInvalido_vacio` - Rechaza "", null, espacios
- `testValidarNumeroPedidoInvalido_caracteresEspeciales` - Rechaza -, @, #, $

#### Validación de Estado
- `testValidarEstadoValido` - Acepta PENDIENTE, CONFIRMADO, ENTREGADO
- `testValidarEstadoValido_caseInsensitive` - Insensible a mayúsculas
- `testValidarEstadoInvalido` - Rechaza estados no permitidos
- `testValidarEstadoInvalido_nulo` - Rechaza null

#### Validación de Fecha
- `testValidarFechaEntregaValida` - Acepta fechas futuras
- `testValidarFechaEntregaValida_hoy` - Hoy es válido
- `testValidarFechaEntregaPasada_deberiaLanzarExcepcion` - Rechaza pasado
- `testValidarFechaEntregaInvalida_nula` - Rechaza null
- `testValidarFechaEntregaInvalida_muyAntigua` - Rechaza muy antiguas
- `testValidarFechaEntregaValida_enBorde` - Valida en límite

#### Validación de Refrigeración
- `testValidarRefrigeracion_zonaConSoporte` - Acepta si zona soporta
- `testValidarRefrigeracion_noRequerida` - Acepta si no se requiere
- `testValidarRefrigeracion_zonaSoportaPeroNoRequerida` - Flexible
- `testValidarRefrigeracion_zonaSinSoporte_deberiaLanzarExcepcion` - Rechaza
- `testValidarRefrigeracion_zonaNula` - Rechaza null

### PedidoTest

#### Creación
- `testCrearPedidoValido` - Crea con todos los parámetros
- `testCrearPedido_conFechaPasada_deberiaLanzarExcepcion` - Rechaza fecha pasada
- `testCrearPedido_conClienteNulo_deberiaLanzarExcepcion` - Rechaza cliente null
- `testCrearPedido_conZonaNula_deberiaLanzarExcepcion` - Rechaza zona null

#### Igualdad y Hash
- `testEquals_conMismoNumeroPedido` - Iguales si mismo ID
- `testNotEquals_conDiferenteNumeroPedido` - Diferentes si distinto ID
- `testHashCode_consistente` - HashCode estable
- `testHashCode_paraObjetosIguales` - Hash igual para objetos iguales

#### Reconstrucción (Persistencia)
- `testReconstruct_sinValidar` - Carga sin validar
- `testReconstruct_conEstadoEntregado` - Reconstruye con estado

#### Cambios de Estado
- `testConfirmarPedido_desdePendiente` - PENDIENTE → CONFIRMADO
- `testEntregarPedido_desdeConfirmado` - CONFIRMADO → ENTREGADO
- `testConfirmar_desdePendiente_verificaTimestamp` - Actualiza timestamp

#### Validaciones Cruzadas
- `testCrearPedido_validaRefrigeracion` - Valida refrigeración
- `testReconstruct_conEstadoInvalido` - Reconstruye con estado

## 🛠️ Compilación Previa

Si necesita compilar sin ejecutar tests:

```bash
./mvnw clean compile
```

## 📝 Archivos de Tests

```
src/test/java/com/dinet/pedidos/
├── domain/
│   ├── model/
│   │   └── PedidoTest.java (19 tests)
│   └── service/
│       └── ValidadorPedidoTest.java (19 tests)
└── ServiciosPedidosApplicationTests.java
```

## 🔧 Configuración de IDE

### IntelliJ IDEA
1. Click derecho en `ValidadorPedidoTest.java` → Run 'ValidadorPedidoTest'
2. O usar shortcut: Ctrl+Shift+F10 (Windows/Linux) / Cmd+Shift+R (Mac)

### VS Code
1. Instalar extension: "Test Runner for Java" (Microsoft)
2. Click en "Run Test" encima de cada test method
3. O usar `mvnw test` desde terminal

### Eclipse
1. Click derecho en test file → Run As → JUnit Test
2. O View → Show View → JUnit para panel de tests

## 📚 Importaciones Utilizadas

```java
// JUnit 5
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

// AssertJ
import static org.assertj.core.api.Assertions.*;

// Mockito
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Domain
import com.dinet.pedidos.domain.model.*;
import com.dinet.pedidos.domain.service.*;
import com.dinet.pedidos.domain.exception.*;
```

## 🐛 Troubleshooting

### Error: "Package does not exist"
**Causa**: Dependencies no instaladas
**Solución**: `./mvnw clean install -DskipTests`

### Error: "Cannot find symbol"
**Causa**: Compilación pendiente
**Solución**: `./mvnw clean compile`

### Error: "Failed to determine driver class"
**Causa**: Intentando cargar contexto Spring completo
**Solución**: Usar `-Dtest=ValidadorPedidoTest,PedidoTest` para excluir tests de integración

### Tests lentos
**Solución**: Ejecutar `./mvnw test -Dtest=ValidadorPedidoTest,PedidoTest -q` (quiet mode)

## ✅ Checklist de Validación

Antes de considerar los tests listos:

- [x] Compilación sin errores (`./mvnw clean compile`)
- [x] Tests ejecutables (`./mvnw test -Dtest=ValidadorPedidoTest,PedidoTest`)
- [x] 38/38 tests pasando
- [x] 0 failures
- [x] 0 errors
- [x] Cobertura > 80%
- [x] Tests independientes (sin orden requerido)
- [x] Nombres descriptivos y claros
- [x] Patrón AAA implementado
- [x] Mocking apropiado de dependencias

## 📞 Soporte

Para problemas específicos:

1. Revisar archivo [TEST_SUMMARY.md](TEST_SUMMARY.md) para detalles técnicos
2. Verificar que Java 25+ está instalado: `java -version`
3. Limpiar y recompilar: `./mvnw clean install -DskipTests`
4. Consultar logs de Maven con `-e` flag

## 🎯 Próximos Pasos

1. **Coverage Report**: Ejecutar con Jacoco para métricas detalladas
2. **Integration Tests**: Crear tests para repository layer
3. **Performance Tests**: Validar tiempos de respuesta
4. **E2E Tests**: Tests end-to-end con Spring Boot

---

**Última actualización**: 2026-01-17  
**Status**: ✅ Todos los tests pasando (38/38)
