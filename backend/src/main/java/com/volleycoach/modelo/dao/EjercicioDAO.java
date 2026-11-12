package main.java.com.volleycoach.modelo.dao;

import main.java.com.volleycoach.modelo.beans.Ejercicio;
import java.util.ArrayList;

/** El servicio obtiene entrenadorId de la sesión, nunca del JSON del cliente. */
public interface EjercicioDAO {

    ArrayList<Ejercicio> listarPorEntrenador(int entrenadorId);

    /** Devuelve null si no existe o pertenece a otra cuenta. */
    Ejercicio buscarPorId(int entrenadorId, int ejercicioId);

    /** Asigna el ID al bean únicamente después del commit. */
    Ejercicio guardar(int entrenadorId, Ejercicio ejercicio);

    /** Devuelve true también cuando los datos no han cambiado. */
    boolean actualizar(int entrenadorId, Ejercicio ejercicio);

    /** Devuelve false si no existe o pertenece a otra cuenta. */
    boolean eliminar(int entrenadorId, int ejercicioId);
}
