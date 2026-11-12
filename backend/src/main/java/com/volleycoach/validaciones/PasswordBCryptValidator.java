package com.volleycoach.validaciones;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordBCryptValidator
        implements ConstraintValidator<PasswordBCrypt, String> {

    @Override
    public boolean isValid(
            String password,
            ConstraintValidatorContext context) {

        // Los valores nulos serán comprobados
        // por la anotación @NotBlank.
        if (password == null) {
            return true;
        }

        // Convertimos la contraseña a bytes utilizando UTF-8.
        byte[] bytes = password.getBytes(StandardCharsets.UTF_8);

        // BCrypt admite un máximo de 72 bytes.
        return bytes.length <= 72;
    }
}
