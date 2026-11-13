
package com.volleycoach.configuracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {

    // Permite simular peticiones HTTP.
    @Autowired
    private MockMvc mockMvc;

    // Utilizamos el BCrypt configurado en SecurityConfig.
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Ejercicio válido que utilizaremos en las pruebas.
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

    // PRUEBA 1: Un usuario sin autenticar no puede acceder.
    @Test
    public void usuarioNoAutenticado() throws Exception {

        mockMvc.perform(post("/api/ejercicios/prueba")

                // Enviamos CSRF válido para comprobar
                // únicamente la falta de autenticación.
                .with(csrf())

                .contentType(MediaType.APPLICATION_JSON)
                .content(ejercicioJson))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo")
                        .value("NO_AUTENTICADO"));
    }

    // PRUEBA 2: Usuario autenticado sin token CSRF.
    @Test
    @WithMockUser(username = "entrenador@prueba.com")
    public void peticionSinCsrf() throws Exception {

        // No añadimos .with(csrf()).
        mockMvc.perform(post("/api/ejercicios/prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ejercicioJson))

                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));
    }

    // PRUEBA 3: Usuario autenticado con CSRF incorrecto.
    @Test
    @WithMockUser(username = "entrenador@prueba.com")
    public void peticionConCsrfIncorrecto() throws Exception {

        mockMvc.perform(post("/api/ejercicios/prueba")

                // Generamos intencionadamente un token inválido.
                .with(csrf().useInvalidToken())

                .contentType(MediaType.APPLICATION_JSON)
                .content(ejercicioJson))

                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo")
                        .value("ACCESO_DENEGADO"));
    }

    // PRUEBA 4: BCrypt genera y verifica hashes.
    @Test
    public void protegerContrasena() {

        // Contraseña ficticia, solo para esta prueba.
        String contrasena = "VolleyCoach123";

        // Generamos el hash de la contraseña.
        String hash = passwordEncoder.encode(contrasena);

        // El hash no debe ser igual a la contraseña original.
        assertNotEquals(contrasena, hash);

        // Comprobamos que BCrypt reconoce la contraseña.
        assertTrue(passwordEncoder.matches(contrasena, hash));
    }

    // PRUEBA 5: BCrypt rechaza contraseñas incorrectas.
    @Test
    public void contrasenaIncorrecta() {

        String contrasena = "VolleyCoach123";

        // Generamos el hash de la contraseña correcta.
        String hash = passwordEncoder.encode(contrasena);

        // Intentamos verificar una contraseña diferente.
        assertFalse(
            passwordEncoder.matches("Incorrecta123", hash)
        );
    }
}

