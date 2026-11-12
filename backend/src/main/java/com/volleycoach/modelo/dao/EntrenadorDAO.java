package main.java.com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Entrenador;

public interface EntrenadorDAO {

    /** Devuelve null si no existe. No normaliza el email. */
    Entrenador buscarPorEmail(String email);

    /** Devuelve null si no existe. */
    Entrenador buscarPorId(int id);

    /** Guarda el hash recibido del servicio y asigna el ID generado. */
    Entrenador guardar(Entrenador entrenador);
}
