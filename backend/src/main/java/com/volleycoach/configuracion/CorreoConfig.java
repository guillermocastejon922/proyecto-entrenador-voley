package com.volleycoach.configuracion;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class CorreoConfig {

    // Recuperamos la clave desde las variables de entorno.
    @Value("${BREVO_API_KEY:}")
    private String apiKey;

    // Dirección base de la API de Brevo.
    private static final String URL_BASE = "https://api.brevo.com/v3";

    @Bean("brevoClient")
    public RestClient brevoClient() {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(30));

        return RestClient.builder()
                .requestFactory(factory)
                .baseUrl(URL_BASE)
                .defaultHeader("api-key", apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}