package com.volleycoach.seguridad;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class EntrenadorPrincipal extends User {

    // Datos que identifican al entrenador.
    private final int id;
    private final String nombre;

    // Constructor que utilizaremos al recuperar
    // un entrenador desde la base de datos.
    public EntrenadorPrincipal(
            int id,
            String nombre,
            String email,
            String passwordHash) {

        // Spring utilizará el correo como nombre de usuario
        // y el hash para comprobar la contraseña.
        super(email, passwordHash,
                List.of(new SimpleGrantedAuthority(
                        "ROLE_ENTRENADOR")));

        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return getUsername();
    }

    // Devolvemos únicamente los datos que React
    // necesita conocer del entrenador autenticado.
    public Map<String, Object> datosPublicos() {

        return Map.of(
                "id", id,
                "nombre", nombre,
                "email", getEmail()
        );
    }
}

