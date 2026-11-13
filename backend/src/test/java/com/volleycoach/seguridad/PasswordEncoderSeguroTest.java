
package com.volleycoach.seguridad;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PasswordEncoderSeguroTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MockMvc mockMvc;

    // Credenciales ficticias para las pruebas.
    private static final String EMAIL = "entrenador@prueba.com";

    // Contrasena de exactamente 72 bytes.
    private static final String PASSWORD = "a".repeat(72);

    // Sustituimos el servicio de usuarios
    // exclusivamente durante estas pruebas.
    @TestBean(
        name = "userDetailsService",
        methodName = "crearUsuariosPrueba",
        enforceOverride = true
    )
    private UserDetailsService usuarios;

    static UserDetailsService crearUsuariosPrueba() {

        // Generamos el hash de la contrasena valida.
        String hash = new BCryptPasswordEncoder()
                .encode(PASSWORD);

        return email -> {

            if (!EMAIL.equals(email)) {

                throw new UsernameNotFoundException(
                        "Entrenador no encontrado");
            }

            return new EntrenadorPrincipal(
                    1,
                    "Entrenador de prueba",
                    EMAIL,
                    hash
            );
        };
    }

    // PRUEBA 1: Permitir una contrasena de 72 bytes.
    @Test
    public void passwordValido() {

        // 36 letras ñ equivalen a 72 bytes.
        String password = "ñ".repeat(36);

        String hash = passwordEncoder.encode(password);

        // Comprobamos que podemos generar y verificar el hash.
        assertNotEquals(password, hash);

        assertTrue(
            passwordEncoder.matches(password, hash)
        );
    }

    // PRUEBA 2: Impedir generar un hash con mas de 72 bytes.
    @Test
    public void passwordDemasiadoLargo() {

        // 40 letras ñ equivalen a 80 bytes.
        String password = "ñ".repeat(40);

        // Nuestro encoder debe lanzar una excepcion.
        assertThrows(
            IllegalArgumentException.class,
            () -> passwordEncoder.encode(password)
        );
    }

    // PRUEBA 3: Login con una contrasena valida de 72 bytes.
    @Test
    public void loginPasswordValido() throws Exception {

        mockMvc.perform(post("/api/auth/login")

                .with(csrf())

                .contentType(
                    MediaType.APPLICATION_FORM_URLENCODED)

                .param("email", EMAIL)
                .param("password", PASSWORD))

                // El inicio de sesion debe funcionar.
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.email")
                        .value(EMAIL));
    }

    // PRUEBA 4: Rechazar una contrasena de 73 bytes.
    @Test
    public void loginPasswordDemasiadoLargo() throws Exception {

        // Usamos la contrasena correcta y añadimos
        // un caracter al final.
        String passwordIncorrecto = PASSWORD + "b";

        mockMvc.perform(post("/api/auth/login")

                .with(csrf())

                .contentType(
                    MediaType.APPLICATION_FORM_URLENCODED)

                .param("email", EMAIL)
                .param("password", passwordIncorrecto))

                // No debe permitir iniciar sesion.
                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.codigo")
                        .value("CREDENCIALES_INVALIDAS"));
    }
}
