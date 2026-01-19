# Plan de Pruebas Unitarias - Servicios Pedidos v1.0

Este documento sirve como hoja de ruta centralizada para la implementación de pruebas unitarias. Cada item está diseñado para ser ejecutado independientemente por distintos agentes de IA, con contexto suficiente para evitar errores.

>**Regla General**: No se deben usar tests de integración (@SpringBootTest) para estas tareas a menos que se especifique explícitamente. Usar Mockito y JUnit 5 puro donde sea posible para velocidad.

## 1. Capa de Dominio (Domain Layer)
*Objetivo: Validar lógica de negocio pura sin dependencias de frameworks externos.*

- [x] **Test Unitario: `ValidadorPedido`**
    - **Contexto**: Clase `com.dinet.pedidos.domain.service.ValidadorPedido`. Es responsable de reglas como "fecha futura", "número alfanumérico", "capacidad de frío de zona".
    - **Objetivos**:
        1. Verificar que `validarNumeroPedido` lance excepción con nulos, vacíos o caracteres especiales.
        2. Verificar que `validarFechaEntrega` rechace fechas pasadas (considerar TimeZone America/Lima).
        3. Verificar que `validarRefrigeracion` lance excepción si `requiereFrio=true` pero la Zona no tiene soporte.
        4. Validar casos de éxito.

- [x] **Test Unitario: `Pedido` (Agregado)**
    - **Contexto**: Clase `com.dinet.pedidos.domain.model.Pedido`. Contiene lógica de fábrica (`crear`) y transiciones de estado (`confirmar`, `entregar`).
    - **Objetivos**:
        1. Testear Factory Method `crear()`: Debe asignar ID, fecha creación, estado inicial PENDIENTE.
        2. Testear `confirmar()`: Solo permitido desde estado PENDIENTE. Debe actualizar `updatedAt`.
        3. Testear `entregar()`: Solo permitido desde estado CONFIRMADO.
        4. Verificar que se lanzan `IllegalStateException` para transiciones inválidas.

- [x] **Tests Unitarios: Value Objects (`NumeroPedido`, `ClienteId`, `ZonaId`)**
    - **Contexto**: Paquete `com.dinet.pedidos.domain.model`. Son objetos inmutables que encapsulan identificadores.
    - **Objetivos**:
        1. Verificar validaciones en constructor (no nulo, no vacío).
        2. Verificar igualdad (`equals/hashCode`) basada en el valor interno.

## 2. Capa de Aplicación (Application Layer)
*Objetivo: Validar los casos de uso orquestando dominio y puertos.*

- [x] **Test Unitario: `CargarPedidosService` (Lógica Principal)**
    - **Contexto**: Clase `com.dinet.pedidos.application.usecase.CargarPedidosService`. Orquesta la lectura del CSV, validación y persistencia.
    - **Dependencias a Mockear**: `PedidoRepository`, `ClienteRepository`, `ZonaRepository`, `IdempotenciaPort`.
    - **Objetivos**:
        1. **Caso Éxito Completo**: Simular CSV con 2 líneas válidas. Verificar que se llama a `pedidoRepository.guardarTodos` con 2 entidades.
        2. **Caso Idempotencia**: Simular que `idempotenciaPort.verificarIdempotencia` devuelve `true`. El servicio debe retornar inmediatamente el éxito sin procesar.
        3. **Validación Cliente/Zona**: Simular que `clienteRepository` no encuentra un ID. Verificar que esa línea se marca con error en el `ResultadoCarga` pero las otras se procesan.
        4. **Validación Duplicados DB**: Simular que el repositorio devuelve que un `NumeroPedido` ya existe. Esa línea debe fallar.

## 3. Capa de Infraestructura - REST (Controller Layer)
*Objetivo: Validar la capa de entrada HTTP.*

- [x] **Slice Test: `PedidoController`**
    - **Contexto**: Clase `com.dinet.pedidos.infrastructure.rest.controller.PedidoController`.
    - **Tecnología**: Usar `@WebMvcTest(PedidoController.class)`. Mockear `CargarPedidosUseCase`, `JwtDecoder` (si hay seguridad habilitada en tests).
    - **Objetivos**:
        1. **200 OK**: Al subir un `.csv` válido y recibir respuesta exitosa del UseCase. Verificar estructura JSON.
        2. **400 Bad Request (Archivo)**: Subir archivo vacío o `.txt`.
        3. **400 Bad Request (Headers)**: Omitir header `Idempotency-Key`.
        4. **Manejo de Excepciones**: Simular error runtime en el servicio y verificar respuesta 500 estándar.

## 4. Capa de Infraestructura - Persistencia (Adapters/Mappers)
*Objetivo: Validar que la traducción entre Entidades JPA y Modelos de Dominio es correcta.*

- [x] **Test Unitario: `PedidoMapper`**
    - **Contexto**: Clase `com.dinet.pedidos.infrastructure.persistence.adapter.PedidoMapper`. Convierte entre `Pedido` (Dominio) y `PedidoEntity` (JPA).
    - **Objetivos**:
        1. `toEntity`: Verificar que todos los campos (incluyendo flags booleanos y fechas) se pasan correctamente.
        2. `toDomain`: Verificar que reconstruye el objeto de dominio con el estado exacto de la BD, sin perder datos.

- [x] **Test Integración de Repositorio (Opcional - @DataJpaTest)**
    - **Contexto**: `PedidoJpaRepository` y `PedidoRepositoryAdapter`.
    - **Objetivos**:
        1. Verificar que `guardarTodos` persiste realmente en H2/TestContainers.
        2. Validar que la restricción `unique` de `numero_pedido` funciona.
