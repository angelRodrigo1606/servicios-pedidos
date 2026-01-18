# Guía Rápida: OpenAPI + Swagger

## 🚀 Inicio Rápido

### 1. Compilar y Ejecutar

```bash
cd /home/ngel/Documentos/servicios-pedidos

# Compilar
./mvnw clean compile

# Ejecutar (en desarrollo)
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### 2. Acceder a Swagger UI

```
http://localhost:8080/swagger-ui.html
```

### 3. Obtener Token JWT

En Swagger, busca `GET /api/test/quick-token`:

```bash
# O desde terminal
curl http://localhost:8080/api/test/quick-token | jq '.access_token'
```

Respuesta:
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 3600
}
```

### 4. Autorizar en Swagger

1. Click en botón **"Authorize"** (arriba a la derecha)
2. Escribe: `Bearer <token_aquí>`
3. Click en **"Authorize"** → **"Close"**

### 5. Probar Endpoint

1. Expande `POST /api/pedidos/cargar`
2. Click **"Try it out"**
3. Ingresa:
   - **Idempotency-Key**: `test-load-001`
   - **file**: Sube `pedidos.csv`
4. Click **"Execute"**

## 📁 Archivos Clave

```
src/main/java/com/dinet/pedidos/
├── config/
│   └── OpenApiConfig.java          ← Configuración de OpenAPI
├── infrastructure/
│   └── rest/
│       └── controller/
│           └── PedidoController.java ← Endpoints documentados
└── ...

src/main/resources/
├── application.yml                  ← Config de springdoc-openapi
├── application-dev.properties       ← Mock JWT para desarrollo
└── ...
```

## 📚 Documentación Disponible

- [OPENAPI_SWAGGER_GUIDE.md](./OPENAPI_SWAGGER_GUIDE.md) - Guía completa de OpenAPI
- [IDEMPOTENCIA_SERVICE_DOCS.md](./IDEMPOTENCIA_SERVICE_DOCS.md) - Servicio de idempotencia
- [IDEMPOTENCIA_TESTING_GUIDE.md](./IDEMPOTENCIA_TESTING_GUIDE.md) - Tests y validación

## 🔧 Configuración de OpenApiConfig.java

### Información de la API

```java
Info info = new Info()
    .title("Servicio de Carga de Pedidos")
    .version("1.0.0")
    .description("API REST para carga masiva de pedidos desde CSV...")
    .contact(new Contact()
        .name("DiNET - Equipo de Desarrollo")
        .email("desarrollo@dinet.com")
    );
```

### Esquema JWT Bearer

```java
components.addSecuritySchemes("Bearer Authentication", 
    new SecurityScheme()
        .type(SecurityScheme.Type.HTTP)
        .scheme("bearer")
        .bearerFormat("JWT")
        .description("Ingrese un token JWT válido...")
);
```

### Requerimiento Global

Todos los endpoints requieren autenticación:

```java
return new OpenAPI()
    .info(info)
    .components(components)
    .addSecurityItem(
        new SecurityRequirement()
            .addList("Bearer Authentication")
    );
```

## ⚙️ Configuración en application.yml

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs              # Especificación JSON
  swagger-ui:
    path: /swagger-ui.html          # Interfaz web
    enabled: true
    show-actuator: true
    operations-sorter: method       # Ordenar por método
    tags-sorter: alpha              # Ordenar tags
```

## 📌 Anotaciones en PedidoController

### Tag (Agrupa Endpoints)

```java
@Tag(
    name = "Pedidos",
    description = "Operaciones de carga masiva de pedidos desde archivos CSV"
)
```

### Operation (Documenta el Endpoint)

```java
@Operation(
    summary = "Cargar pedidos desde archivo CSV",
    description = "Procesa un archivo CSV con información de pedidos. " +
                  "Garantiza idempotencia mediante header Idempotency-Key...",
    security = @SecurityRequirement(name = "Bearer Authentication")
)
```

### ApiResponse (Documenta Respuestas)

```java
@ApiResponse(responseCode = "200", 
    description = "Carga exitosa o retornada de caché (idempotencia)",
    content = @Content(schema = @Schema(implementation = CargaResponse.class))
)
@ApiResponse(responseCode = "400", description = "Solicitud inválida")
@ApiResponse(responseCode = "401", description = "No autenticado")
@ApiResponse(responseCode = "500", description = "Error interno")
```

## 🧪 Testing

### Verificar OpenAPI Configuration

```bash
# Ejecutar script de verificación
bash verify-openapi.sh

# Salida esperada:
# ✓ OpenAPI JSON accesible
# ✓ Swagger UI accesible
# ✓ Título: Servicio de Carga de Pedidos
# ✓ Versión: 1.0.0
# ✓ Esquema: Bearer Authentication
```

### Ver Especificación JSON

```bash
curl -s http://localhost:8080/v3/api-docs | jq '.'
```

### Listar Endpoints

```bash
curl -s http://localhost:8080/v3/api-docs | jq '.paths | keys'
```

## 📖 Ejemplo Completo: Carga desde cURL

```bash
#!/bin/bash

# 1. Obtener token
TOKEN=$(curl -s http://localhost:8080/api/test/quick-token | jq -r '.access_token')

# 2. Crear archivo de prueba
cat > pedidos.csv << 'EOF'
numero_pedido,cliente_id,fecha_entrega,tipo_refrigeracion,zona_id
PED001,1,2024-12-31,CONGELADO,Z1
PED002,1,2024-12-31,FRESCO,Z2
EOF

# 3. Hacer request
curl -X POST http://localhost:8080/api/pedidos/cargar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: load-$(date +%s)" \
  -F "file=@pedidos.csv" | jq '.'

# 4. Respuesta esperada:
# {
#   "correlationId": "...",
#   "exitosa": true,
#   "totalProcesados": 2,
#   "totalGuardados": 2,
#   "conError": 0,
#   "detalleErrores": [],
#   "mensaje": "Carga completada exitosamente"
# }
```

## 🔐 Seguridad

### Flujo de Autenticación

```
Usuario
    ↓
GET /api/test/quick-token  (en desarrollo)
    ↓
Obtener JWT Token
    ↓
POST /api/pedidos/cargar
  + Header: Authorization: Bearer <token>
  + Header: Idempotency-Key: <clave única>
    ↓
Servidor valida:
  1. Token JWT válido
  2. User autenticado
  3. Clave de idempotencia única
    ↓
Procesar o retornar resultado en caché
```

### Headers Requeridos

```
GET /api/pedidos/cargar
Authorization: Bearer <JWT_TOKEN>          # Obligatorio
Idempotency-Key: <unique-key>             # Obligatorio
```

## 🚨 Troubleshooting

### Swagger UI no carga

```bash
# Verificar que springdoc está en pom.xml
grep springdoc pom.xml

# Debe estar presente:
# <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>

# Reconstruir
./mvnw clean compile
```

### "Authorize" no funciona en Swagger

```bash
# Verificar OpenApiConfig.java existe
ls src/main/java/com/dinet/pedidos/config/OpenApiConfig.java

# Verificar que tiene SecurityScheme
grep -A 5 "addSecuritySchemes" \
  src/main/java/com/dinet/pedidos/config/OpenApiConfig.java
```

### Token no válido

```bash
# Obtener nuevo token
curl http://localhost:8080/api/test/quick-token

# El token expira en 3600 segundos (1 hora)
# Para tokens con mayor duración:
curl "http://localhost:8080/api/test/generate-token?expirationSeconds=86400"
```

## 📊 Endpoints Disponibles

```
GET  /api/test/quick-token              - Obtener token rápido (1h)
POST /api/test/generate-token           - Generar token personalizado
GET  /api/test/multi-tokens             - Obtener 3 tokens de prueba
POST /api/pedidos/cargar                - Cargar pedidos desde CSV
GET  /actuator/health                   - Health check
GET  /v3/api-docs                       - Especificación OpenAPI (JSON)
GET  /swagger-ui.html                   - Interfaz Swagger
```

## 📝 Notas Importantes

✅ **OpenAPI Configuration:**
- Bean personalizado en `OpenApiConfig.java`
- Información de API con contacto
- Esquema JWT Bearer definido
- Requerimiento de seguridad global

✅ **Swagger Integration:**
- UI interactiva en `/swagger-ui.html`
- Especificación JSON en `/v3/api-docs`
- Ordenamiento por método y tags
- Mostrar endpoints de Actuator

✅ **PedidoController Documentation:**
- Tag descriptivo para agrupar
- Operation con sumario y descripción
- ApiResponse para todos los códigos HTTP
- SecurityRequirement para indicar autenticación
- RequestBody documentado

✅ **Idempotencia:**
- Header `Idempotency-Key` requerido
- Hash SHA-256 del contenido
- Reintentos sin reprocesar
- Soporte para concurrencia

## 🔗 Referencias Útiles

- **OpenAPI 3.0 Spec**: https://spec.openapis.org/oas/v3.0.3
- **springdoc-openapi**: https://springdoc.org/
- **Swagger Editor**: https://editor.swagger.io/
- **Swagger UI Demo**: https://petstore.swagger.io/

---

**Última actualización**: 17 de enero de 2026
**Versión**: 1.0.0
