package com.volleycoach.modelo.procesos;

import com.volleycoach.excepciones.IAException;
import com.volleycoach.modelo.beans.Ejercicio;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;

import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class IAServiceTest {

    private ValidatorFactory factory;
    private MockRestServiceServer servidor;
    private IAService servicio;
    private JsonMapper jsonMapper;

    @BeforeEach
    void preparar() {

        factory = Validation.buildDefaultValidatorFactory();
        jsonMapper = JsonMapper.builder().build();

        // Simulamos el servidor de Groq.
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1");

        servidor = MockRestServiceServer.bindTo(builder).build();

        EjercicioService ejercicioService = mock(EjercicioService.class);

        when(ejercicioService.validarReglas(any(Ejercicio.class)))
                .thenReturn(Map.of());

        servicio = new IAService(
                builder.build(),
                jsonMapper,
                factory.getValidator(),
                ejercicioService);

        // Clave ficticia, no realiza peticiones reales.
        ReflectionTestUtils.setField(
                servicio, "apiKey", "clave-de-prueba");
    }

    @AfterEach
    void cerrar() {
        factory.close();
    }

    // Simula el formato de respuesta de Groq.
    private String respuestaGroq(String contenido) {

        return jsonMapper.writeValueAsString(Map.of(
                "choices", List.of(
                        Map.of(
                                "finish_reason", "stop",
                                "message", Map.of(
                                        "content", contenido)))));
    }

    // PRUEBA 1: Generacion correcta de un ejercicio.
    @Test
    void generaEjercicioCorrectamente() {

        String ejercicioJson = """
                {
                    "titulo": "Recepcion por parejas",
                    "descripcion": "Practicar la recepcion",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION"],
                    "duracionMinutos": 15,
                    "jugadoresMinimos": 2,
                    "jugadoresMaximos": 12,
                    "material": []
                }
                """;

        servidor.expect(requestTo(
                "https://api.groq.com/openai/v1/chat/completions"))
                .andRespond(withSuccess(
                        respuestaGroq(ejercicioJson),
                        MediaType.APPLICATION_JSON));

        Ejercicio resultado = servicio.generarEjercicio("Trabajar recepcion");

        assertEquals("Recepcion por parejas",
                resultado.getTitulo());

        assertEquals(15, resultado.getDuracionMinutos());
        assertNull(resultado.getId());

        servidor.verify();
    }

    // PRUEBA 2: Rechaza una respuesta JSON incorrecta.
    @Test
    void rechazaJsonIncorrecto() {

        servidor.expect(requestTo(
                "https://api.groq.com/openai/v1/chat/completions"))
                .andRespond(withSuccess(
                        respuestaGroq("Esto no es un JSON"),
                        MediaType.APPLICATION_JSON));

        assertThrows(IAException.class,
                () -> servicio.generarEjercicio("Recepcion"));

        servidor.verify();
    }

    // PRUEBA 3: Rechaza ejercicios con datos invalidos.
    @Test
    void rechazaEjercicioInvalido() {

        servidor.expect(requestTo(
                "https://api.groq.com/openai/v1/chat/completions"))
                .andRespond(withSuccess(
                        respuestaGroq("{}"),
                        MediaType.APPLICATION_JSON));

        assertThrows(IAException.class,
                () -> servicio.generarEjercicio("Recepcion"));

        servidor.verify();
    }

    // PRUEBA 4: Controla el limite de uso de Groq.
    @Test
    void controlaLimiteDelProveedor() {

        servidor.expect(requestTo(
                "https://api.groq.com/openai/v1/chat/completions"))
                .andRespond(withStatus(
                        HttpStatus.TOO_MANY_REQUESTS));

        assertThrows(IAException.class,
                () -> servicio.generarEjercicio("Recepcion"));

        servidor.verify();
    }

    // PRUEBA 5: Controla una API Key incorrecta.
    @Test
    void controlaClaveIncorrecta() {

        servidor.expect(requestTo(
                "https://api.groq.com/openai/v1/chat/completions"))
                .andRespond(withStatus(
                        HttpStatus.UNAUTHORIZED));

        assertThrows(IAException.class,
                () -> servicio.generarEjercicio("Recepcion"));

        servidor.verify();
    }

    // PRUEBA 6: Controla la ausencia de API Key.
    @Test
    void rechazaAusenciaDeClave() {

        ReflectionTestUtils.setField(
                servicio, "apiKey", "");

        assertThrows(IAException.class,
                () -> servicio.generarEjercicio("Recepcion"));

        servidor.verify();
    }
}