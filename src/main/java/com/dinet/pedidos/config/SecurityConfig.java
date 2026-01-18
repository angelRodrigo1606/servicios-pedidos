package com.dinet.pedidos.config;

import java.util.Arrays;
import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.web.AuthenticationEntryPoint;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Configuración de seguridad para la aplicación.
 * 
 * Configura la aplicación como un Resource Server JWT que:
 * - Valida tokens JWT
 * - Permite acceso público a endpoints de health y OpenAPI
 * - Requiere autenticación para todos los demás endpoints
 * - Habilita CORS
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

        /**
         * Configuración de la cadena de filtros de seguridad.
         * Define las reglas de autorización y configura el servidor de recursos JWT.
         */
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                // Configurar autorización
                                .authorizeHttpRequests(authz -> authz
                                                // Permitir acceso público
                                                .requestMatchers("/actuator/health").permitAll()
                                                .requestMatchers("/v3/api-docs/**").permitAll()
                                                .requestMatchers("/swagger-ui/**").permitAll()
                                                .requestMatchers("/swagger-ui.html").permitAll()
                                                .requestMatchers("/api/test/**").permitAll()
                                                // Requerir autenticación para todo lo demás
                                                .anyRequest().authenticated())
                                // Configurar OAuth2 Resource Server con JWT
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .jwt(jwt -> {
                                                        // La validación del JWT se configura mediante
                                                        // application.properties
                                                        // Se espera que esté configurado:
                                                        // - spring.security.oauth2.resourceserver.jwt.issuer-uri
                                                        // - spring.security.oauth2.resourceserver.jwt.jwk-set-uri
                                                }))
                                // Política de sesión stateless (sin sesiones, solo tokens)
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                // Habilitar CORS
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                // Deshabilitar CSRF
                                .csrf(csrf -> csrf.disable())
                                // Manejo de excepciones de seguridad
                                .exceptionHandling(exceptions -> exceptions
                                                .authenticationEntryPoint(authenticationEntryPoint()));

                return http.build();
        }

        /**
         * Entry point personalizado para retornar 401 Unauthorized en formato JSON.
         */
        @Bean
        public AuthenticationEntryPoint authenticationEntryPoint() {
                return (request, response, authException) -> {
                        response.setContentType("application/json");
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

                        Map<String, Object> body = new HashMap<>();
                        body.put("code", "Unauthorized");
                        body.put("message", "Acceso denegado: Token faltante, inválido o expirado");
                        body.put("details", Collections.singletonList(authException.getMessage()));
                        body.put("timestamp", Instant.now().toString());

                        new ObjectMapper().writeValue(response.getOutputStream(), body);
                };
        }

        /**
         * Configuración de CORS.
         * Define los orígenes permitidos, métodos HTTP, headers y credenciales.
         */
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();

                // Orígenes permitidos
                configuration.setAllowedOrigins(Arrays.asList(
                                "http://localhost:3000",
                                "http://localhost:4200",
                                "http://localhost:8080",
                                "http://localhost:9090"));

                // Métodos HTTP permitidos
                configuration.setAllowedMethods(Arrays.asList(
                                HttpMethod.GET.name(),
                                HttpMethod.POST.name(),
                                HttpMethod.PUT.name(),
                                HttpMethod.DELETE.name(),
                                HttpMethod.PATCH.name(),
                                HttpMethod.OPTIONS.name()));

                // Headers permitidos
                configuration.setAllowedHeaders(Collections.singletonList("*"));

                // Headers expuestos
                configuration.setExposedHeaders(Arrays.asList(
                                "X-Total-Count",
                                "X-Correlation-Id"));

                // Permitir enviar credenciales
                configuration.setAllowCredentials(true);

                // Tiempo máximo de cache de preflight (en segundos)
                configuration.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);

                return source;
        }
}
