
package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.dao.EntrenadorDAO;
import com.volleycoach.modelo.dao.AccesoDatosException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class LoginEntrenadorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Simulamos únicamente el acceso a MySQL.
    @MockitoBean
    private EntrenadorDAO entrenadorDAO;

    private Entrenador entrenador;

    // Preparamos un entrenador antes de cada prueba.
    @BeforeEach
    public void prepararEntrenador() {

        entrenador = new Entrenador();

        entrenador.setId(76);
        entrenador.setNombre("Entrenador de prueba");
        entrenador.setEmail("prueba@volleycoach.com");

        // Generamos un hash BCrypt real.
        entrenador.setPasswordHash(
                passwordEncoder.encode("VolleyCoach123"));

        when(entrenadorDAO.buscarPorEmail(
                "prueba@volleycoach.com"))
                .thenReturn(entrenador);
    }

    // PRUEBA 1: Login correcto.
    @Test
    public void loginCorrecto() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "prueba@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(76))
                .andExpect(jsonPath("$.nombre")
                        .value("Entrenador de prueba"))
                .andExpect(jsonPath("$.email")
                        .value("prueba@volleycoach.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    // PRUEBA 2: Normalización del correo.
    @Test
    public void normalizarEmail() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", " PRUEBA@VOLLEYCOACH.COM ")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isOk());

        verify(entrenadorDAO)
                .buscarPorEmail("prueba@volleycoach.com");
    }

    // PRUEBA 3: Contraseña incorrecta.
    @Test
    public void contrasenaIncorrecta() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "prueba@volleycoach.com")
                .param("password", "Incorrecta123"))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo")
                        .value("CREDENCIALES_INVALIDAS"));
    }

    // PRUEBA 4: Entrenador inexistente.
    @Test
    public void entrenadorInexistente() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "inexistente@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo")
                        .value("CREDENCIALES_INVALIDAS"));
    }

    // PRUEBA 5: Login sin token CSRF.
    @Test
    public void loginSinCsrf() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .param("email", "prueba@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));

        verifyNoInteractions(entrenadorDAO);
    }

    // PRUEBA 6: Error de conexión con MySQL.
    @Test
    public void errorBaseDatos() throws Exception {

        when(entrenadorDAO.buscarPorEmail(
                "prueba@volleycoach.com"))
                .thenThrow(new AccesoDatosException(
                        "Error de conexión",
                        new RuntimeException()));

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "prueba@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo")
                        .value("ERROR_INTERNO"));
    }

    // PRUEBA 7: La sesión permanece autenticada.
    @Test
    public void sesionAutenticada() throws Exception {

        // Iniciamos sesión y recuperamos la sesión resultante.
        MockHttpSession sesion = (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "prueba@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);

        // Consultamos los datos del entrenador autenticado.
        mockMvc.perform(get("/api/auth/me")
                .session(sesion))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(76))
                .andExpect(jsonPath("$.email")
                        .value("prueba@volleycoach.com"));
    }

    // PRUEBA 8: Cerrar sesión e impedir el acceso posterior.
    @Test
    public void logoutCorrecto() throws Exception {

        // Iniciamos sesión con un entrenador válido.
        MockHttpSession sesion = (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "prueba@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);

        // Cerramos la sesión del entrenador.
        mockMvc.perform(post("/api/auth/logout")
                .session(sesion)
                .with(csrf()))

                .andExpect(status().isNoContent());

        // Comprobamos que la sesión ha sido invalidada.
        org.junit.jupiter.api.Assertions.assertTrue(
                sesion.isInvalid());

        // Intentamos acceder sin una sesión válida.
        mockMvc.perform(get("/api/auth/me"))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo")
                        .value("NO_AUTENTICADO"));
    }

    // PRUEBA 9: No permitir cerrar sesión sin token CSRF.
    @Test
    public void logoutSinCsrf() throws Exception {

        // Iniciamos sesión correctamente.
        MockHttpSession sesion = (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .param("email", "prueba@volleycoach.com")
                .param("password", "VolleyCoach123"))

                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);

        // Intentamos cerrar sesión sin token CSRF.
        mockMvc.perform(post("/api/auth/logout")
                .session(sesion))

                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));

        // Comprobamos que el entrenador sigue autenticado.
        mockMvc.perform(get("/api/auth/me")
                .session(sesion))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(76));
    }
}
