
package com.volleycoach.seguridad;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordEncoderSeguro implements PasswordEncoder {

    // Utilizamos el BCrypt original de Spring Security.
    private final BCryptPasswordEncoder bcrypt =
            new BCryptPasswordEncoder();

    // Comprobamos el limite de 72 bytes.
    private boolean longitudValida(CharSequence password) {

        if (password == null) {
            return false;
        }

        return password.toString()
                .getBytes(StandardCharsets.UTF_8)
                .length <= 72;
    }

    // Generamos el hash durante el registro.
    @Override
    public String encode(CharSequence password) {

        if (!longitudValida(password)) {

            throw new IllegalArgumentException(
                    "La contrasena no puede superar los 72 bytes."
            );
        }

        return bcrypt.encode(password);
    }

    // Comprobamos la contrasena durante el login.
    @Override
    public boolean matches(
            CharSequence password,
            String hash) {

        // Rechazamos contrasenas demasiado largas.
        if (!longitudValida(password)) {
            return false;
        }

        // BCrypt realiza la comprobacion habitual.
        return bcrypt.matches(password, hash);
    }

    // Permite comprobar si un hash necesita actualizarse.
    @Override
    public boolean upgradeEncoding(String hash) {

        return bcrypt.upgradeEncoding(hash);
    }
}
