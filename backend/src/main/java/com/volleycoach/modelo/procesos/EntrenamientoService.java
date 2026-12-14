package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.dao.EntrenamientoDAO;
import com.volleycoach.excepciones.DatosInvalidosException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class EntrenamientoService {

    private final EntrenamientoDAO entrenamientoDAO;
    private final EjercicioService ejercicioService;

    public EntrenamientoService(
            EntrenamientoDAO entrenamientoDAO,
            EjercicioService ejercicioService) {

        this.entrenamientoDAO = entrenamientoDAO;
        this.ejercicioService = ejercicioService;
    }

    // Lista los entrenamientos del entrenador autenticado.
    public ArrayList<Entrenamiento> listar(int entrenadorId) {

        return entrenamientoDAO.listarPorEntrenador(entrenadorId);
    }

    // Busca un entrenamiento propio.
    public Entrenamiento buscar(
            int entrenadorId, int entrenamientoId) {

        return entrenamientoDAO.buscarPorId(
                entrenadorId, entrenamientoId);
    }

    // Crea un entrenamiento nuevo.
    public Entrenamiento crear(
            int entrenadorId, Entrenamiento entrenamiento) {

        comprobarReglas(entrenamiento);

        // MySQL genera los identificadores.
        entrenamiento.setId(null);

        eliminarIdsEjercicios(entrenamiento);

        return entrenamientoDAO.guardar(
                entrenadorId, entrenamiento);
    }

    // Actualiza un entrenamiento existente.
    public boolean actualizar(
            int entrenadorId,
            int entrenamientoId,
            Entrenamiento entrenamiento) {

        comprobarReglas(entrenamiento);

        // Utilizamos el ID de la URL.
        entrenamiento.setId(entrenamientoId);

        eliminarIdsEjercicios(entrenamiento);

        return entrenamientoDAO.actualizar(
                entrenadorId, entrenamiento);
    }

    // Elimina un entrenamiento propio.
    public boolean eliminar(
            int entrenadorId, int entrenamientoId) {

        return entrenamientoDAO.eliminar(
                entrenadorId, entrenamientoId);
    }

    // Comprueba las reglas de negocio de todos los ejercicios.
    public Map<String, String> validarReglas(
            Entrenamiento entrenamiento) {

        Map<String, String> errores = new LinkedHashMap<>();

        for (int i = 0; i < entrenamiento.getEjercicios().size(); i++) {

            Ejercicio ejercicio = entrenamiento.getEjercicios().get(i);

            Map<String, String> erroresEjercicio = ejercicioService.validarReglas(ejercicio);

            for (Map.Entry<String, String> error : erroresEjercicio.entrySet()) {

                errores.put(
                        "ejercicios[" + i + "]." + error.getKey(),
                        error.getValue());
            }
        }

        return errores;
    }

    // Lanza una excepcion si existen errores.
    private void comprobarReglas(Entrenamiento entrenamiento) {

        Map<String, String> errores = validarReglas(entrenamiento);

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }
    }

    // Las copias reciben identificadores independientes.
    private void eliminarIdsEjercicios(
            Entrenamiento entrenamiento) {

        for (Ejercicio ejercicio : entrenamiento.getEjercicios()) {

            ejercicio.setId(null);
        }
    }
}