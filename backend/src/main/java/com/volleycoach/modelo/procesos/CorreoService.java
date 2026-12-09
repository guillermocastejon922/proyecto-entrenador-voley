package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.EnviarEntrenamientoDTO;
import com.volleycoach.dto.EntrenamientoGeneradoDTO;
import com.volleycoach.excepciones.CorreoException;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

import com.volleycoach.excepciones.DatosInvalidosException;
import java.util.LinkedHashMap;

@Service
public class CorreoService {

        private final RestClient brevoClient;
        private final EjercicioService ejercicioService;
        private final MaterialService materialService;

        @Value("${BREVO_API_KEY:}")
        private String apiKey;

        private static final String REMITENTE = "volleycoach.contacto@gmail.com";

        public CorreoService(
                        @Qualifier("brevoClient") RestClient brevoClient,
                        EjercicioService ejercicioService,
                        MaterialService materialService) {

                this.brevoClient = brevoClient;
                this.ejercicioService = ejercicioService;
                this.materialService = materialService;
        }

        // Envía un entrenamiento al correo indicado.
        public String enviarEntrenamiento(EnviarEntrenamientoDTO datos) {

                if (apiKey == null || apiKey.isBlank()) {
                        throw new CorreoException(
                                        "El servicio de correo no está configurado.");
                }

                EntrenamientoGeneradoDTO entrenamiento = datos.getEntrenamiento();
                validarEntrenamiento(entrenamiento);

                // Construimos la petición para Brevo.
                Map<String, Object> peticion = Map.of(
                                "sender", Map.of(
                                                "name", "VolleyCoach",
                                                "email", REMITENTE),
                                "to", List.of(
                                                Map.of(
                                                                "email", datos.getDestinatario())),
                                "subject", "VolleyCoach - " + entrenamiento.getTitulo(),
                                "textContent", construirContenido(datos));

                try {

                        JsonNode respuesta = brevoClient.post()
                                        .uri("/smtp/email")
                                        .body(peticion)
                                        .retrieve()
                                        .body(JsonNode.class);

                        if (respuesta == null
                                        || respuesta.path("messageId").asText().isBlank()) {

                                throw new CorreoException(
                                                "No se ha podido confirmar el envío.");
                        }

                        return respuesta.path("messageId").asText();

                } catch (RestClientResponseException e) {

                        int estado = e.getStatusCode().value();

                        if (estado == 429) {
                                throw new CorreoException(
                                                "Se ha alcanzado el límite de envío de correos.", e);
                        }

                        if (estado == 401 || estado == 403) {
                                throw new CorreoException(
                                                "El servicio de correo no está autorizado.", e);
                        }

                        throw new CorreoException(
                                        "No se ha podido enviar el correo.", e);

                } catch (ResourceAccessException e) {

                        throw new CorreoException(
                                        "No se ha podido conectar con Brevo.", e);
                }
        }

        // Construye el contenido del correo electrónico.
        private String construirContenido(EnviarEntrenamientoDTO datos) {

                EntrenamientoGeneradoDTO entrenamiento = datos.getEntrenamiento();

                StringBuilder contenido = new StringBuilder();

                int duracionTotal = 0;

                for (Ejercicio ejercicio : entrenamiento.getEjercicios()) {
                        duracionTotal += ejercicio.getDuracionMinutos();
                }

                contenido.append("VOLLEYCOACH\n\n");

                contenido.append("Entrenamiento: ")
                                .append(entrenamiento.getTitulo())
                                .append("\n");

                contenido.append("Fecha: ")
                                .append(datos.getFecha())
                                .append("\n");

                contenido.append("Duración total: ")
                                .append(duracionTotal)
                                .append(" minutos\n\n");

                contenido.append("Objetivos: ")
                                .append(entrenamiento.getObjetivos())
                                .append("\n\n");

                int numero = 1;

                for (Ejercicio ejercicio : entrenamiento.getEjercicios()) {

                        contenido.append(numero++)
                                        .append(". ")
                                        .append(ejercicio.getTitulo())
                                        .append("\n");

                        contenido.append("Tipo: ")
                                        .append(ejercicio.getTipo())
                                        .append("\n");

                        contenido.append("Duración: ")
                                        .append(ejercicio.getDuracionMinutos())
                                        .append(" minutos\n");

                        contenido.append("Descripción: ")
                                        .append(ejercicio.getDescripcion())
                                        .append("\n");

                        contenido.append("Material:\n");

                        if (ejercicio.getMaterial().isEmpty()) {

                                contenido.append("Sin material necesario.\n");

                        } else {

                                for (MaterialEjercicio material : ejercicio.getMaterial()) {

                                        contenido.append("- ")
                                                        .append(material.getNombre())
                                                        .append(": ")
                                                        .append(material.getCantidad())
                                                        .append("\n");
                                }
                        }

                        contenido.append("\n--------------------\n\n");
                }

                contenido.append("Entrenamiento compartido mediante VolleyCoach.");

                return contenido.toString();
        }

        // Comprueba las reglas de negocio y el catálogo de materiales.
        private void validarEntrenamiento(
                        EntrenamientoGeneradoDTO entrenamiento) {

                Map<String, String> errores = new LinkedHashMap<>();

                for (int i = 0; i < entrenamiento.getEjercicios().size(); i++) {

                        Ejercicio ejercicio = entrenamiento.getEjercicios().get(i);

                        // Validamos las reglas de negocio.
                        Map<String, String> erroresEjercicio = ejercicioService.validarReglas(ejercicio);

                        for (Map.Entry<String, String> error : erroresEjercicio.entrySet()) {

                                errores.put(
                                                "ejercicios[" + i + "]." + error.getKey(),
                                                error.getValue());
                        }

                        // Comprobamos los materiales contra el catálogo oficial.
                        for (int j = 0; j < ejercicio.getMaterial().size(); j++) {

                                MaterialEjercicio material = ejercicio.getMaterial().get(j);

                                if (!materialService.existe(material.getNombre())) {

                                        errores.put(
                                                        "ejercicios[" + i + "].material[" + j + "].nombre",
                                                        "El material no pertenece al catálogo oficial.");
                                }
                        }
                }

                if (!errores.isEmpty()) {
                        throw new DatosInvalidosException(errores);
                }
        }
}