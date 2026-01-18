# Servicios Pedidos - Documentación

## Descripción General

Aplicación Spring Boot para la carga masiva de pedidos desde archivos CSV. La aplicación implementa un Resource Server JWT que requiere autenticación para acceder a la mayoría de endpoints.

## Tabla de Contenidos

- [Requisitos](#requisitos)
- [Construcción y Ejecución](#construcción-y-ejecución)
- [Seguridad y Autenticación](#seguridad-y-autenticación)
- [Testing con JWT](#testing-con-jwt)
- [Endpoints](#endpoints)
- [Configuración](#configuración)

## Requisitos

- **Java 17+**
- **Maven 3.8+**
- **PostgreSQL 12+** (o la base de datos configurada)
- **Docker** y **Docker Compose**

## Construcción y Ejecución

### Ejecución rápida con Docker

La forma más sencilla de ejecutar la aplicación y la base de datos es usando Docker Compose:

```bash
# Construir imagen y levantar servicios
docker compose up -d --build

# Ejecutar pruebas de integración
./test-api.sh

# Detener entorno y limpiar
docker compose down
```

### Compilar el proyecto localmente


```bash
mvn clean compile
```

### Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O también puedes compilar un JAR y ejecutarlo:

```bash
mvn clean package
java -jar target/servicios-pedidos-*.jar
```

## Seguridad y Autenticación

### Visión General

La aplicación está configurada como un **Resource Server OAuth2/JWT**. Esto significa que:

- Los endpoints están protegidos y requieren un token JWT válido
- La validación del token se realiza contra las claves públicas del servidor de autorización
- La aplicación no emite tokens, solo los valida
- Se soportan dos modos de operación:
  1. **Producción/Staging**: Valida tokens contra un servidor de autorización (Keycloak, Auth0, etc.)
  2. **Desarrollo/Testing**: Genera tokens locales firmados para testing sin dependencias externas

### Configuración de Seguridad

#### Endpoints públicos (sin autenticación requerida)

- `GET /actuator/health` - Health check
- `GET /v3/api-docs/**` - Documentación OpenAPI
- `GET /swagger-ui/**` - Interfaz Swagger UI

#### Endpoints protegidos (requieren autenticación)

- `POST /pedidos/cargar` - Carga de pedidos desde CSV
- Todos los demás endpoints REST requieren un token JWT válido

### CORS

La aplicación permite CORS desde los siguientes orígenes por defecto:

- `http://localhost:3000` (React apps)
- `http://localhost:4200` (Angular apps)
- `http://localhost:8080`
- `http://localhost:9090`

## Testing con JWT

### Opción 1: Testing Local con Tokens Autofirmados (RECOMENDADO)

Para desarrollo y testing local, puedes usar tokens JWT autofirmados sin necesidad de un servidor de autorización externo.

#### Paso 1: Habilitar Mock JWT

Crea un archivo `application-dev.properties` en `src/main/resources/`:

```properties
# Habilitar generador de tokens JWT local
spring.security.mock-jwt.enabled=true

# Las propiedades del servidor de autorización se ignoran en modo mock
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8080/realms/test
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8080/realms/test/protocol/openid-connect/certs
```

#### Paso 2: Ejecutar con perfil dev

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

O si usas el JAR compilado:

```bash
java -Dspring.profiles.active=dev -jar target/servicios-pedidos-*.jar
```

#### Paso 3: Obtener un token

Crea un script o usa una aplicación para generar tokens. Aquí te muestro varias formas:

##### Opción A: Usar cURL para obtener token

```bash
# Obtener token con cURL (asume que el servidor está en http://localhost:8080)
curl -X POST http://localhost:8080/api/test/generate-token \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "expirationSeconds": 3600}'
```

> **Nota**: El endpoint para generar tokens debe estar disponible en tu aplicación. Ver sección "Crear Endpoint para Generar Tokens de Testing" abajo.

##### Opción B: Usar Postman

1. Abre Postman
2. Crea una nueva request `POST`
3. URL: `http://localhost:8080/api/test/generate-token`
4. Body (JSON):
   ```json
   {
     "username": "testuser",
     "expirationSeconds": 3600
   }
   ```
5. Envía y copia el token de la respuesta

##### Opción C: Programa Java para generar tokens

Crea una pequeña aplicación o test que use `MockJwtTokenGenerator`:

```java
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JwtTokenGeneratorTest {
    
    @Autowired
    private MockJwtConfig.MockJwtTokenGenerator tokenGenerator;
    
    @Test
    public void generateTestToken() {
        String token = tokenGenerator.generateToken("testuser", 3600, "user");
        System.out.println("Token: " + token);
    }
}
```

### Opción 2: Testing con Servidor de Autorización Real (Keycloak)

Si usas un servidor de autorización real como Keycloak:

#### Paso 1: Configurar propiedades

En `application.properties`:

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8080/realms/test
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8080/realms/test/protocol/openid-connect/certs
```

#### Paso 2: Obtener token de Keycloak

```bash
curl -X POST http://localhost:8080/realms/test/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=myclient" \
  -d "client_secret=myclientsecret" \
  -d "username=myuser" \
  -d "password=mypassword" \
  -d "grant_type=password"
```

O con cliente de credenciales:

```bash
curl -X POST http://localhost:8080/realms/test/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=myclient" \
  -d "client_secret=myclientsecret" \
  -d "grant_type=client_credentials"
```

## Usando el Token en Requests

Una vez obtengas un token, úsalo en el header `Authorization`:

### Con cURL

```bash
TOKEN="eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: 123e4567-e89b-12d3-a456-426614174000" \
  -F "file=@pedidos.csv"
```

### Con Postman

1. Abre una request
2. Vete a la pestaña **Authorization**
3. Selecciona tipo **Bearer Token**
4. Pega el token en el campo **Token**
5. En **Headers** agrega:
   - Key: `Idempotency-Key`
   - Value: `123e4567-e89b-12d3-a456-426614174000`
6. En **Body** selecciona **form-data** y agrega:
   - Key: `file`
   - Type: **File**
   - Value: (selecciona tu archivo CSV)
7. Envía el request

### Con HTTPie

```bash
TOKEN="eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."

http --form POST http://localhost:8080/pedidos/cargar \
  "Authorization: Bearer $TOKEN" \
  "Idempotency-Key: 123e4567-e89b-12d3-a456-426614174000" \
  file@pedidos.csv
```

## Crear Endpoint para Generar Tokens de Testing

Para facilitar el testing, puedes crear un controlador que genere tokens locales. Crea el archivo:

### `src/main/java/com/dinet/pedidos/infrastructure/rest/controller/TestTokenController.java`

```java
package com.dinet.pedidos.infrastructure.rest.controller;

import com.dinet.pedidos.config.MockJwtConfig.MockJwtTokenGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para generar tokens JWT de testing.
 * Solo disponible cuando spring.security.mock-jwt.enabled=true
 */
@Tag(name = "Testing", description = "Endpoints de testing (solo en dev)")
@RestController
@RequestMapping("/api/test")
@ConditionalOnProperty(name = "spring.security.mock-jwt.enabled", havingValue = "true")
public class TestTokenController {

    private final MockJwtTokenGenerator tokenGenerator;

    public TestTokenController(MockJwtTokenGenerator tokenGenerator) {
        this.tokenGenerator = tokenGenerator;
    }

    @Operation(summary = "Generar token JWT para testing")
    @PostMapping("/generate-token")
    public ResponseEntity<TokenResponse> generateToken(
            @RequestParam(defaultValue = "testuser") String username,
            @RequestParam(defaultValue = "3600") long expirationSeconds,
            @RequestParam(required = false) String role
    ) {
        String token = tokenGenerator.generateToken(username, expirationSeconds, role);
        return ResponseEntity.ok(new TokenResponse(token, "Bearer", expirationSeconds));
    }

    /**
     * DTO para respuesta de token
     */
    public record TokenResponse(
            String accessToken,
            String tokenType,
            long expiresIn
    ) {}
}
```

Luego puedes usar este endpoint:

```bash
# Generar token para usuario "testuser"
curl -X POST "http://localhost:8080/api/test/generate-token?username=testuser&expirationSeconds=3600" \
  -H "Content-Type: application/json"

# Con rol específico
curl -X POST "http://localhost:8080/api/test/generate-token?username=testuser&role=admin&expirationSeconds=3600" \
  -H "Content-Type: application/json"
```

## Endpoints

### Públicos

- `GET /actuator/health` - Estado de salud de la aplicación
- `GET /v3/api-docs/**` - Documentación OpenAPI
- `GET /swagger-ui/**` - UI de Swagger

### Protegidos (requieren JWT)

#### Cargar Pedidos

```
POST /pedidos/cargar
Content-Type: multipart/form-data
Authorization: Bearer <token>

Headers:
  - Idempotency-Key: <uuid>

Body:
  - file: <archivo.csv>
```

**Respuesta exitosa (200)**:
```json
{
  "totalProcesados": 100,
  "guardados": 95,
  "conError": 5,
  "errores": [
    {
      "code": "NUMERO_PEDIDO_INVALIDO",
      "message": "El número de pedido es inválido",
      "row": 5
    }
  ],
  "correlationId": "123e4567-e89b-12d3-a456-426614174000"
}
```

## Configuración

### Variables de Entorno Principales

```bash
# JWT - Servidor de Autorización
JWT_ISSUER_URI=http://localhost:8080/realms/test
JWT_JWK_SET_URI=http://localhost:8080/realms/test/protocol/openid-connect/certs

# Base de Datos
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/pedidos
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=password

# Batch
BATCH_SIZE=100

# Server
SERVER_PORT=8080
```

### Perfiles de Spring

- **default**: Usa configuración del servidor de autorización real
- **dev**: Habilita generador de tokens locales
- **test**: Configuración para testing

Ejecuta con un perfil específico:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev,postgres"
```

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/com/dinet/pedidos/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java          # Configuración de seguridad JWT
│   │   │   └── MockJwtConfig.java           # Generador de tokens para testing
│   │   ├── application/
│   │   │   ├── dto/                         # DTOs de aplicación
│   │   │   └── usecase/                     # Casos de uso
│   │   ├── domain/                          # Lógica de dominio
│   │   ├── infrastructure/
│   │   │   ├── rest/
│   │   │   │   ├── controller/              # Controladores REST
│   │   │   │   └── dto/                     # DTOs REST
│   │   │   ├── persistence/                 # Acceso a datos
│   │   │   └── adapter/                     # Adaptadores
│   │   └── ServiciosPedidosApplication.java # Aplicación principal
│   └── resources/
│       ├── application.properties            # Configuración por defecto
│       └── db/migration/                     # Migraciones Flyway
└── test/                                     # Tests
```

## Troubleshooting

### Token inválido o expirado

- Verifica que el token no haya expirado
- Asegúrate de que el header `Authorization` tenga el formato `Bearer <token>`
- En modo mock, verifica que `spring.security.mock-jwt.enabled=true` esté habilitado

### CORS error

- Verifica que el origen de tu cliente esté en la lista permitida en `SecurityConfig`
- Asegúrate de enviar las request con el método HTTP correcto (OPTIONS para preflight)

### 401 Unauthorized

- El token no se proporcionó o es inválido
- Genera un nuevo token y reintenta

### 403 Forbidden

- El usuario está autenticado pero no tiene permisos para acceder al recurso
- Verifica los roles y permisos configurados

## Referencias

- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/)
- [OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8949)
- [Keycloak Documentation](https://www.keycloak.org/documentation)

## Licencia

[Especifica aquí]

## Contacto

[Información de contacto]
