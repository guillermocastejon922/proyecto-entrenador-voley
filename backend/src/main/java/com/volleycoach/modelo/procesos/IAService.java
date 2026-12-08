package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Ejercicio;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@Service
public class IAService {

    private final RestClient groqClient;
    private final JsonMapper jsonMapper;

    @Value("${GROQ_API_KEY:}")
    private String apiKey;

    // Modelo de inteligencia artificial.
    private static final String MODELO = "openai/gpt-oss-20b";

    // Instrucciones que debe seguir la inteligencia artificial.
    private static final String PROMPT_EJERCICIO = """
            Eres un entrenador experto en voleibol.

            Tu función es generar ejercicios de entrenamiento
            realistas, seguros y adaptados a las indicaciones
            del entrenador.

            Devuelve exclusivamente un objeto JSON con estos campos:

            {
                "titulo": "",
                "descripcion": "",
                "tipo": "ANALITICO",
                "objetivos": ["RECEPCION"],
                "duracionMinutos": 15,
                "jugadoresMinimos": 6,
                "jugadoresMaximos": 12,
                "material": [
                    {
                        "nombre": "balon",
                        "cantidad": 6
                    }
                ]
            }

            REGLAS OBLIGATORIAS:

            - Tipos permitidos: ANALITICO, SINTETICO y GLOBAL.
            - Objetivos permitidos: RECEPCION, SAQUE, DEFENSA,
              COLOCACION, ATAQUE, BLOQUEO y PREPARACION_FISICA.
            - Materiales permitidos: balon, cono, red, aro y peto.
            - Las cantidades deben ser enteros positivos.
            - No repetir materiales ni objetivos.
            - Debe existir al menos un objetivo.
            - El máximo de jugadores puede ser null.
            - El máximo nunca puede ser menor que el mínimo.
            - Si no necesita material, devuelve un array vacío.
            - No incluyas identificadores.
            - Escribe en español.
            - Explica claramente la organización, ejecución
              y rotaciones del ejercicio.
            - Ajusta las cantidades de material al número de jugadores.
            - No incluyas texto fuera del JSON.
            """;

    public IAService(
            @Qualifier("groqClient") RestClient groqClient,
            JsonMapper jsonMapper) {

        this.groqClient = groqClient;
        this.jsonMapper = jsonMapper;
    }

    // Genera un ejercicio a partir de las indicaciones.
    public Ejercicio generarEjercicio(String indicaciones) {

        // Comprobamos que la clave esté configurada.
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "La inteligencia artificial no está configurada.");
        }

        // Construimos la petición que enviaremos a Groq.
        Map<String, Object> peticion = Map.of(
                "model", MODELO,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", PROMPT_EJERCICIO
                        ),
                        Map.of(
                                "role", "user",
                                "content", indicaciones
                        )
                ),
                "response_format", Map.of(
                        "type", "json_object"
                )
        );

        try {

            // Enviamos la petición HTTP.
            JsonNode respuesta = groqClient.post()
                    .uri("/chat/completions")
                    .body(peticion)
                    .retrieve()
                    .body(JsonNode.class);

            if (respuesta == null) {
                throw new IllegalStateException(
                        "La IA no ha devuelto ninguna respuesta.");
            }

            // Comprobamos que la generación haya terminado.
            JsonNode resultado = respuesta.path("choices").path(0);

            if (!"stop".equals(
                    resultado.path("finish_reason").asText())) {

                throw new IllegalStateException(
                        "La respuesta de la IA está incompleta.");
            }

            // Extraemos el JSON generado por la IA.
            String contenido = resultado
                    .path("message")
                    .path("content")
                    .asText();

            if (contenido.isBlank()) {
                throw new IllegalStateException(
                        "La respuesta de la IA está vacía.");
            }

            // Convertimos el JSON en nuestro objeto Ejercicio.
            Ejercicio ejercicio = jsonMapper.readValue(
                    contenido, Ejercicio.class);

            if (ejercicio == null) {
                throw new IllegalStateException(
                        "La IA no ha generado un ejercicio.");
            }

            // El identificador lo generará MySQL al guardar.
            ejercicio.setId(null);

            return ejercicio;

        } catch (Exception e) {

            throw new IllegalStateException(
                    "No se ha podido generar el ejercicio con IA.", e);
        }
    }
}