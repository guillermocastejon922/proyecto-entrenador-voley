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
                "VolleyCoach123");
    }

    // Método auxiliar para comprobar si un campo
    // concreto contiene algún error de validación.
    private boolean contieneError(
            RegistroEntrenadorDTO registro,
            String campo) {

        Set<ConstraintViolation<RegistroEntrenadorDTO>> errores = validator.validate(registro);

        // Recorremos todos los errores encontrados.
        for (ConstraintViolation<RegistroEntrenadorDTO> error : errores) {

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

    // Comprobamos que una contraseña de 8 caracteres no es válida,
    // aunque cumpla los requisitos de mayúsculas, minúsculas y números.
    @Test
    public void passwordDemasiadoCorto() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("Voley123");

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 9: Contraseña demasiado larga.
    @Test
    public void passwordDemasiadoLargo() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("a".repeat(73));

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 10: Contraseña sin mayúsculas.
    @Test
    public void passwordSinMayuscula() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("voleibol123");

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 11: Contraseña sin minúsculas.
    @Test
    public void passwordSinMinuscula() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("VOLEIBOL123");

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 12: Contraseña sin números.
    @Test
    public void passwordSinNumero() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("VolleyCoach");

        assertTrue(contieneError(registro, "password"));
    }

    // PRUEBA 13: Contraseña válida de exactamente 9 caracteres.
    @Test
    public void passwordLongitudMinimaValida() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("Volley123");

        assertTrue(validator.validate(registro).isEmpty());
    }

    // PRUEBA 14: Contraseña válida con caracteres especiales.
    @Test
    public void passwordConCaracteresEspeciales() {

        RegistroEntrenadorDTO registro = crearRegistroValido();

        registro.setPassword("VolleyCoach123!");

        assertTrue(validator.validate(registro).isEmpty());
    }
}
