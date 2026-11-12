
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
                password
        );
    }

    // PRUEBA 1: Contrasena de exactamente 72 bytes.
    @Test
    public void passwordDe72Bytes() {

        // Cada letra ocupa un byte.
        String password = "a".repeat(72);

        RegistroEntrenadorDTO registro =
                crearRegistro(password);

        // La contrasena debe ser valida.
        assertTrue(validator.validate(registro).isEmpty());
    }

    // PRUEBA 2: Contrasena con caracteres multibyte.
    @Test
    public void passwordMultibyteValido() {

        // Cada letra ñ ocupa dos bytes en UTF-8.
        // 36 letras equivalen a 72 bytes.
        String password = "ñ".repeat(36);

        RegistroEntrenadorDTO registro =
                crearRegistro(password);

        assertTrue(validator.validate(registro).isEmpty());
    }

    // PRUEBA 3: Contrasena de exactamente 73 bytes.
    @Test
    public void passwordDe73Bytes() {

        // 36 letras ñ son 72 bytes.
        // Al anadir una letra a, obtenemos 73 bytes.
        String password = "ñ".repeat(36) + "a";

        RegistroEntrenadorDTO registro =
                crearRegistro(password);

        // Comprobamos que existe un error en password.
        assertTrue(
            validator.validateProperty(registro, "password")
                    .stream()
                    .anyMatch(error ->
                        error.getConstraintDescriptor()
                            .getAnnotation()
                            .annotationType()
                            .equals(PasswordBCrypt.class))
        );
    }

    // PRUEBA 4: Menos de 72 caracteres,
    // pero mas de 72 bytes.
    @Test
    public void passwordMultibyteInvalido() {

        // 40 caracteres, pero 80 bytes.
        String password = "ñ".repeat(40);

        RegistroEntrenadorDTO registro =
                crearRegistro(password);

        // Comprobamos que nuestra anotacion
        // personalizada detecta el error.
        assertTrue(
            validator.validateProperty(registro, "password")
                    .stream()
                    .anyMatch(error ->
                        error.getConstraintDescriptor()
                            .getAnnotation()
                            .annotationType()
                            .equals(PasswordBCrypt.class))
        );
    }
}
