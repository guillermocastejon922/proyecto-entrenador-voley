package com.volleycoach.configuracion;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {

    // Dirección desde la que React realizará las peticiones.
    // Podemos modificarla mediante una variable de entorno.
    @Value("${volleycoach.frontend.origin:http://localhost:3000}")
    private String origenFrontend;

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuracion = new CorsConfiguration();

        // Solo permitimos peticiones desde el origen de React.
        configuracion.setAllowedOrigins(
                List.of(origenFrontend)
        );

        // Métodos HTTP permitidos.
        configuracion.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        // Cabeceras que podrá enviar React.
        configuracion.setAllowedHeaders(
                List.of("Content-Type", "X-CSRF-TOKEN")
        );

        // Permitimos utilizar las cookies de sesión.
        configuracion.setAllowCredentials(true);

        // Aplicamos esta configuración a nuestra API.
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/api/**", configuracion);

        return source;
    }
}
