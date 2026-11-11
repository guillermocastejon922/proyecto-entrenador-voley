package com.volleycoach.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// Importamos los métodos necesarios para simular
// peticiones HTTP y comprobar sus respuestas.
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Cargamos nuestra aplicación Spring Boot para las pruebas.
@SpringBootTest

// Permite simular peticiones HTTP sin arrancar Tomcat.
@AutoConfigureMockMvc
public class EjercicioControllerTest {

    // Spring nos proporciona automáticamente MockMvc.
    @Autowired
    private MockMvc mockMvc;

    // PRUEBA 1: El controlador acepta un ejercicio correcto.
    @Test
    public void ejercicioCorrecto() throws Exception {

        String json = """
            {
                "titulo": "Recepcion en parejas",
                "descripcion": "Ejercicio de recepcion",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION"],
                "duracionMinutos": 12,
                "jugadoresMinimos": 2,
                "jugadoresMaximos": 8,
                "material": []
            }
            """;

        // Enviamos el JSON al endpoint temporal.
        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                // Comprobamos que devuelve HTTP 200.
                .andExpect(status().isOk())

                // Comprobamos que devuelve el título esperado.
                .andExpect(jsonPath("$.titulo")
                        .value("Recepcion en parejas"));
    }

    // PRUEBA 2: Detectar título vacío y duración incorrecta.
    @Test
    public void ejercicioConCamposIncorrectos() throws Exception {

        String json = """
            {
                "titulo": "",
                "descripcion": "Ejercicio de recepcion",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION"],
                "duracionMinutos": 0,
                "jugadoresMinimos": 2,
                "material": []
            }
            """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                // El ejercicio debe ser rechazado.
                .andExpect(status().isBadRequest())

                // Comprobamos el formato de error acordado.
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))

                // Deben aparecer los dos campos incorrectos.
                .andExpect(jsonPath("$.errores.titulo").exists())
                .andExpect(jsonPath("$.errores.duracionMinutos").exists());
    }

    // PRUEBA 3: Comprobar las reglas de negocio.
    @Test
    public void ejercicioConReglasIncorrectas() throws Exception {

        String json = """
            {
                "titulo": "Recepcion",
                "descripcion": "Ejercicio de voleibol",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION", "RECEPCION"],
                "duracionMinutos": 12,
                "jugadoresMinimos": 8,
                "jugadoresMaximos": 4,
                "material": [
                    {"nombre": "cono", "cantidad": 3},
                    {"nombre": "cono", "cantidad": 5}
                ]
            }
            """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                .andExpect(status().isBadRequest())

                // Comprobamos el error del máximo de jugadores.
                .andExpect(jsonPath("$.errores.jugadoresMaximos")
                        .exists())

                // Comprobamos el objetivo repetido.
                .andExpect(jsonPath("$.errores['objetivos[1]']")
                        .exists())

                // Comprobamos el material repetido.
                .andExpect(jsonPath("$.errores['material[1].nombre']")
                        .exists());
    }

    // PRUEBA 4: Comprobar validaciones de materiales.
    @Test
    public void materialConCantidadIncorrecta() throws Exception {

        String json = """
            {
                "titulo": "Recepcion",
                "descripcion": "Ejercicio de voleibol",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION"],
                "duracionMinutos": 12,
                "jugadoresMinimos": 2,
                "material": [
                    {"nombre": "cono", "cantidad": 0}
                ]
            }
            """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                .andExpect(status().isBadRequest())

                // @Valid debe detectar el error del material.
                .andExpect(jsonPath("$.errores['material[0].cantidad']")
                        .exists());
    }


    // PRUEBA 5: Comprobar que se rechaza un tipo de dato incorrecto.
    @Test
    public void duracionConTexto() throws Exception {

        // La duración debería ser un número, no "doce".
        String json = """
            {
                "titulo": "Recepcion en parejas",
                "descripcion": "Ejercicio de recepcion",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION"],
                "duracionMinutos": "doce",
                "jugadoresMinimos": 2,
                "material": []
            }
            """;

        // Simulamos la petición HTTP.
        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                // Spring debe devolver HTTP 400.
                .andExpect(status().isBadRequest())

                // Comprobamos nuestro código de error.
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))

                // Debe informar de que el JSON no se puede procesar.
                .andExpect(jsonPath("$.errores.json")
                        .exists());
    }

    // PRUEBA 6: Comprobar que se rechaza un JSON mal escrito.
    @Test
    public void jsonMalFormado() throws Exception {

        // Falta una coma entre titulo y descripcion.
        String json = """
            {
                "titulo": "Recepcion"
                "descripcion": "Ejercicio de voleibol",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION"],
                "duracionMinutos": 12,
                "jugadoresMinimos": 2,
                "material": []
            }
            """;

        // Enviamos la petición al controlador.
        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                // Spring debe rechazarla.
                .andExpect(status().isBadRequest())

                // Comprobamos el formato de error acordado.
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))

                .andExpect(jsonPath("$.errores.json")
                        .exists());
    }

}
