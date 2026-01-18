# OpenAPI Configuration - Changelog

## 17 de Enero de 2026

### Nuevos Archivos Creados

#### 1. `config/OpenApiConfig.java`
- **Ubicación**: `src/main/java/com/dinet/pedidos/config/`
- **Propósito**: Configuración centralizada de OpenAPI 3.0
- **Contenido**:
  - Bean `customOpenAPI()` que define metadatos de la API
  - Información: Título, versión, descripción, contacto
  - Esquema de seguridad: JWT Bearer
  - Requerimiento global de autenticación
  
**Código Principal**:
```java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        // Información API
        Info info = new Info()
            .title("Servicio de Carga de Pedidos")
            .version("1.0.0")
            .description("API REST para carga masiva de pedidos...")
            .contact(new Contact()
                .name("DiNET - Equipo de Desarrollo")
                .email("desarrollo@dinet.com")
            );
        
        // Esquema JWT
        Components components = new Components();
        components.addSecuritySchemes("Bearer Authentication", 
            new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
        );
        
        // OpenAPI con requerimiento global de seguridad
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

### Archivos Modificados

#### 1. `pom.xml`
**Cambio**: Agregar dependencia de springdoc-openapi
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.0.4</version>
</dependency>
```
**Motivo**: Proporciona integración automática de OpenAPI con Spring Boot
**Versión**: 2.0.4 (compatible con Spring Boot 4.0.1)

#### 2. `application.yml` (NUEVO)
**Cambio**: Crear archivo application.yml con configuración de springdoc
```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    show-actuator: true
    operations-sorter: method
    tags-sorter: alpha
```
**Motivo**: Configurar rutas de OpenAPI y UI de Swagger
**Nota**: Se mantiene application.properties como fallback

#### 3. `PedidoController.java`
**Cambios**:
1. Actualizar `@Tag`:
   ```java
   @Tag(
       name = "Pedidos",
       description = "Operaciones de carga masiva de pedidos desde archivos CSV. " +
                     "Todas las operaciones requieren autenticación JWT Bearer."
   )
   ```

2. Cambiar ruta de `/pedidos` a `/api/pedidos`:
   ```java
   @RequestMapping("/api/pedidos")
   ```

3. Enriquecer `@Operation` con detalles completos:
   ```java
   @Operation(
       summary = "Cargar pedidos desde archivo CSV",
       description = "Procesa un archivo CSV con información de pedidos. " +
                     "Garantiza idempotencia mediante el header 'Idempotency-Key'...",
       security = @SecurityRequirement(name = "Bearer Authentication"),
       requestBody = @RequestBody(...)
   )
   ```

4. Agregar `@ApiResponse` detalladas:
   ```java
   @ApiResponse(responseCode = "200", description = "Carga exitosa...")
   @ApiResponse(responseCode = "400", description = "Solicitud inválida...")
   @ApiResponse(responseCode = "401", description = "No autenticado...")
   @ApiResponse(responseCode = "500", description = "Error interno...")
   ```

5. Agregar imports de OpenAPI:
   ```java
   import io.swagger.v3.oas.annotations.security.SecurityRequirement;
   import io.swagger.v3.oas.annotations.parameters.RequestBody;
   ```

### Archivos de Documentación Creados

#### 1. `OPENAPI_SWAGGER_GUIDE.md`
- Guía completa de OpenAPI y Swagger
- Explicación de configuración
- Instrucciones de acceso a Swagger UI
- Ejemplos de uso
- Troubleshooting
- Integración con herramientas externas (Postman, Redoc)

#### 2. `OPENAPI_QUICK_START.md`
- Guía rápida de inicio
- Pasos de compilación y ejecución
- Ejemplo completo de carga de pedidos
- Referencias de seguridad
- Endpoints disponibles

#### 3. `verify-openapi.sh`
- Script bash para verificar configuración
- Valida:
  - Acceso a OpenAPI JSON
  - Acceso a Swagger UI
  - Información de la API
  - Esquema de seguridad JWT
  - Endpoints documentados

## Resumen de Cambios

### ✅ Completado

| Tarea | Estado | Detalles |
|-------|--------|----------|
| Crear OpenApiConfig.java | ✅ | Configuración centralizada de OpenAPI |
| Agregar springdoc-openapi | ✅ | Integración con Spring Boot |
| Actualizar application.yml | ✅ | Configuración de rutas y UI |
| Enriquecer PedidoController | ✅ | @Tag, @Operation, @ApiResponse |
| Compilación | ✅ | BUILD SUCCESS sin errores |
| Documentación | ✅ | Tres archivos de guía |
| Script de verificación | ✅ | verify-openapi.sh |

### 📊 Métricas

- **Nuevos archivos Java**: 1 (OpenApiConfig.java)
- **Archivos modificados**: 2 (pom.xml, PedidoController.java)
- **Nuevos archivos YAML**: 1 (application.yml)
- **Documentación**: 3 archivos de guía
- **Scripts**: 1 (verify-openapi.sh)

### 🔗 URLs Disponibles

Después de iniciar la aplicación:

```
Swagger UI:          http://localhost:8080/swagger-ui.html
OpenAPI JSON:        http://localhost:8080/v3/api-docs
Test Token:          http://localhost:8080/api/test/quick-token
Health Check:        http://localhost:8080/actuator/health
Metrics:             http://localhost:8080/actuator/metrics
```

## Pasos para Usar

### 1. Compilar
```bash
./mvnw clean compile
```

### 2. Ejecutar
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### 3. Acceder a Swagger
```
http://localhost:8080/swagger-ui.html
```

### 4. Obtener Token
```bash
curl http://localhost:8080/api/test/quick-token | jq '.access_token'
```

### 5. Autorizar en Swagger
- Click en "Authorize"
- Ingresar: `Bearer <token>`

### 6. Probar Endpoint
- POST /api/pedidos/cargar
- Upload CSV file
- Click "Execute"

## Cambios en Rutas de Endpoints

### Antes
```
POST /pedidos/cargar
```

### Después
```
POST /api/pedidos/cargar
```

**Motivo**: Seguir convención REST API (namespace /api)

## Dependencias Agregadas

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.0.4</version>
</dependency>
```

**Incluye automáticamente**:
- `springdoc-openapi-webmvc-core`: Core OpenAPI generator
- `springdoc-openapi-starter`: Spring Boot starter
- `swagger-ui`: UI web para documentación
- `swagger-annotations`: Anotaciones de OpenAPI 3.0

## Validación

### Compilación
```
✅ BUILD SUCCESS
```

### Endpoints Accesibles
```
✅ GET  /swagger-ui.html
✅ GET  /v3/api-docs
✅ POST /api/pedidos/cargar
✅ GET  /api/test/quick-token
```

### Documentación
```
✅ OPENAPI_SWAGGER_GUIDE.md
✅ OPENAPI_QUICK_START.md
✅ verify-openapi.sh
```

## Notas Importantes

1. **Versión de springdoc**: Usar 2.0.4 para Spring Boot 4.0.1
2. **Ruta API**: Cambio de `/pedidos` a `/api/pedidos`
3. **Autenticación**: Requerida en todos los endpoints
4. **Idempotencia**: Header `Idempotency-Key` documentado en OpenAPI
5. **Security Scheme**: JWT Bearer definido globalmente

## Próximos Pasos (Opcionales)

- [ ] Agregar más ejemplos en @Operation
- [ ] Documentar modelos de datos adicionales
- [ ] Integración con Keycloak (producción)
- [ ] API versioning (/api/v1, /api/v2)
- [ ] Rate limiting
- [ ] Webhooks para notificaciones

## Referencias

- [OpenAPI 3.0 Specification](https://spec.openapis.org/oas/v3.0.3)
- [springdoc-openapi GitHub](https://github.com/springdoc/springdoc-openapi)
- [Spring Boot + OpenAPI](https://spring.io/projects/springdoc-openapi)

---

**Fecha**: 17 de enero de 2026  
**Versión**: 1.0.0  
**Estado**: ✅ Completado
