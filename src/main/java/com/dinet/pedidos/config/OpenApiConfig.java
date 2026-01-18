package com.dinet.pedidos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;// package io.swagger.v3.oas.models does not exist
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Configuración de OpenAPI 3.0 (Swagger) para la aplicación.
 * 
 * Define:
 * - Información general de la API
 * - Esquema de seguridad JWT Bearer
 * - Requerimiento global de seguridad
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configura el bean OpenAPI con información personalizada.
     * 
     * Incluye:
     * - Título y versión del servicio
     * - Descripción detallada
     * - Información de contacto
     * - Esquema de seguridad JWT Bearer
     * - Requerimiento de seguridad global
     * 
     * @return OpenAPI configurado
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Información de contacto
        Contact contact = new Contact()
            .name("DiNET - Equipo de Desarrollo")
            .email("desarrollo@dinet.com")
            .url("https://www.dinet.com");

        // Información general de la API
        Info info = new Info()
            .title("Servicio de Carga de Pedidos")
            .version("1.0.0")
            .description("API REST para la carga masiva de pedidos desde archivos CSV. " +
                        "Proporciona capacidades de procesamiento batch con garantías de idempotencia " +
                        "y manejo de concurrencia. Incluye autenticación JWT Bearer y validaciones " +
                        "exhaustivas de integridad de datos.")
            .contact(contact);

        // Configurar esquemas de seguridad
        Components components = new Components();
        
        // Esquema JWT Bearer
        components.addSecuritySchemes("Bearer Authentication", 
            new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Ingrese un token JWT válido. Obtén tokens en: GET /api/test/quick-token")
        );

        // Crear OpenAPI con información y componentes
        return new OpenAPI()
            .info(info)
            .components(components)
            .addSecurityItem(
                new SecurityRequirement()
                    .addList("Bearer Authentication")
            );
    }
}
