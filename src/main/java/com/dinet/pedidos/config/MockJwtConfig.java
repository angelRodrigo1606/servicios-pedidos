package com.dinet.pedidos.config;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/**
 * Configuración para testing local con JWT autofirmados.
 * 
 * Activa solo cuando la propiedad spring.security.mock-jwt.enabled=true
 * Genera tokens JWT válidos localmente sin necesidad de un servidor de autorización externo.
 */
@Configuration
@ConditionalOnProperty(name = "spring.security.mock-jwt.enabled", havingValue = "true")
public class MockJwtConfig {

    private static final int KEY_SIZE = 2048;

    /**
     * Genera un par de claves RSA para firmar y validar JWT.
     */
    @Bean
    public KeyPair mockKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(KEY_SIZE);
        return keyPairGenerator.generateKeyPair();
    }

    /**
     * Crea un JwtDecoder que valida JWT firmados con la clave pública del par de claves generado.
     */
    @Bean
    public JwtDecoder jwtDecoder(KeyPair mockKeyPair) {
        RSAPublicKey publicKey = (RSAPublicKey) mockKeyPair.getPublic();
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }

    /**
     * Generador de tokens JWT para testing.
     * Crea tokens firmados válidos sin necesidad de un servidor de autorización.
     */
    @Bean
    public MockJwtTokenGenerator mockJwtTokenGenerator(KeyPair mockKeyPair) {
        return new MockJwtTokenGenerator((RSAPrivateKey) mockKeyPair.getPrivate());
    }

    /**
     * Servicio para generar tokens JWT de prueba firmados localmente.
     */
    public static class MockJwtTokenGenerator {

        private final RSAPrivateKey privateKey;

        public MockJwtTokenGenerator(RSAPrivateKey privateKey) {
            this.privateKey = privateKey;
        }

        /**
         * Genera un token JWT válido con claims básicos.
         *
         * @param subject El sujeto (usuario) del token
         * @param expirationSeconds Tiempo de expiración en segundos
         * @return Token JWT firmado
         */
        public String generateToken(String subject, long expirationSeconds) {
            try {
                return generateToken(subject, expirationSeconds, null);
            } catch (JOSEException e) {
                throw new RuntimeException("Error generando token JWT", e);
            }
        }

        /**
         * Genera un token JWT con claims personalizados.
         *
         * @param subject El sujeto (usuario) del token
         * @param expirationSeconds Tiempo de expiración en segundos
         * @param role Rol del usuario (opcional)
         * @return Token JWT firmado
         */
        public String generateToken(String subject, long expirationSeconds, String role) throws JOSEException {
            Instant now = Instant.now();
            Instant expiresAt = now.plusSeconds(expirationSeconds);

            JWTClaimsSet.Builder claimsBuilder = new JWTClaimsSet.Builder()
                    .subject(subject)
                    .issuer("mock-jwt-issuer")
                    .audience("account")
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(expiresAt))
                    .claim("preferred_username", subject)
                    .claim("email_verified", true)
                    .claim("name", "Mock User - " + subject)
                    .claim("given_name", "Mock")
                    .claim("family_name", "User");

            // Agregar scope y rol si se proporciona
            if (role != null && !role.isEmpty()) {
                claimsBuilder.claim("scope", "profile email");
                claimsBuilder.claim("roles", role);
                claimsBuilder.claim("client_roles", role);
            }

            JWTClaimsSet claims = claimsBuilder.build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.RS256),
                    claims
            );

            signedJWT.sign(new RSASSASigner(privateKey));

            return signedJWT.serialize();
        }

        /**
         * Genera un token JWT con expiración por defecto de 1 hora.
         *
         * @param subject El sujeto (usuario) del token
         * @return Token JWT firmado
         */
        public String generateToken(String subject) {
            return generateToken(subject, 3600); // 1 hora
        }
    }
}
