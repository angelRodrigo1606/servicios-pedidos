package com.dinet.pedidos.infrastructure.rest.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dinet.pedidos.config.MockJwtConfig.MockJwtTokenGenerator;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador para generar tokens JWT de testing.
 * 
 * Este controlador solo está disponible cuando spring.security.mock-jwt.enabled=true
 * (es decir, cuando se ejecuta con el perfil 'dev' o cuando se habilita explícitamente la propiedad).
 * 
 * Proporciona endpoints para generar tokens JWT firmados localmente sin necesidad
 * de un servidor de autorización externo.
 */
@Tag(name = "Testing", description = "Endpoints de testing para generar tokens (solo en perfil dev)")
@RestController
@RequestMapping("/api/test")
@ConditionalOnProperty(name = "spring.security.mock-jwt.enabled", havingValue = "true")
public class TestTokenController {

    private final MockJwtTokenGenerator tokenGenerator;

    public TestTokenController(MockJwtTokenGenerator tokenGenerator) {
        this.tokenGenerator = tokenGenerator;
    }

    /**
     * Genera un token JWT válido para testing.
     *
     * @param username Usuario para el cual generar el token (default: "testuser")
     * @param expirationSeconds Tiempo de expiración en segundos (default: 3600)
     * @param role Rol del usuario (opcional)
     * @return TokenResponse con el token generado
     */
    @Operation(
        summary = "Generar token JWT para testing",
        description = "Genera un token JWT válido firmado localmente. Útil para testing manual sin servidor de autorización."
    )
    @PostMapping("/generate-token")
    public ResponseEntity<TokenResponse> generateToken(
            @RequestParam(defaultValue = "testuser") String username,
            @RequestParam(defaultValue = "3600") long expirationSeconds,
            @RequestParam(required = false) String role
    ) {
        try {
            String token = tokenGenerator.generateToken(username, expirationSeconds, role);
            return ResponseEntity.ok(new TokenResponse(token, "Bearer", expirationSeconds));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Genera un token rápido con valores por defecto.
     * Usuario: "testuser", Expiración: 1 hora
     *
     * @return TokenResponse con el token generado
     */
    @Operation(
        summary = "Generar token JWT rápido",
        description = "Genera un token JWT con valores por defecto. Usuario: testuser, Expiración: 1 hora"
    )
    @GetMapping("/quick-token")
    public ResponseEntity<TokenResponse> quickToken() {
        try {
            String token = tokenGenerator.generateToken("testuser", 3600);
            return ResponseEntity.ok(new TokenResponse(token, "Bearer", 3600));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Genera múltiples tokens para diferentes usuarios.
     * Útil para testing con múltiples identidades.
     *
     * @return MultiTokenResponse con tokens para varios usuarios
     */
    @Operation(
        summary = "Generar tokens para múltiples usuarios",
        description = "Genera tokens JWT para varios usuarios de prueba"
    )
    @GetMapping("/multi-tokens")
    public ResponseEntity<MultiTokenResponse> multiTokens() {
        try {
            MultiTokenResponse response = new MultiTokenResponse(
                    tokenGenerator.generateToken("user1", 3600),
                    tokenGenerator.generateToken("user2", 3600),
                    tokenGenerator.generateToken("admin", 3600, "ROLE_ADMIN"),
                    "Bearer"
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * DTO para respuesta de token único
     */
    @Schema(description = "Respuesta con un token JWT")
    public record TokenResponse(
            @Schema(description = "Token JWT") String accessToken,
            @Schema(description = "Tipo de token") String tokenType,
            @Schema(description = "Tiempo de expiración en segundos") long expiresIn
    ) {}

    /**
     * DTO para respuesta con múltiples tokens
     */
    @Schema(description = "Respuesta con múltiples tokens JWT")
    public record MultiTokenResponse(
            @Schema(description = "Token para user1") String user1Token,
            @Schema(description = "Token para user2") String user2Token,
            @Schema(description = "Token para admin con rol ROLE_ADMIN") String adminToken,
            @Schema(description = "Tipo de token") String tokenType
    ) {}
}
