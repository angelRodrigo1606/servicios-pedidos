# Configuración de Seguridad y CORS

## SecurityConfig.java

Esta clase es responsable de:

1. **Configurar la cadena de filtros de seguridad (SecurityFilterChain)**
   - Define qué endpoints requieren autenticación
   - Configura el soporte para OAuth2 Resource Server con JWT
   - Establece la política de sesión como STATELESS (sin sesiones HTTP)

2. **Endpoints públicos (sin autenticación):**
   - `/actuator/health` - Health check de la aplicación
   - `/v3/api-docs/**` - Documentación OpenAPI
   - `/swagger-ui/**` - Interfaz Swagger UI
   - `/api/test/**` - Endpoints para generar tokens de testing

3. **Endpoints protegidos:**
   - Todos los demás endpoints requieren un token JWT válido en el header `Authorization`

4. **Configurar CORS (Cross-Origin Resource Sharing)**
   - Orígenes permitidos:
     - http://localhost:3000 (React apps)
     - http://localhost:4200 (Angular apps)
     - http://localhost:8080
     - http://localhost:9090
   
   - Métodos HTTP permitidos: GET, POST, PUT, DELETE, PATCH, OPTIONS
   - Headers personalizados permitidos: todos
   - Headers expuestos: X-Total-Count, X-Correlation-Id

5. **Validación de JWT**
   - Los tokens JWT se validan automáticamente mediante el decoder configurado
   - Las claves públicas se obtienen del servidor de autorización (issuer-uri)
   - En modo mock, se usan claves locales generadas automáticamente

## MockJwtConfig.java

Proporciona soporte para generar tokens JWT de testing sin depender de un servidor de autorización.

**Características:**
- Genera pares de claves RSA (2048 bits) automáticamente
- Crea tokens JWT válidos firmados localmente
- Solo se activa cuando `spring.security.mock-jwt.enabled=true`
- Proporciona un bean `MockJwtTokenGenerator` para crear tokens programáticamente

**Claims incluidos en cada token:**
- `sub` (subject) - Usuario
- `iss` (issuer) - "mock-jwt-issuer"
- `aud` (audience) - "account"
- `iat` (issued at) - Timestamp de emisión
- `exp` (expiration) - Timestamp de expiración
- `preferred_username` - Nombre de usuario preferido
- `email_verified` - true
- `name` - Nombre completo
- `given_name` - Nombre
- `family_name` - Apellido
- `scope` - "profile email" (si se proporciona rol)
- `roles` - Rol del usuario (si se proporciona)

## TestTokenController.java

Endpoints REST para generar tokens de testing:

```
GET /api/test/quick-token
  - Genera token rápido para "testuser"
  - Expiración: 1 hora
  - Respuesta: TokenResponse

POST /api/test/generate-token?username=...&expirationSeconds=...&role=...
  - username: Usuario para el token (default: "testuser")
  - expirationSeconds: Duración en segundos (default: 3600)
  - role: Rol del usuario (opcional)
  - Respuesta: TokenResponse

GET /api/test/multi-tokens
  - Genera 3 tokens para: user1, user2, admin
  - Respuesta: MultiTokenResponse
```

## Configuración en application.properties

```properties
# OAuth2 Resource Server - JWT
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8080/realms/test
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8080/realms/test/protocol/openid-connect/certs
```

- `issuer-uri`: URL del servidor de autorización (valida el claim `iss` del token)
- `jwk-set-uri`: URL para obtener las claves públicas de validación

## Configuración en application-dev.properties

```properties
spring.security.mock-jwt.enabled=true
```

Solo en este perfil se habilita la generación de tokens locales.

## Diagrama de Flujo de Autenticación

### Modo Producción (sin mock):

1. Cliente solicita token al servidor de autorización (Keycloak, Auth0, etc.)
2. Servidor de autorización emite token JWT firmado con clave privada
3. Cliente envía token en header `Authorization: Bearer <token>`
4. SecurityConfig intercepta la request
5. JwtDecoder valida el token usando la clave pública del issuer-uri
6. Si es válido, se procesa el endpoint protegido
7. Si es inválido o expirado, retorna 401 Unauthorized

### Modo Testing (con mock):

1. Cliente solicita token a `/api/test/generate-token` o similar
2. TestTokenController usa MockJwtTokenGenerator para crear el token
3. Token se firma localmente con la clave privada del par generado
4. Cliente envía token en header `Authorization: Bearer <token>`
5. SecurityConfig intercepta la request
6. JwtDecoder valida el token usando la clave pública del par local
7. Si es válido, se procesa el endpoint protegido

## Debugging

### Ver detalles de validación de JWT:

En `application.properties` o `application-dev.properties`, agrega:

```properties
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.security.oauth2.jwt=DEBUG
logging.level.org.springframework.security.oauth2.resourceserver=DEBUG
```

Esto mostrará:
- Errores de validación de JWT
- Claims extraídos del token
- Autorización (authorized/denied)

### Inspeccionar el contenido del token:

Usa un sitio como [jwt.io](https://jwt.io) para decodificar el token y ver sus claims.

## Mejores Prácticas

1. **En desarrollo**: Usa el perfil `dev` con mock JWT para evitar dependencias externas
2. **En staging/producción**: Configura la URL del servidor de autorización real
3. **CORS**: Limita los orígenes permitidos según tus necesidades
4. **CSRF**: Los tokens JWT no necesitan protección CSRF (está deshabilitada)
5. **Sesiones**: La aplicación no usa sesiones HTTP (STATELESS)
6. **Tokens**: Siempre usa HTTPS en producción para proteger los tokens

## Renovación y Expiración de Tokens

- Cada token tiene un tiempo de expiración configurado
- Cuando expira, el cliente debe solicitar un nuevo token al servidor de autorización
- La aplicación no hace refresh de tokens automáticamente
- Es responsabilidad del cliente manejar la renovación

## Validación Adicional

Para agregar validación adicional más allá del JWT (ej. verificar roles):

Usa anotaciones en los controladores:

```java
@PostMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> adminEndpoint() {
    // ...
}
```

Los roles se extraen del claim `roles` del token JWT.
