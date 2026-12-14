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
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import java.util.Set;
import java.util.LinkedHashMap;

import com.volleycoach.excepciones.IAException;

import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import com.volleycoach.dto.EntrenamientoGeneradoDTO;

@Service
public class IAService {

    private final RestClient groqClient;
    private final JsonMapper jsonMapper;
    private final Validator validator;
    private final EjercicioService ejercicioService;

    @Value("${GROQ_API_KEY:}")
    private String apiKey;

    // Modelo de inteligencia artificial.
    private static final String MODELO = "openai/gpt-oss-20b";

    // Instrucciones que debe seguir la inteligencia artificial.
    private static final String PROMPT_EJERCICIO = """
            Eres un entrenador especializado en voleibol de pista,
            con experiencia en categorias de formacion y competicion.

            Tu objetivo es generar ejercicios realistas, seguros,
            coherentes y aplicables en un entrenamiento.

            Devuelve exclusivamente un objeto JSON con esta estructura:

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

            REGLAS TECNICAS:

            - Tipos permitidos: ANALITICO, SINTETICO y GLOBAL.
            - Objetivos permitidos: RECEPCION, SAQUE, DEFENSA,
              COLOCACION, ATAQUE, BLOQUEO y PREPARACION_FISICA.
            - Materiales permitidos: balon, cono, red, aro y peto.
            - Las cantidades y la duracion deben ser enteros positivos.
            - No repetir materiales ni objetivos.
            - Debe existir al menos un objetivo.
            - El minimo de jugadores debe ser mayor que cero.
            - El maximo puede ser null, pero nunca inferior al minimo.
            - Si no se necesita material, devuelve un array vacio.
            - No incluyas identificadores.
            - Escribe en español.

            CRITERIOS DEPORTIVOS:

            - ANALITICO: trabajo aislado de una habilidad tecnica.
            - SINTETICO: combinacion de varias acciones del juego.
            - GLOBAL: situaciones reales o condicionadas de juego.

            - Adapta la dificultad a la edad y nivel de los jugadores.
            - Respeta la duracion solicitada por el entrenador.
            - No superes el material disponible.
            - Evita tiempos de espera innecesarios.
            - Favorece la participacion activa de todos los jugadores.
            - Explica la organizacion, ejecucion y rotaciones.
            - Incluye consignas tecnicas y criterios de exito.
            - Comprueba que los grupos sean compatibles con el numero
              de jugadores.
            - Asegurate de que los materiales coincidan con la descripcion.
            - Si solicitan un numero exacto de jugadores, adapta el
              ejercicio a ese numero.

            FORMATO DE LA DESCRIPCION:

            Organizacion: distribucion de jugadores y material.
            Ejecucion: instrucciones para realizar el ejercicio.
            Rotaciones: cuando y como cambiar los roles.
            Consignas: aspectos tecnicos que debe corregir el entrenador.

            No incluyas texto fuera del JSON.
            """;

    private static final String PROMPT_ENTRENAMIENTO = """
            Eres un entrenador especializado en voleibol de pista,
            con experiencia en categorias de formacion y competicion.

            Tu objetivo es diseñar entrenamientos completos, realistas,
            seguros y adaptados a las indicaciones del entrenador.

            Devuelve exclusivamente un objeto JSON con esta estructura:

            {
                "titulo": "Nombre del entrenamiento",
                "objetivos": "Objetivos generales de la sesion",
                "ejercicios": [
                    {
                        "titulo": "Nombre del ejercicio",
                        "descripcion": "Descripcion del ejercicio",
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
                ]
            }

            REGLAS TECNICAS:

            - Tipos permitidos: ANALITICO, SINTETICO y GLOBAL.
            - Objetivos permitidos en los ejercicios: RECEPCION,
              SAQUE, DEFENSA, COLOCACION, ATAQUE, BLOQUEO
              y PREPARACION_FISICA.
            - Materiales permitidos: balon, cono, red, aro y peto.
            - No repetir materiales ni objetivos dentro de un ejercicio.
            - Las cantidades y duraciones deben ser enteros positivos.
            - El minimo de jugadores debe ser mayor que cero.
            - El maximo puede ser null, pero nunca inferior al minimo.
            - No incluyas identificadores ni fechas.
            - Escribe en español.

            CRITERIOS DEPORTIVOS:

            - Respeta la duracion total solicitada por el entrenador.
            - La suma de los minutos de los ejercicios debe coincidir
              con la duracion solicitada.
            - Adapta todos los ejercicios al numero de jugadores.
            - Adapta la dificultad a la edad y nivel del equipo.
            - Organiza los ejercicios de forma progresiva.
            - Incluye calentamiento y vuelta a la calma cuando proceda,
              dentro de la duracion total.
            - Evita tiempos de espera innecesarios.
            - Respeta el material disponible.
            - Explica la organizacion, ejecucion y rotaciones.
            - No es obligatorio incluir los tres tipos de ejercicios.
            - Prioriza los objetivos indicados por el entrenador.
            - No incluyas texto fuera del JSON.
            """;

    public IAService(
            @Qualifier("groqClient") RestClient groqClient,
            JsonMapper jsonMapper,
            Validator validator,
            EjercicioService ejercicioService) {

        this.groqClient = groqClient;
        this.jsonMapper = jsonMapper;
        this.validator = validator;
        this.ejercicioService = ejercicioService;
    }

    // Genera un ejercicio a partir de las indicaciones.
    // Genera un ejercicio individual.
    public Ejercicio generarEjercicio(String indicaciones) {

        String contenido = solicitarIA(
                PROMPT_EJERCICIO, indicaciones);

        try {

            Ejercicio ejercicio = jsonMapper.readValue(
                    contenido, Ejercicio.class);

            if (ejercicio == null) {
                throw new IAException(
                        "La IA no ha generado un ejercicio.");
            }

            ejercicio.setId(null);

            validarEjercicioGenerado(ejercicio);

            return ejercicio;

        } catch (IAException e) {
            throw e;

        } catch (Exception e) {
            throw new IAException(
                    "No se ha podido generar un ejercicio válido.", e);
        }
    }

    // Genera un entrenamiento completo.
    public EntrenamientoGeneradoDTO generarEntrenamiento(
            String indicaciones) {

        String contenido = solicitarIA(
                PROMPT_ENTRENAMIENTO, indicaciones);

        try {

            EntrenamientoGeneradoDTO entrenamiento = jsonMapper.readValue(
                    contenido,
                    EntrenamientoGeneradoDTO.class);

            if (entrenamiento == null) {
                throw new IAException(
                        "La IA no ha generado un entrenamiento.");
            }

            validarEntrenamientoGenerado(entrenamiento);

            return entrenamiento;

        } catch (IAException e) {
            throw e;

        } catch (Exception e) {
            throw new IAException(
                    "No se ha podido generar un entrenamiento válido.", e);
        }
    }

    // Método común para comunicarnos con Groq.
    private String solicitarIA(String prompt, String indicaciones) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IAException(
                    "La inteligencia artificial no está configurada.");
        }

        Map<String, Object> peticion = Map.of(
                "model", MODELO,
                "temperature", 0.2,
                "reasoning_effort", "low",
                "max_completion_tokens", 8192,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", prompt),
                        Map.of(
                                "role", "user",
                                "content", indicaciones)),
                "response_format", Map.of(
                        "type", "json_object"));

        try {

            JsonNode respuesta = groqClient.post()
                    .uri("/chat/completions")
                    .body(peticion)
                    .retrieve()
                    .body(JsonNode.class);

            if (respuesta == null) {
                throw new IAException(
                        "La IA no ha devuelto ninguna respuesta.");
            }

            JsonNode resultado = respuesta.path("choices").path(0);

            if (!"stop".equals(
                    resultado.path("finish_reason").asText())) {

                throw new IAException(
                        "La respuesta de la IA está incompleta.");
            }

            String contenido = resultado
                    .path("message")
                    .path("content")
                    .asText();

            if (contenido.isBlank()) {
                throw new IAException(
                        "La respuesta de la IA está vacía.");
            }

            return contenido;

        } catch (RestClientResponseException e) {

            int estado = e.getStatusCode().value();

            if (estado == 429) {
                throw new IAException(
                        "Se ha alcanzado el límite de uso de la IA. "
                                + "Inténtalo más tarde.",
                        e);
            }

            if (estado == 401 || estado == 403) {
                throw new IAException(
                        "El servicio de IA no está configurado correctamente.",
                        e);
            }

            throw new IAException(
                    "El proveedor de inteligencia artificial no está disponible.",
                    e);

        } catch (ResourceAccessException e) {

            throw new IAException(
                    "No se ha podido conectar con el servicio de IA.", e);

        } catch (IAException e) {

            throw e;

        } catch (Exception e) {

            throw new IAException(
                    "No se ha podido obtener una respuesta de la IA.", e);
        }
    }

    // Comprueba que el ejercicio generado cumple nuestras reglas.
    private void validarEjercicioGenerado(Ejercicio ejercicio) {

        Map<String, String> errores = new LinkedHashMap<>();

        // Comprobamos las anotaciones de validación del bean.
        Set<ConstraintViolation<Ejercicio>> violaciones = validator.validate(ejercicio);

        for (ConstraintViolation<Ejercicio> violacion : violaciones) {

            errores.put(
                    violacion.getPropertyPath().toString(),
                    violacion.getMessage());
        }

        // Si las validaciones básicas son correctas,
        // comprobamos las reglas de negocio.
        if (errores.isEmpty()) {
            errores.putAll(
                    ejercicioService.validarReglas(ejercicio));
        }

        // No devolvemos ejercicios incorrectos al frontend.
        if (!errores.isEmpty()) {

            throw new IAException(
                    "La IA ha generado un ejercicio inválido: " + errores);
        }
    }

    // Comprueba que el entrenamiento generado es válido.
    private void validarEntrenamientoGenerado(
            EntrenamientoGeneradoDTO entrenamiento) {

        Set<ConstraintViolation<EntrenamientoGeneradoDTO>> violaciones = validator.validate(entrenamiento);

        if (!violaciones.isEmpty()) {
            throw new IAException(
                    "La IA ha generado un entrenamiento con datos inválidos.");
        }

        // Validamos individualmente todos sus ejercicios.
        for (Ejercicio ejercicio : entrenamiento.getEjercicios()) {

            ejercicio.setId(null);

            validarEjercicioGenerado(ejercicio);
        }
    }

}