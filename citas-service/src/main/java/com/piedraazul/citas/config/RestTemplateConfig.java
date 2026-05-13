package com.piedraazul.citas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configura RestTemplate como bean de Spring para inyección.
 * RestTemplate es el cliente HTTP que usa citas-service para llamar
 * síncronamente a pacientes-service.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
