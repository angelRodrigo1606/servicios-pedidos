package com.dinet.pedidos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.dinet.pedidos.domain.service.ValidadorPedido;

/**
 * Configuración de beans del dominio.
 */
@Configuration
public class DomainConfig {

    /**
     * Bean para validador de pedidos.
     */
    @Bean
    public ValidadorPedido validadorPedido() {
        return new ValidadorPedido();
    }
}
