# Plan de subsanación de arquitectura hexagonal

## 1. Reparar Inversión de Dependencias en `CargarPedidosService`
**Contexto**: La clase `CargarPedidosService` (Capa de Aplicación) depende directamente de la clase concreta `IdempotenciaService` (Capa de Infraestructura). Esto viola el principio de independencia de la infraestructura. La aplicación define **qué** se necesita (contrato), y la infraestructura define **cómo** se hace.

- [x] **Definir Interfaz de Puerto**: Crear la interfaz `IdempotenciaPort` (o `IdempotenciaService` interface) en la capa de Aplicación (ej. `com.dinet.pedidos.application.port.out`).
    - Métodos a abstraer: `calcularHashSHA256`, `verificarIdempotencia`, `registrarCarga`.
- [x] **Implementar Adaptador**: Refactorizar `com.dinet.pedidos.infrastructure.service.IdempotenciaService` para que implemente la nueva interfaz definida en la capa de Aplicación.
- [x] **Desacoplar Lógica de Negocio**: Actualizar `CargarPedidosService` para inyectar y usar la interfaz en lugar de la implementación concreta.
- [x] **Eliminar Dependencias Tóxicas**: Remover el `import` de `com.dinet.pedidos.infrastructure.*` en la clase `CargarPedidosService`.

## 2. Corregir Ubicación del Puerto de Entrada (Driving Port)
**Contexto**: La interfaz `CargarPedidosUseCase` está en `domain.port` pero utiliza objetos de la capa de Aplicación (`ResultadoCarga`). Esto rompe la regla de dependencia: el Dominio no debe conocer nada de la Aplicación. Además, un Caso de Uso es típicamente un concepto de Aplicación (orquestación), no de Dominio puro.

- [x] **Mover Interfaz**: Mover `CargarPedidosUseCase` desde `com.dinet.pedidos.domain.port` hacia `com.dinet.pedidos.application.port.in` (o mantenerla en `application.usecase`).
- [x] **Refactorizar Implementación**: Actualizar la declaración de `CargarPedidosService` para implementar la interfaz desde su nueva ubicación.
- [x] **Actualizar Consumidores**: Actualizar los imports en los controladores REST (`PedidoController`) que usan este Caso de Uso.
- [x] **Verificar Pureza del Dominio**: Confirmar que en `com.dinet.pedidos.domain` ya no existen referencias a `com.dinet.pedidos.application`.

## 3. Validación de Arquitectura
**Contexto**: Verificar que los cambios garantizan el cumplimiento estricto de la arquitectura hexagonal.

- [x] **Check de Imports**: Ejecutar una búsqueda para asegurar que `application` no importa `infrastructure` y `domain` no importa nada externo.
- [x] **Test de Compilación**: Verificar que el proyecto compila correctamente tras la refactorización (mvn clean compile).
