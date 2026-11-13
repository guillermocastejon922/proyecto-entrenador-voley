package com.volleycoach.dto;

import com.volleycoach.validaciones.PasswordBCrypt;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public class RegistroEntrenadorDTO {

    // Nombre del entrenador.
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 150, message = "El nombre es demasiado largo.")
    private String nombre;

    // Correo electrónico utilizado para iniciar sesión.
    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo electronico no es valido.")
    @Size(max = 254, message = "El correo es demasiado largo.")
    private String email;

    // Contraseña original recibida desde React.
    @NotBlank(message = "La contrasena es obligatoria.")

    // La contraseña debe tener al menos 9 caracteres.
    @Size(min = 9, max = 72, message = "La contrasena debe tener entre 9 y 72 caracteres.")

    // Comprobamos que contiene al menos una mayúscula,
    // una minúscula y un número.
    // Los caracteres especiales están permitidos,
    // pero no son obligatorios.
    @Pattern(regexp = "(?s)^(?=.*\\p{Lu})(?=.*\\p{Ll})(?=.*[0-9]).*$", message = "La contrasena debe incluir una mayuscula, una minuscula y un numero.")

    // Validación personalizada que comprueba
    // el límite de 72 bytes en UTF-8 de BCrypt.
    @PasswordBCrypt
    private String password;

    // Constructor vacío.
    public RegistroEntrenadorDTO() {
    }

    // Constructor con todos los campos.
    public RegistroEntrenadorDTO(
            String nombre,
            String email,
            String password) {

        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }

    // GETTERS Y SETTERS

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}