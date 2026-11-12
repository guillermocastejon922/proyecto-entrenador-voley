
package com.volleycoach.dto;

import com.volleycoach.validaciones.PasswordBCrypt;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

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
    @Size(
        min = 8,
        max = 72,
        message = "La contrasena debe tener entre 8 y 72 caracteres."
    )

    // Nuestra nueva validación personalizada.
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
