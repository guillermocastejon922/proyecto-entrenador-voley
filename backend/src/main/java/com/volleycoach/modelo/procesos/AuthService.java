package com.volleycoach.modelo.procesos;

import java.util.Locale;

import com.volleycoach.dto.RegistroEntrenadorDTO;
import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.dao.EntrenadorDAO;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    // DAO que permite acceder a los entrenadores de MySQL.
    private final EntrenadorDAO entrenadorDAO;

    // Componente encargado de generar el hash de la contraseña.
    private final PasswordEncoder passwordEncoder;

    // Spring proporcionará las dependencias necesarias.
    public AuthService(
            EntrenadorDAO entrenadorDAO,
            PasswordEncoder passwordEncoder) {

        this.entrenadorDAO = entrenadorDAO;
        this.passwordEncoder = passwordEncoder;
    }

    // Registra un nuevo entrenador en la base de datos.
    public Entrenador registrar(RegistroEntrenadorDTO datos) {

        Entrenador entrenador = new Entrenador();

        // Eliminamos los espacios innecesarios del nombre.
        entrenador.setNombre(datos.getNombre().trim());

        // Normalizamos el correo para evitar inconsistencias.
        entrenador.setEmail(
                datos.getEmail().trim().toLowerCase(Locale.ROOT));

        // Generamos el hash BCrypt.
        // Nunca guardamos la contraseña original.
        entrenador.setPasswordHash(
                passwordEncoder.encode(datos.getPassword()));

        // Guardamos el entrenador mediante el DAO.
        // El DAO asignará el ID generado por MySQL.
        return entrenadorDAO.guardar(entrenador);
    }
}
