package com.volleycoach.dto;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RegistroEntrenadorDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    // Preparamos el validador antes de ejecutar las pruebas.
    @BeforeAll
    public static void prepararValidador() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // Liberamos los recursos al terminar las pruebas.
    @AfterAll
    public static void cerrarValidador() {

        factory.close();
    }

    // Método auxiliar para crear un registro válido.
    private RegistroEntrenadorDTO crearRegistroValido() {

        return new RegistroEntrenadorDTO(
                "Entrenador de prueba",
                "entrenador@ejemplo.com",
                "VolleyCoach123"
        );
    }

    // Método auxiliar para comprobar si un campo
    // concreto contiene algún error de validación.
    private boolean contieneError(
            RegistroEntrenadorDTO registro,
            String campo) {

        Set<ConstraintViolation<RegistroEntrenadorDTO>> errores =
                validator.validate(registro);

        // Recorremos todos los errores encontrados.
        for (ConstraintViolation<RegistroEntrenadorDTO> error
                : errores) {

            if (error.getPropertyPath().toString().equals(campo)) {
                return true;
            }
        }

        return false;
    }

    // PRUEBA 1: Registro completamente válido.
    @Test
    public void registroValido() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        assertTrue(validator.validate(registro).isEmpty());
    }

    // PRUEBA 2: Nombre vacío.
    @Test
    public void nombreVacio() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setNombre("");

        assertTrue(contieneError(registro, "nombre"));
    }

    // PRUEBA 3: Nombre demasiado largo.
    @Test
    public void nombreDemasiadoLargo() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        // Generamos un nombre de 151 caracteres.
        registro.setNombre("a".repeat(151));

        assertTrue(contieneError(registro, "nombre"));
    }

    // PRUEBA 4: Correo electrónico vacío.
    @Test
    public void emailVacio() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setEmail("");

        assertTrue(contieneError(registro, "email"));
    }

    // PRUEBA 5: Correo electrónico incorrecto.
    @Test
    public void emailIncorrecto() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setEmail("correo-sin-arroba");

        assertTrue(contieneError(registro, "email"));
    }

    // PRUEBA 6: Correo electrónico demasiado largo.
    @Test
    public void emailDemasiadoLargo() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setEmail("a".repeat(255) + "@ejemplo.com");

        assertTrue(contieneError(registro, "email"));
    }

    // PRUEBA 7: Contraseña vacía.
    @Test
    public void passwordVacio() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("");

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 8: Contraseña demasiado corta.
    @Test
    public void passwordDemasiadoCorto() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("1234567");

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 9: Contraseña demasiado larga.
    @Test
    public void passwordDemasiadoLargo() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("a".repeat(73));

        assertTrue(contieneError(registro, "password"));
    }
}
