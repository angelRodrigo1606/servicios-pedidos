# OpenAPI / Swagger - Documentación

## Overview

La aplicación incluye documentación automática de la API mediante **OpenAPI 3.0** (Swagger) integrada con **springdoc-openapi**.

## Acceso a la Documentación

### UI de Swagger

```
http://localhost:8080/swagger-ui.html
```

Interfaz web interactiva donde puedes:
- Ver todas las operaciones disponibles
- Expandir detalles de cada endpoint
- Realizar pruebas (try it out)
- Ver esquemas de request/response

### OpenAPI Specification (JSON)

```
http://localhost:8080/v3/api-docs
```

Especificación en formato JSON que describe toda la API según estándar OpenAPI 3.0.

## Configuración

### OpenApiConfig.java

Localización: `src/main/java/com/dinet/pedidos/config/OpenApiConfig.java`

Define:
- **Información de la API**: Título, versión, descripción, contacto
- **Esquema de Seguridad**: JWT Bearer con instrucciones de obtención de token
- **Requerimiento Global**: Todos los endpoints requieren Bearer token

```java
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        // Información general
        Info info = new Info()
            .title("Servicio de Carga de Pedidos")
            .version("1.0.0")
            .description("API REST para carga masiva de pedidos desde CSV...");
        
        // Esquema JWT Bearer
        components.addSecuritySchemes("Bearer Authentication", 
            new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Ingrese un token JWT válido. " +
                           "Obtén tokens en: GET /api/test/quick-token")
        );
        
        // Requerimiento global
        return new OpenAPI()
            .info(info)
            .components(components)
            .addSecurityItem(
                new SecurityRequirement()
                    .addList("Bearer Authentication")
            );
    }
}
```

### application.yml

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs              # Ruta del JSON de OpenAPI
  swagger-ui:
    path: /swagger-ui.html          # Ruta de la UI interactiva
    enabled: true                   # Habilitar Swagger UI
    show-actuator: true             # Mostrar endpoints de Actuator
    operations-sorter: method       # Ordenar por método HTTP (GET, POST, etc.)
    tags-sorter: alpha              # Ordenar tags alfabéticamente
```

## Anotaciones en Controladores

### PedidoController

```java
@Tag(
    name = "Pedidos",
    description = "Operaciones de carga masiva de pedidos desde archivos CSV. " +
                  "Todas las operaciones requieren autenticación JWT Bearer."
)
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    
    @Operation(
        summary = "Cargar pedidos desde archivo CSV",
        description = "Procesa un archivo CSV con información de pedidos. " +
                      "Garantiza idempotencia mediante el header 'Idempotency-Key'...",
        security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @ApiResponse(responseCode = "200", description = "Carga exitosa")
    @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "500", description = "Error interno")
    @PostMapping("/cargar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CargaResponse> cargarPedidos(...) {
        // implementación
    }
}
```

### Anotaciones Utilizadas

| Anotación | Propósito |
|-----------|-----------|
| `@Tag` | Define la etiqueta del endpoint para agrupar operaciones |
| `@Operation` | Describe la operación (summary, description) |
| `@ApiResponse` | Documenta posibles respuestas HTTP |
| `@RequestBody` | Describe el cuerpo de la solicitud |
| `@SecurityRequirement` | Indica que requiere autenticación |
| `@Schema` | Define esquema de datos para request/response |
| `@Content` | Especifica el tipo de contenido (application/json, etc.) |

## Pruebas desde Swagger UI

### Paso 1: Obtener Token JWT

1. Abre Swagger UI: `http://localhost:8080/swagger-ui.html`
2. Busca el tag **"Test Token Controller"**
3. Expande `GET /api/test/quick-token`
4. Click en **"Try it out"** → **"Execute"**
5. Copia el `access_token` de la respuesta

### Paso 2: Autorizar

1. Haz scroll arriba en Swagger UI
2. Busca el botón **"Authorize"** (icono de candado)
3. En el campo de texto, pega: `Bearer <tu_token_aquí>`
4. Click en **"Authorize"** → **"Close"**

### Paso 3: Probar Endpoint de Carga

1. En el tag **"Pedidos"**, expande `POST /api/pedidos/cargar`
2. Click en **"Try it out"**
3. Completa los parámetros:
   - **Idempotency-Key**: `load-001` (o cualquier valor único)
   - **file**: Sube un archivo CSV
4. Click en **"Execute"**

### Archivo CSV de Ejemplo

```csv
numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id
PED001,1,2024-12-31,CONGELADO,Z1
PED002,1,2024-12-31,FRESCO,Z2
PED003,2,2025-01-15,CONGELADO,Z1
```

## Integración con Herramientas Externas

### Importar en Postman

1. Copia la URL: `http://localhost:8080/v3/api-docs`
2. Abre Postman → **Import** → **Link** → Pega la URL
3. Click **Continue** → **Import**
4. Postman cargará automáticamente todos los endpoints

### Integración con Redoc

Puedes generar documentación en Redoc:

```html
<!DOCTYPE html>
<html>
  <head>
    <title>Servicio de Carga de Pedidos - Redoc</title>
    <meta charset="utf-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://fonts.googleapis.com/css?family=Montserrat:300,400,700|Roboto:300,400,700" rel="stylesheet">
    <style>
      body {
        margin: 0;
        padding: 0;
      }
    </style>
  </head>
  <body>
    <redoc spec-url='http://localhost:8080/v3/api-docs'></redoc>
    <script src="https://cdn.jsdelivr.net/npm/redoc@latest/bundles/redoc.standalone.js"> </script>
  </body>
</html>
```

## Validación de la Configuración

### Verificar que OpenAPI está activo

```bash
# Obtener especificación OpenAPI
curl -s http://localhost:8080/v3/api-docs | jq '.info'

# Respuesta esperada:
# {
#   "title": "Servicio de Carga de Pedidos",
#   "version": "1.0.0",
#   "description": "API REST para la carga masiva...",
#   "contact": { ... }
# }
```

### Verificar seguridad en OpenAPI

```bash
# Ver esquemas de seguridad definidos
curl -s http://localhost:8080/v3/api-docs | jq '.components.securitySchemes'

# Respuesta esperada:
# {
#   "Bearer Authentication": {
#     "type": "http",
#     "scheme": "bearer",
#     "bearerFormat": "JWT"
#   }
# }
```

### Verificar endpoints documentados

```bash
# Listar todos los endpoints
curl -s http://localhost:8080/v3/api-docs | jq '.paths | keys'

# Respuesta esperada:
# [
#   "/api/pedidos/cargar",
#   "/api/test/quick-token",
#   "/api/test/generate-token",
#   "/api/test/multi-tokens",
#   ...
# ]
```

## Ejemplos de Respuestas Documentadas

### 200 OK - Carga Exitosa

```json
{
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "exitosa": true,
  "totalProcesados": 100,
  "totalGuardados": 100,
  "conError": 0,
  "detalleErrores": [],
  "mensaje": "Carga completada exitosamente"
}
```

### 200 OK - Idempotencia (Reintentos)

```json
{
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "exitosa": true,
  "totalProcesados": 0,
  "totalGuardados": 0,
  "conError": 0,
  "detalleErrores": [],
  "mensaje": "Carga ya procesada anteriormente (idempotencia)"
}
```

### 400 Bad Request

```json
{
  "timestamp": "2025-01-17T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Archivo requerido debe ser CSV"
}
```

### 401 Unauthorized

```json
{
  "timestamp": "2025-01-17T10:30:00Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Token JWT faltante o inválido"
}
```

## Troubleshooting

### Swagger UI no carga

**Problema**: `http://localhost:8080/swagger-ui.html` devuelve 404

**Solución**:
1. Verificar que springdoc-openapi está en pom.xml
2. Verificar que `springdoc.swagger-ui.enabled=true` en application.yml
3. Reiniciar la aplicación

### No aparece el token en el header

**Problema**: El Authorize dialog no funciona

**Solución**:
1. Verificar que OpenApiConfig está presente
2. Verificar que SecurityScheme está definido correctamente
3. Verificar que PedidoController tiene `@SecurityRequirement`

### Endpoint no documentado

**Problema**: Un endpoint existe pero no aparece en Swagger UI

**Solución**:
1. Agregar `@Operation` sobre el método
2. Agregar `@ApiResponse` para cada posible respuesta
3. Si es privado, verificar que no tiene `@Hidden`

## Mejores Prácticas

✅ **DO:**
- Documentar todos los endpoints con `@Operation`
- Incluir ejemplos en description
- Documentar todos los códigos de respuesta
- Usar tags para agrupar endpoints relacionados
- Mantener description conciso pero descriptivo

❌ **DON'T:**
- Dejar endpoints sin documentar
- Usar solo un `@ApiResponse` (documentar múltiples códigos)
- Nombres de operación genéricos ("get", "post")
- Documentación obsoleta o desactualizada

## Referencias

- [OpenAPI 3.0 Specification](https://spec.openapis.org/oas/v3.0.0)
- [springdoc-openapi Documentation](https://springdoc.org/)
- [Swagger Annotations Guide](https://swagger.io/specification/)
- [SpringBoot + OpenAPI Integration](https://spring.io/projects/springdoc-openapi)
