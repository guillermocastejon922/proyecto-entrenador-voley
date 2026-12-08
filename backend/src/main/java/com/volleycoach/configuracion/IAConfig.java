package com.volleycoach.configuracion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class IAConfig {

    // Recuperamos la clave desde la variable de entorno.
    @Value("${GROQ_API_KEY:}")
    private String apiKey;

    // Dirección base de la API de Groq.
    private static final String URL_BASE =
            "https://api.groq.com/openai/v1";

    // Creamos el cliente HTTP que utilizará nuestro servicio de IA.
    @Bean("groqClient")
    public RestClient groqClient() {

        return RestClient.builder()
                .baseUrl(URL_BASE)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}