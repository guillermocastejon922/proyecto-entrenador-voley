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
import org.springframework.web.client.RestClientException;
import com.volleycoach.modelo.beans.Entrenamiento;
import java.io.IOException;
import java.util.Base64;

@Service
public class CorreoService {

        private final RestClient brevoClient;
        private final EjercicioService ejercicioService;
        private final EntrenamientoPdfService pdfService;

        @Value("${BREVO_API_KEY:}")
        private String apiKey;

        private static final String REMITENTE = "volleycoach.contacto@gmail.com";

        public CorreoService(
                        @Qualifier("brevoClient") RestClient brevoClient,
                        EjercicioService ejercicioService,
                        EntrenamientoPdfService pdfService) {

                this.brevoClient = brevoClient;
                this.ejercicioService = ejercicioService;
                this.pdfService = pdfService;
        }

        // Envía un entrenamiento al correo indicado.
        public String enviarEntrenamiento(EnviarEntrenamientoDTO datos) {

                if (apiKey == null || apiKey.isBlank()) {
                        throw new CorreoException(
                                        "El servicio de correo no está configurado.");
                }

                EntrenamientoGeneradoDTO entrenamiento = datos.getEntrenamiento();
                validarEntrenamiento(entrenamiento);
                // Generamos el PDF utilizando los datos del entrenamiento.
                Entrenamiento sesion = new Entrenamiento();

                sesion.setTitulo(entrenamiento.getTitulo());
                sesion.setFecha(datos.getFecha());
                sesion.setObjetivos(entrenamiento.getObjetivos());
                sesion.setEjercicios(entrenamiento.getEjercicios());

                String pdfBase64;

                try {

                        byte[] pdf = pdfService.generar(sesion);

                        pdfBase64 = Base64.getEncoder().encodeToString(pdf);

                } catch (IOException e) {

                        throw new CorreoException(
                                        "No se ha podido generar el PDF del entrenamiento.", e);
                }

                // Construimos la peticion para Brevo con el PDF adjunto.
                Map<String, Object> peticion = Map.of(
                                "sender", Map.of(
                                                "name", "VolleyCoach",
                                                "email", REMITENTE),
                                "to", List.of(
                                                Map.of("email", datos.getDestinatario())),
                                "subject", "VolleyCoach - " + entrenamiento.getTitulo(),
                                "textContent", construirContenido(datos),
                                "attachment", List.of(
                                                Map.of(
                                                                "name", "entrenamiento-volleycoach.pdf",
                                                                "content", pdfBase64)));

                try {

                        JsonNode respuesta = brevoClient.post()
                                        .uri("/smtp/email")
                                        .body(peticion)
                                        .retrieve()
                                        .body(JsonNode.class);

                        if (respuesta == null || !respuesta.path("messageId").isTextual()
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
                } catch (RestClientException e) {

                        throw new CorreoException(
                                        "Se ha recibido una respuesta incorrecta del servicio de correo.", e);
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

        private void validarEntrenamiento(
                        EntrenamientoGeneradoDTO entrenamiento) {

                Map<String, String> errores = new LinkedHashMap<>();

                for (int i = 0; i < entrenamiento.getEjercicios().size(); i++) {

                        Ejercicio ejercicio = entrenamiento.getEjercicios().get(i);

                        Map<String, String> erroresEjercicio = ejercicioService.validarReglas(ejercicio);

                        for (Map.Entry<String, String> error : erroresEjercicio.entrySet()) {

                                errores.put(
                                                "ejercicios[" + i + "]." + error.getKey(),
                                                error.getValue());
                        }
                }

                if (!errores.isEmpty()) {
                        throw new DatosInvalidosException(errores);
                }
        }
}