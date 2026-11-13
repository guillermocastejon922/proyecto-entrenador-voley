package com.volleycoach.seguridad;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AutenticacionTest {

    @Autowired
    private MockMvc mockMvc;

    // Credenciales ficticias, exclusivamente para las pruebas.
    private static final String EMAIL = "entrenador@prueba.com";
    private static final String PASSWORD = "VolleyCoach123";

    // Sustituimos temporalmente el servicio de usuarios
    // de SecurityConfig durante estas pruebas.
    @TestBean(
        name = "userDetailsService",
        methodName = "crearUsuariosPrueba",
        enforceOverride = true
    )
    private UserDetailsService usuarios;

    // Creamos un servicio de usuarios exclusivo para JUnit.
    static UserDetailsService crearUsuariosPrueba() {

        // Generamos el hash de la contraseña ficticia.
        String hash = new BCryptPasswordEncoder()
                .encode(PASSWORD);

        return email -> {

            // Comprobamos que el entrenador existe.
            if (!EMAIL.equals(email)) {

                throw new UsernameNotFoundException(
                        "Entrenador no encontrado");
            }

            // Devolvemos un entrenador nuevo en cada consulta.
            return new EntrenadorPrincipal(
                    1,
                    "Entrenador de prueba",
                    EMAIL,
                    hash
            );
        };
    }

    // PRUEBA 1: Consultar el usuario sin iniciar sesión.
    @Test
    public void consultarUsuarioSinSesion() throws Exception {

        mockMvc.perform(get("/api/auth/me"))

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.codigo")
                        .value("NO_AUTENTICADO"));
    }

    // PRUEBA 2: Intentar iniciar sesión con contraseña incorrecta.
    @Test
    public void loginIncorrecto() throws Exception {

        mockMvc.perform(post("/api/auth/login")

                .with(csrf())

                .contentType(
                    MediaType.APPLICATION_FORM_URLENCODED)

                .param("email", EMAIL)
                .param("password", "Incorrecta123"))

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.codigo")
                        .value("CREDENCIALES_INVALIDAS"));
    }

    // PRUEBA 3: Intentar iniciar sesión sin token CSRF.
    @Test
    public void loginSinCsrf() throws Exception {

        mockMvc.perform(post("/api/auth/login")

                .contentType(
                    MediaType.APPLICATION_FORM_URLENCODED)

                .param("email", EMAIL)
                .param("password", PASSWORD))

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));
    }

    // PRUEBA 4: Comprobar el recorrido completo.
    @Test
    public void flujoCompletoAutenticacion() throws Exception {

        // PASO A: Solicitamos el token CSRF inicial.
        MvcResult resultadoCsrf = mockMvc.perform(
                get("/api/auth/csrf"))

                .andExpect(status().isOk())
                .andReturn();

        // Recuperamos la sesión creada por Spring.
        MockHttpSession sesion = (MockHttpSession)
                resultadoCsrf.getRequest().getSession(false);

        assertNotNull(sesion);

        // Extraemos el token y el nombre de su cabecera.
        String respuestaCsrf = resultadoCsrf
                .getResponse().getContentAsString();

        String token = JsonPath.read(
                respuestaCsrf, "$.token");

        String cabecera = JsonPath.read(
                respuestaCsrf, "$.headerName");

        // PASO B: Iniciamos sesión con credenciales correctas.
        MvcResult resultadoLogin = mockMvc.perform(
                post("/api/auth/login")

                .session(sesion)
                .header(cabecera, token)

                .contentType(
                    MediaType.APPLICATION_FORM_URLENCODED)

                .param("email", EMAIL)
                .param("password", PASSWORD))

                .andExpect(status().isOk())

                // Comprobamos los datos públicos.
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Entrenador de prueba"))
                .andExpect(jsonPath("$.email").value(EMAIL))

                // No debemos recibir ninguna contraseña.
                .andExpect(jsonPath("$.password")
                        .doesNotExist())
                .andExpect(jsonPath("$.passwordHash")
                        .doesNotExist())

                .andReturn();

        // Recuperamos la sesión después de autenticarnos.
        sesion = (MockHttpSession)
                resultadoLogin.getRequest().getSession(false);

        assertNotNull(sesion);

        // PASO C: Consultamos el entrenador autenticado.
        // No volvemos a enviar el correo ni la contraseña.
        mockMvc.perform(get("/api/auth/me")

                .session(sesion))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password")
                        .doesNotExist())
                .andExpect(jsonPath("$.passwordHash")
                        .doesNotExist());

        // PASO D: Obtenemos un nuevo token CSRF.
        // Spring elimina el anterior después del login.
        MvcResult nuevoCsrf = mockMvc.perform(
                get("/api/auth/csrf")

                .session(sesion))

                .andExpect(status().isOk())
                .andReturn();

        String nuevaRespuesta = nuevoCsrf
                .getResponse().getContentAsString();

        token = JsonPath.read(nuevaRespuesta, "$.token");

        cabecera = JsonPath.read(
                nuevaRespuesta, "$.headerName");

        // PASO E: Cerramos la sesión.
        mockMvc.perform(post("/api/auth/logout")

                .session(sesion)
                .header(cabecera, token))

                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        // Comprobamos que la sesión ha sido invalidada.
        assertTrue(sesion.isInvalid());

        // PASO F: Ya no podemos consultar el usuario.
        mockMvc.perform(get("/api/auth/me"))

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.codigo")
                        .value("NO_AUTENTICADO"));
    }
}
