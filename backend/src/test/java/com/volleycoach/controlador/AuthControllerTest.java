package com.volleycoach.controlador;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Ejercicio válido para comprobar las peticiones POST.
    private final String ejercicioJson = """
        {
            "titulo": "Recepcion en parejas",
            "descripcion": "Ejercicio de recepcion",
            "tipo": "ANALITICO",
            "objetivos": ["RECEPCION"],
            "duracionMinutos": 12,
            "jugadoresMinimos": 2,
            "material": []
        }
        """;

    // PRUEBA 1: Obtener un token sin iniciar sesión.
    @Test
    public void obtenerTokenCsrf() throws Exception {

        mockMvc.perform(get("/api/auth/csrf"))

                // El endpoint debe ser público.
                .andExpect(status().isOk())

                // Comprobamos el nombre de la cabecera.
                .andExpect(jsonPath("$.headerName")
                        .value("X-CSRF-TOKEN"))

                // Comprobamos que existe un token.
                .andExpect(jsonPath("$.token")
                        .isNotEmpty());
    }

    // PRUEBA 2: Utilizar un token real con su sesión.
    @Test
    @WithMockUser(username = "entrenador@prueba.com")
    public void utilizarTokenCsrf() throws Exception {

        // Solicitamos el token al backend.
        MvcResult resultado = mockMvc.perform(
                get("/api/auth/csrf"))

                .andExpect(status().isOk())
                .andReturn();

        // Recuperamos la sesión creada por Spring.
        MockHttpSession sesion = (MockHttpSession)
                resultado.getRequest().getSession(false);

        assertNotNull(sesion);

        // Recuperamos el JSON de la respuesta.
        String respuesta =
                resultado.getResponse().getContentAsString();

        // Extraemos el token y el nombre de la cabecera.
        String token = JsonPath.read(respuesta, "$.token");

        String cabecera = JsonPath.read(
                respuesta, "$.headerName");

        // Enviamos el ejercicio utilizando la misma
        // sesión y el token obtenido anteriormente.
        mockMvc.perform(post("/api/ejercicios/prueba")

                .session(sesion)
                .header(cabecera, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ejercicioJson))

                // Spring debe aceptar la petición.
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.titulo")
                        .value("Recepcion en parejas"));
    }

    // PRUEBA 3: Intentar utilizar el token desde otra sesión.
    @Test
    @WithMockUser(username = "entrenador@prueba.com")
    public void tokenDeOtraSesion() throws Exception {

        // Solicitamos un token válido.
        MvcResult resultado = mockMvc.perform(
                get("/api/auth/csrf"))

                .andExpect(status().isOk())
                .andReturn();

        String respuesta =
                resultado.getResponse().getContentAsString();

        String token = JsonPath.read(respuesta, "$.token");

        String cabecera = JsonPath.read(
                respuesta, "$.headerName");

        // Creamos una sesión diferente.
        MockHttpSession otraSesion = new MockHttpSession();

        // Intentamos utilizar el token en esa sesión.
        mockMvc.perform(post("/api/ejercicios/prueba")

                .session(otraSesion)
                .header(cabecera, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ejercicioJson))

                // El token no pertenece a esta sesión.
                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));
    }
}
