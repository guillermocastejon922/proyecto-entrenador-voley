package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Entrenamiento;
import java.util.ArrayList;

public interface EntrenamientoDAO {

    // Recupera los entrenamientos propios del entrenador.
    ArrayList<Entrenamiento> listarPorEntrenador(
            int entrenadorId);

    // Busca un entrenamiento propio por su ID.
    Entrenamiento buscarPorId(
            int entrenadorId, int id);

    // Guarda un entrenamiento y devuelve los datos creados.
    Entrenamiento guardar(
            int entrenadorId, Entrenamiento entrenamiento);

    // Actualiza un entrenamiento existente.
    boolean actualizar(
            int entrenadorId, Entrenamiento entrenamiento);

    // Elimina un entrenamiento propio.
    boolean eliminar(
            int entrenadorId, int id);
}