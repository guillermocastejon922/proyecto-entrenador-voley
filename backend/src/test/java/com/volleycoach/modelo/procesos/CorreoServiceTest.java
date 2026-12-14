package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.EnviarEntrenamientoDTO;
import com.volleycoach.dto.EntrenamientoGeneradoDTO;
import com.volleycoach.excepciones.CorreoException;
import com.volleycoach.modelo.beans.Ejercicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;

import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import java.util.Base64;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.mock.http.client.MockClientHttpRequest;

class CorreoServiceTest {

        private MockRestServiceServer servidor;
        private CorreoService servicio;
        private EnviarEntrenamientoDTO datos;

        private static final String URL = "https://api.brevo.com/v3/smtp/email";

        @BeforeEach
        void preparar() {

                RestClient.Builder builder = RestClient.builder()
                                .baseUrl("https://api.brevo.com/v3");

                servidor = MockRestServiceServer.bindTo(builder).build();

                EjercicioService ejercicioService = mock(EjercicioService.class);

                when(ejercicioService.validarReglas(any(Ejercicio.class)))
                                .thenReturn(Map.of());

                EntrenamientoPdfService pdfService = new EntrenamientoPdfService(
                                mock(EntrenamientoService.class));

                servicio = new CorreoService(
                                builder.build(), ejercicioService, pdfService);
                ReflectionTestUtils.setField(
                                servicio, "apiKey", "clave-de-prueba");

                JsonMapper mapper = JsonMapper.builder().build();

                String json = """
                                {
                                    "titulo": "Entrenamiento de recepcion",
                                    "objetivos": "Mejorar la recepcion",
                                    "ejercicios": [
                                        {
                                            "titulo": "Recepcion por parejas",
                                            "descripcion": "Practicar recepcion",
                                            "tipo": "ANALITICO",
                                            "objetivos": ["RECEPCION"],
                                            "duracionMinutos": 15,
                                            "jugadoresMinimos": 2,
                                            "jugadoresMaximos": 12,
                                            "material": []
                                        }
                                    ]
                                }
                                """;

                EntrenamientoGeneradoDTO entrenamiento = mapper.readValue(
                                json, EntrenamientoGeneradoDTO.class);

                datos = new EnviarEntrenamientoDTO();

                datos.setDestinatario("prueba@volleycoach.com");
                datos.setFecha(LocalDate.of(2026, 12, 16));
                datos.setEntrenamiento(entrenamiento);
        }

        // PRUEBA 1: Envio aceptado correctamente.
        @Test
        void enviaCorreoCorrectamente() {

                servidor.expect(requestTo(URL))
                                .andRespond(withSuccess(
                                                """
                                                                {"messageId": "mensaje-123"}
                                                                """,
                                                MediaType.APPLICATION_JSON));

                String resultado = servicio.enviarEntrenamiento(datos);

                assertEquals("mensaje-123", resultado);

                servidor.verify();
        }

        // PRUEBA 2: Respuesta sin identificador.
        @Test
        void rechazaRespuestaSinIdentificador() {

                servidor.expect(requestTo(URL))
                                .andRespond(withSuccess(
                                                "{}",
                                                MediaType.APPLICATION_JSON));

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 3: Identificador con formato incorrecto.
        @Test
        void rechazaIdentificadorNumerico() {

                servidor.expect(requestTo(URL))
                                .andRespond(withSuccess(
                                                """
                                                                {"messageId": 123}
                                                                """,
                                                MediaType.APPLICATION_JSON));

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 4: Respuesta JSON incorrecta.
        @Test
        void rechazaJsonIncorrecto() {

                servidor.expect(requestTo(URL))
                                .andRespond(withSuccess(
                                                "Respuesta incorrecta",
                                                MediaType.APPLICATION_JSON));

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 5: API Key incorrecta.
        @Test
        void controlaClaveIncorrecta() {

                servidor.expect(requestTo(URL))
                                .andRespond(withStatus(
                                                HttpStatus.UNAUTHORIZED));

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 6: Limite del proveedor alcanzado.
        @Test
        void controlaLimiteDelProveedor() {

                servidor.expect(requestTo(URL))
                                .andRespond(withStatus(
                                                HttpStatus.TOO_MANY_REQUESTS));

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 7: Ausencia de API Key.
        @Test
        void rechazaAusenciaDeClave() {

                ReflectionTestUtils.setField(
                                servicio, "apiKey", "");

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 8: Fallo interno del proveedor.
        @Test
        void controlaErrorDelProveedor() {

                servidor.expect(requestTo(URL))
                                .andRespond(withStatus(
                                                HttpStatus.INTERNAL_SERVER_ERROR));

                assertThrows(CorreoException.class,
                                () -> servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 9: Comprueba el nombre del archivo adjunto.
        @Test
        void enviaPdfAdjunto() {

                servidor.expect(requestTo(URL))
                                .andExpect(jsonPath("$.attachment[0].name")
                                                .value("entrenamiento-volleycoach.pdf"))
                                .andExpect(jsonPath("$.attachment[0].content")
                                                .isNotEmpty())
                                .andRespond(withSuccess(
                                                """
                                                                {"messageId": "mensaje-pdf"}
                                                                """,
                                                MediaType.APPLICATION_JSON));

                assertEquals("mensaje-pdf",
                                servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }

        // PRUEBA 10: Comprueba que el adjunto es un PDF real.
        @Test
        void adjuntaPdfValidoConElEntrenamiento() {

                servidor.expect(requestTo(URL))
                                .andExpect(request -> {

                                        MockClientHttpRequest peticion = (MockClientHttpRequest) request;

                                        JsonMapper mapper = JsonMapper.builder().build();

                                        String contenido = mapper
                                                        .readTree(peticion.getBodyAsString())
                                                        .path("attachment")
                                                        .path(0)
                                                        .path("content")
                                                        .asText();

                                        byte[] bytes = Base64.getDecoder()
                                                        .decode(contenido);

                                        try (PDDocument pdf = Loader.loadPDF(bytes)) {

                                                String texto = new PDFTextStripper().getText(pdf);

                                                assertTrue(pdf.getNumberOfPages() >= 1);
                                                assertTrue(texto.contains(
                                                                "Entrenamiento de recepcion"));
                                                assertTrue(texto.contains(
                                                                "Recepcion por parejas"));
                                        }
                                })
                                .andRespond(withSuccess(
                                                """
                                                                {"messageId": "mensaje-pdf-valido"}
                                                                """,
                                                MediaType.APPLICATION_JSON));

                assertEquals("mensaje-pdf-valido",
                                servicio.enviarEntrenamiento(datos));

                servidor.verify();
        }
}