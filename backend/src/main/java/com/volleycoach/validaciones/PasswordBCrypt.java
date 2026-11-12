package com.volleycoach.validaciones;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

// Indicamos qué clase realizará la validación.
@Constraint(validatedBy = PasswordBCryptValidator.class)

// Permitimos utilizar la anotación sobre atributos.
@Target(ElementType.FIELD)

// La anotación estará disponible durante la ejecución.
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordBCrypt {

    // Mensaje que se devolverá si la contraseña
    // supera el límite de BCrypt.
    String message() default
            "La contrasena no puede superar los 72 bytes.";

    // Elementos requeridos por Jakarta Validation.
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
