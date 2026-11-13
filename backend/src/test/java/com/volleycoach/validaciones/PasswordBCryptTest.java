
package com.volleycoach.validaciones;

import com.volleycoach.dto.RegistroEntrenadorDTO;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordBCryptTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    // Preparamos el validador antes de las pruebas.
    @BeforeAll
    public static void prepararValidador() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // Liberamos los recursos al finalizar.
    @AfterAll
    public static void cerrarValidador() {

        factory.close();
    }

    // Metodo auxiliar para crear un registro
    // con la contrasena que queremos comprobar.
    private RegistroEntrenadorDTO crearRegistro(String password) {

        return new RegistroEntrenadorDTO(
                "Entrenador de prueba",
                "entrenador@ejemplo.com",
                password);
    }

    // PRUEBA 1: Contraseña de exactamente 72 bytes.
    @Test
    public void passwordDe72Bytes() {

        // 3 bytes iniciales + 69 bytes = 72 bytes.
        String password = "Aa1" + "a".repeat(69);

        RegistroEntrenadorDTO registro = crearRegistro(password);

        assertTrue(validator.validate(registro).isEmpty());
    }

    // PRUEBA 2: Contraseña multibyte válida.
    @Test
    public void passwordMultibyteValido() {

        // 4 bytes iniciales + 34 letras ñ (68 bytes).
        // Total: 72 bytes.
        String password = "Aa12" + "ñ".repeat(34);

        RegistroEntrenadorDTO registro = crearRegistro(password);

        assertTrue(validator.validate(registro).isEmpty());
    }

    // PRUEBA 3: Contraseña de exactamente 73 bytes.
    @Test
    public void passwordDe73Bytes() {

        // 3 bytes iniciales + 35 letras ñ (70 bytes).
        // Total: 73 bytes.
        String password = "Aa1" + "ñ".repeat(35);

        RegistroEntrenadorDTO registro = crearRegistro(password);

        assertTrue(
                validator.validateProperty(registro, "password")
                        .stream()
                        .anyMatch(error -> error.getConstraintDescriptor()
                                .getAnnotation()
                                .annotationType()
                                .equals(PasswordBCrypt.class)));
    }

    // PRUEBA 4: Menos de 72 caracteres,
    // pero más de 72 bytes.
    @Test
    public void passwordMultibyteInvalido() {

        // 42 caracteres, pero 80 bytes.
        String password = "Aa12" + "ñ".repeat(38);

        RegistroEntrenadorDTO registro = crearRegistro(password);

        assertTrue(
                validator.validateProperty(registro, "password")
                        .stream()
                        .anyMatch(error -> error.getConstraintDescriptor()
                                .getAnnotation()
                                .annotationType()
                                .equals(PasswordBCrypt.class)));
    }
}
