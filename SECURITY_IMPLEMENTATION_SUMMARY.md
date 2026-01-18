# Implementación de Seguridad Spring Boot - Resumen Ejecutivo

## 📋 Resumen General

Se ha implementado un **sistema de seguridad completo** basado en **JWT y OAuth2 Resource Server** para la aplicación Spring Boot "Servicios Pedidos". La solución proporciona autenticación robusta con la capacidad de testing local sin depender de servidores de autorización externos.

---

## 📁 Archivos Creados/Modificados

### 1. **Configuración de Seguridad**

#### [SecurityConfig.java](src/main/java/com/dinet/pedidos/config/SecurityConfig.java)
- Configura `SecurityFilterChain` como Resource Server JWT
- Define autorización de endpoints (públicos vs protegidos)
- Implementa CORS con orígenes permitidos configurables
- Habilita `@PreAuthorize` para validación de métodos

**Endpoints públicos:**
- `/actuator/health`
- `/v3/api-docs/**`
- `/swagger-ui/**`
- `/api/test/**` (solo en modo mock)

**Endpoints protegidos:**
- `/pedidos/**` (requiere JWT válido)

---

### 2. **Generación de Tokens para Testing**

#### [MockJwtConfig.java](src/main/java/com/dinet/pedidos/config/MockJwtConfig.java)
- Genera pares de claves RSA automáticamente
- Crea tokens JWT válidos sin servidor externo
- Solo activa con `spring.security.mock-jwt.enabled=true`
- Proporciona `MockJwtTokenGenerator` bean

**Características:**
- Algoritmo: RS256 (RSA Signature with SHA-256)
- Tamaño de clave: 2048 bits
- Claims: subject, issuer, audience, timestamps, custom claims

#### [TestTokenController.java](src/main/java/com/dinet/pedidos/infrastructure/rest/controller/TestTokenController.java)
- Endpoints REST para generar tokens de prueba
- Disponible solo en perfil dev

**Endpoints:**
```
GET /api/test/quick-token
POST /api/test/generate-token?username=...&expirationSeconds=...&role=...
GET /api/test/multi-tokens
```

---

### 3. **Configuración de Propiedades**

#### [application.properties](src/main/resources/application.properties)
```properties
# OAuth2 Resource Server
spring.security.oauth2.resourceserver.jwt.issuer-uri=...
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=...

# Actuator & OpenAPI
management.endpoints.web.exposure.include=health,info,metrics
springdoc.swagger-ui.enabled=true
```

#### [application-dev.properties](src/main/resources/application-dev.properties)
```properties
# Mock JWT habilitado para desarrollo local
spring.security.mock-jwt.enabled=true
```

#### [application-test.properties](src/main/resources/application-test.properties)
```properties
# Configuración optimizada para testing
spring.security.mock-jwt.enabled=true
spring.datasource.url=jdbc:h2:mem:testdb
spring.flyway.enabled=false
```

---

### 4. **Documentación**

#### [README.md](README.md) - Documentación Completa
- Descripción general del proyecto
- Requisitos del sistema
- Guías de compilación y ejecución
- **Sección detallada de seguridad y autenticación:**
  - Cómo usar tokens autofirmados en desarrollo
  - Cómo integrar con servidor de autorización real (Keycloak)
  - Instrucciones paso a paso para obtener tokens
  - Ejemplos con cURL, Postman, HTTPie
  - Troubleshooting

#### [SECURITY_CONFIG.md](SECURITY_CONFIG.md) - Guía Técnica
- Explicación detallada de cada componente
- Diagramas de flujo de autenticación
- Debugging y mejores prácticas
- Configuración de validación adicional

#### [test-api.sh](test-api.sh) - Script de Testing
- Script Bash completo con ejemplos de testing
- Genera tokens y realiza requests a todos los endpoints
- Pruebas de validación (archivos vacíos, tipos, expiración)
- Uso de colores para mejor legibilidad

---

## 🔐 Arquitectura de Seguridad

### Flujo de Autenticación

```
┌─────────────────────────────────────────────────────────────────┐
│                      Cliente (cURL/Postman)                     │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                           ├─ 1. Solicita token (GET /api/test/quick-token)
                           │
┌──────────────────────────▼──────────────────────────────────────┐
│                  TestTokenController                             │
│  (solo si spring.security.mock-jwt.enabled=true)                │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                           ├─ 2. Genera token con MockJwtTokenGenerator
                           │
┌──────────────────────────▼──────────────────────────────────────┐
│                  MockJwtConfig                                   │
│  - KeyPair (RSA 2048 bits)                                      │
│  - Firma token con clave privada                                │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                           ├─ 3. Retorna token JWT firmado
                           │
┌──────────────────────────▼──────────────────────────────────────┐
│                      Cliente                                     │
│  Token: eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...                │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                           ├─ 4. Solicita recurso protegido
                           │    GET /pedidos/cargar
                           │    Authorization: Bearer <token>
                           │
┌──────────────────────────▼──────────────────────────────────────┐
│                  SecurityFilterChain                             │
│  - Extrae token del header Authorization                        │
│  - JwtDecoder valida el token                                   │
└──────────────────────────┬──────────────────────────────────────┘
                           │
                    ┌──────┴──────┐
                    │             │
             ¿Token válido?       │
                    │             │
          ┌─────────┘             └────────────┐
          │                                    │
    ✓ Válido                            ✗ Inválido/Expirado
          │                                    │
          ├─ 5a. Procesando                    ├─ 5b. Rechazado
          │     endpoint protegido              │     401 Unauthorized
          │                                    │
    ┌─────▼──────┐                     ┌──────▼────────┐
    │ Controlador │                     │ GlobalException│
    │ PedidoController                  │ Handler       │
    └────────────┘                      └───────────────┘
```

---

## 🚀 Casos de Uso

### Desarrollo Local

```bash
# 1. Ejecutar con perfil dev (mock JWT)
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 2. Generar token
curl http://localhost:8080/api/test/quick-token

# 3. Usar token en request protegido
curl -H "Authorization: Bearer <token>" \
     -H "Idempotency-Key: uuid" \
     -F "file=@pedidos.csv" \
     http://localhost:8080/pedidos/cargar
```

### Testing Automatizado

```bash
# Ejecutar script de testing completo
./test-api.sh

# O ejecutar con perfil test
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=test"
```

### Producción con Keycloak

```bash
# Configurar variables de entorno
export JWT_ISSUER_URI=https://keycloak.example.com/realms/myapp
export JWT_JWK_SET_URI=https://keycloak.example.com/realms/myapp/protocol/openid-connect/certs

# Ejecutar sin perfil mock
java -jar servicios-pedidos.jar
```

---

## 🔑 Estructura del Token JWT

### Header
```json
{
  "alg": "RS256",
  "typ": "JWT"
}
```

### Payload
```json
{
  "sub": "testuser",
  "iss": "mock-jwt-issuer",
  "aud": "account",
  "iat": 1705505400,
  "exp": 1705509000,
  "preferred_username": "testuser",
  "email_verified": true,
  "name": "Mock User - testuser",
  "given_name": "Mock",
  "family_name": "User",
  "scope": "profile email",
  "roles": "ROLE_USER"
}
```

---

## ✅ Validaciones Implementadas

### Validación de JWT
- ✓ Firma criptográfica (RS256)
- ✓ Tiempo de expiración
- ✓ Emisor (issuer)
- ✓ Audiencia (audience)

### Validación de Archivos (PedidoController)
- ✓ Archivo no vacío
- ✓ Extensión .csv
- ✓ Header Idempotency-Key presente y no vacío

### CORS
- ✓ Orígenes permitidos validados
- ✓ Métodos HTTP permitidos
- ✓ Headers personalizados permitidos

---

## 📊 Flujo de Excepciones

```
Request sin token
       ↓
SecurityConfig.authorizeHttpRequests()
       ↓
¿Endpoint público? → SÍ → Permitir acceso
       ↓ NO
¿Token presente? → NO → 401 Unauthorized
       ↓ SÍ
JwtDecoder.decode(token)
       ↓
¿Token válido? → NO → 401 Unauthorized (Bad credentials)
       ↓ SÍ
@PreAuthorize("isAuthenticated()") 
       ↓
¿Usuario autenticado? → NO → 403 Forbidden
       ↓ SÍ
Ejecutar endpoint
       ↓
¿Se lanza excepción? → NO → Respuesta 200/201
       ↓ SÍ
GlobalExceptionHandler.handle()
       ↓
ErrorResponse con código y mensaje
```

---

## 🛠️ Configuración Avanzada

### Habilitar Validación de Roles

En un controlador:

```java
@PostMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> adminEndpoint() {
    // Solo usuarios con rol ADMIN
}
```

### Agregar Validadores Personalizados

```java
@Bean
public JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
        // Lógica personalizada para extraer autoridades
    });
    return converter;
}
```

### Configurar Múltiples Orígenes CORS

En `application.properties`:

```properties
cors.allowed-origins=http://localhost:3000,http://localhost:4200,https://app.example.com
```

---

## 📚 Referencias y Recursos

### Documentación Oficial
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Security OAuth2](https://docs.spring.io/spring-security/reference/servlet/oauth2/)
- [Spring Security JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

### Tutoriales
- [Keycloak Setup](https://www.keycloak.org/getting-started)
- [JWT.io - Decodificar tokens](https://jwt.io)
- [OAuth2.0 RFC 6749](https://tools.ietf.org/html/rfc6749)

### Herramientas de Testing
- Postman (GUI)
- cURL (CLI)
- HTTPie (CLI amigable)
- Insomnia (GUI similar a Postman)

---

## 🔍 Debugging

### Ver logs de seguridad

```bash
# Agregar a application.properties
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.security.oauth2=DEBUG
```

### Decodificar token JWT en línea

```bash
# Usando jq
TOKEN="eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
echo "$TOKEN" | cut -d'.' -f2 | sed 's/-/+/g; s/_/\//g' | base64 -d | jq .
```

### Validar token con jwt.io

1. Ir a https://jwt.io
2. Pegar el token en el campo "Encoded"
3. Ver contenido decodificado
4. Verificar firma (en modo mock, usar la clave pública del servidor)

---

## ✨ Ventajas de esta Implementación

| Aspecto | Beneficio |
|--------|----------|
| **Testing Local** | No requiere servidor de autorización para desarrollo |
| **Flexibilidad** | Soporta tanto tokens locales como servidor externo |
| **Seguridad** | Validación criptográfica con RS256 |
| **Standards** | Sigue especificaciones OAuth2 y JWT |
| **Documentación** | Ejemplos completos con cURL, Postman, Bash |
| **CORS** | Configuración moderna con manejo de preflight |
| **Logging** | Correlación de requests con ID único |
| **Testing** | Script Bash completo para validación |

---

## 🎯 Próximos Pasos Opcionales

1. **Integrar Keycloak**
   - Instalar Keycloak localmente o usar instancia cloud
   - Configurar issuer-uri y jwk-set-uri
   - Crear realm y clientes

2. **Implementar Refresh Tokens**
   - Agregar lógica para renovar tokens expirados
   - Guardar tokens en cliente de forma segura

3. **Agregar Auditoría**
   - Log de todos los accesos
   - Tracking de cambios
   - Alertas de intentos fallidos

4. **Implementar Rate Limiting**
   - Limitar intentos de login
   - Proteger endpoints contra abuse

5. **Two-Factor Authentication (2FA)**
   - Integrar con TOTP (Google Authenticator)
   - SMS OTP (opcional)

---

## 📝 Notas Importantes

⚠️ **Para Producción:**
- Cambiar orígenes CORS a dominios reales
- Usar HTTPS para todos los endpoints
- Guardar claves privadas en secretos seguros (AWS Secrets Manager, HashiCorp Vault)
- Configurar expiration times apropiados para tokens
- Implementar refresh token rotation
- Monitorear logs de autenticación

✅ **Mejor Práctica:**
- Usar tokens de corta duración (15 minutos)
- Usar refresh tokens para renovar (1-7 días)
- Revocar tokens cuando se suspenda usuario
- Auditar todos los cambios de seguridad

---

Implementación completada con éxito ✨
