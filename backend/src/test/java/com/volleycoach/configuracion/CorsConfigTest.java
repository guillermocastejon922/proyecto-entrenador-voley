package com.volleycoach.configuracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Cargamos Spring Boot indicando el origen de React
// que utilizaremos durante estas pruebas.
@SpringBootTest(properties = 
    "volleycoach.frontend.origin=http://localhost:3000")
@AutoConfigureMockMvc
public class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    // Origen autorizado de React.
    private final String origenPermitido = "http://localhost:3000";

    // Origen externo que no debe estar autorizado.
    private final String origenNoPermitido = "https://web-no-autorizada.example";

    // PRUEBA 1: Comprobar que React puede realizar
    // una petición previa de tipo OPTIONS.
    @Test
    public void origenPermitido() throws Exception {

        mockMvc.perform(options("/api/ejercicios/prueba")

                // Simulamos una petición desde React.
                .header("Origin", origenPermitido)

                // Indicamos el método que queremos utilizar.
                .header("Access-Control-Request-Method", "POST")

                // Indicamos las cabeceras que enviaremos.
                .header("Access-Control-Request-Headers",
                        "Content-Type, X-CSRF-TOKEN"))

                // La petición previa debe permitirse.
                .andExpect(status().isOk())

                // Comprobamos el origen autorizado.
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        origenPermitido))

                // Comprobamos que se permiten credenciales.
                .andExpect(header().string(
                        "Access-Control-Allow-Credentials",
                        "true"));
    }

    // PRUEBA 2: Comprobar que un origen externo
    // no está autorizado.
    @Test
    public void origenNoPermitido() throws Exception {

        mockMvc.perform(options("/api/ejercicios/prueba")

                // Simulamos una web no autorizada.
                .header("Origin", origenNoPermitido)

                .header("Access-Control-Request-Method", "POST"))

                // La petición debe rechazarse.
                .andExpect(status().isForbidden())

                // No debemos autorizar ese origen.
                .andExpect(header().doesNotExist(
                        "Access-Control-Allow-Origin"));
    }

    // PRUEBA 3: Permitir un origen no significa
    // permitir el acceso sin autenticación.
    @Test
    public void origenPermitidoSinAutenticacion() throws Exception {

        mockMvc.perform(get("/api/ejercicios")

                .header("Origin", origenPermitido))

                // El entrenador debe iniciar sesión.
                .andExpect(status().isUnauthorized())

                // React debe recibir nuestro error personalizado.
                .andExpect(jsonPath("$.codigo")
                        .value("NO_AUTENTICADO"))

                // Las cabeceras CORS deben seguir presentes.
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        origenPermitido))

                .andExpect(header().string(
                        "Access-Control-Allow-Credentials",
                        "true"));
    }
}
