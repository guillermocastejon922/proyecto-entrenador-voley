
package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.dao.EntrenadorDAO;
import com.volleycoach.modelo.dao.EmailDuplicadoException;
import com.volleycoach.modelo.dao.AccesoDatosException;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class RegistroEntrenadorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Simulamos el DAO para no modificar MySQL
    // durante estas pruebas del endpoint.
    @MockitoBean
    private EntrenadorDAO entrenadorDAO;

    // Datos válidos que reutilizaremos en las pruebas.
    private final String registroJson = """
            {
                "nombre": " Entrenador de prueba ",
                "email": "PRUEBA@volleycoach.com",
                "password": "VolleyCoach123"
            }
            """;

    // PRUEBA 1: Registro correcto, normalización y BCrypt.
    @Test
    public void registroCorrecto() throws Exception {

        // Simulamos el ID generado por MySQL.
        when(entrenadorDAO.guardar(any(Entrenador.class)))
                .thenAnswer(invocacion -> {

                    Entrenador entrenador = invocacion.getArgument(0);

                    entrenador.setId(1);

                    return entrenador;
                });

        mockMvc.perform(post("/api/auth/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(registroJson))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Entrenador de prueba"))
                .andExpect(jsonPath("$.email")
                        .value("prueba@volleycoach.com"))

                // Nunca devolvemos información privada.
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // Recuperamos el entrenador enviado al DAO.
        ArgumentCaptor<Entrenador> captor = ArgumentCaptor.forClass(Entrenador.class);

        verify(entrenadorDAO).guardar(captor.capture());

        Entrenador guardado = captor.getValue();

        // Comprobamos la normalización.
        assertEquals("prueba@volleycoach.com",
                guardado.getEmail());

        // Comprobamos que no se guarda la contraseña original.
        assertNotEquals("VolleyCoach123",
                guardado.getPasswordHash());

        // Verificamos que el hash corresponde a la contraseña.
        assertTrue(passwordEncoder.matches(
                "VolleyCoach123",
                guardado.getPasswordHash()));
    }

    // PRUEBA 2: Correo electrónico duplicado.
    @Test
    public void correoDuplicado() throws Exception {

        when(entrenadorDAO.guardar(any(Entrenador.class)))
                .thenThrow(new EmailDuplicadoException(
                        new RuntimeException("Correo duplicado")));

        mockMvc.perform(post("/api/auth/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(registroJson))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo")
                        .value("EMAIL_DUPLICADO"))
                .andExpect(jsonPath("$.errores.email").exists());
    }

    // PRUEBA 3: Datos de registro inválidos.
    @Test
    public void datosInvalidos() throws Exception {

        String jsonInvalido = """
                {
                    "nombre": "",
                    "email": "correo-incorrecto",
                    "password": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonInvalido))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.email").exists())
                .andExpect(jsonPath("$.errores.password").exists());

        // No debemos acceder al DAO con datos inválidos.
        verifyNoInteractions(entrenadorDAO);
    }

    // PRUEBA 4: Registro sin token CSRF.
    @Test
    public void registroSinCsrf() throws Exception {

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registroJson))

                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));

        verifyNoInteractions(entrenadorDAO);
    }

    // PRUEBA 5: Fallo de acceso a la base de datos.
    @Test
    public void errorBaseDatos() throws Exception {

        when(entrenadorDAO.guardar(any(Entrenador.class)))
                .thenThrow(new AccesoDatosException(
                        "Error interno de MySQL",
                        new RuntimeException()));

        mockMvc.perform(post("/api/auth/registro")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(registroJson))

                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo")
                        .value("ERROR_INTERNO"));
    }

    // PRUEBA 6: Registrarse no inicia sesión automáticamente.
    @Test
    public void registroNoIniciaSesion() throws Exception {

        // Simulamos el entrenador guardado en MySQL.
        when(entrenadorDAO.guardar(any(Entrenador.class)))
                .thenAnswer(invocacion -> {

                    Entrenador entrenador = invocacion.getArgument(0);

                    entrenador.setId(1);

                    return entrenador;
                });

        // Creamos una sesión sin autenticar.
        org.springframework.mock.web.MockHttpSession sesion = new org.springframework.mock.web.MockHttpSession();

        // Registramos al entrenador.
        mockMvc.perform(post("/api/auth/registro")
                .session(sesion)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(registroJson))

                .andExpect(status().isCreated());

        // Intentamos acceder a los datos del usuario
        // utilizando la misma sesión.
        mockMvc.perform(get("/api/auth/me")
                .session(sesion))

                // El entrenador todavía no ha iniciado sesión.
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo")
                        .value("NO_AUTENTICADO"));
    }

}
