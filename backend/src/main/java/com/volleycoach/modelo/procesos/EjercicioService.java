package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.volleycoach.modelo.dao.EjercicioDAO;
import com.volleycoach.excepciones.DatosInvalidosException;

import java.util.ArrayList;
import org.springframework.stereotype.Service;

@Service
public class EjercicioService {

    // DAO que permite consultar y guardar ejercicios en MySQL.
    private final EjercicioDAO ejercicioDAO;
    private final MaterialService materialService;

    // Spring inyecta el DAO registrado en PersistenciaConfig.
    public EjercicioService(
            EjercicioDAO ejercicioDAO,
            MaterialService materialService) {

        this.ejercicioDAO = ejercicioDAO;
        this.materialService = materialService;
    }

    // Recuperamos únicamente los ejercicios del entrenador indicado.
    // El controlador obtendrá este ID de la sesión autenticada.
    public ArrayList<Ejercicio> listar(int entrenadorId) {
        return ejercicioDAO.listarPorEntrenador(entrenadorId);
    }

    // Guardamos un ejercicio asociado al entrenador autenticado.
    // Las validaciones básicas se aplicarán con @Valid en el controlador.
    public Ejercicio crear(int entrenadorId, Ejercicio ejercicio) {

        // Aplicamos también las reglas de negocio existentes.
        Map<String, String> errores = validarReglas(ejercicio);

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }

        // El identificador lo genera MySQL.
        // Ignoramos cualquier ID enviado por el cliente.
        ejercicio.setId(null);

        return ejercicioDAO.guardar(entrenadorId, ejercicio);
    }

    // Busca el ejercicio únicamente entre los del entrenador autenticado.
    // Devuelve null si no existe o pertenece a otra persona.
    public Ejercicio buscar(int entrenadorId, int ejercicioId) {
        return ejercicioDAO.buscarPorId(entrenadorId, ejercicioId);
    }

    // Actualiza un ejercicio del entrenador autenticado.
    // Devuelve false si no existe o pertenece a otra persona.
    public boolean actualizar(
            int entrenadorId, int ejercicioId, Ejercicio ejercicio) {

        // Comprobamos las mismas reglas que al crear.
        Map<String, String> errores = validarReglas(ejercicio);

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }

        // La URL determina qué ejercicio se modifica.
        // Ignoramos el ID que pudiera venir en el JSON.
        ejercicio.setId(ejercicioId);

        // El DAO comprueba conjuntamente el ID y el propietario.
        return ejercicioDAO.actualizar(entrenadorId, ejercicio);
    }

    // Elimina únicamente si el ejercicio pertenece al entrenador.
    public boolean eliminar(int entrenadorId, int ejercicioId) {
        return ejercicioDAO.eliminar(entrenadorId, ejercicioId);
    }

    // Comprueba las reglas de negocio del ejercicio.
    // Devuelve un mapa vacío si todo es correcto.
    public Map<String, String> validarReglas(Ejercicio ejercicio) {

        // Guardamos el campo y el mensaje de cada error.
        Map<String, String> errores = new LinkedHashMap<>();

        // REGLA 1: El máximo no puede ser menor que el mínimo.
        if (ejercicio.getJugadoresMaximos() != null) {

            if (ejercicio.getJugadoresMaximos() < ejercicio.getJugadoresMinimos()) {

                errores.put(
                        "jugadoresMaximos",
                        "El máximo de jugadores debe ser mayor o igual que el mínimo.");
            }
        }

        // REGLA 2: No puede haber objetivos repetidos.
        Set<String> objetivosEncontrados = new HashSet<>();

        if (ejercicio.getObjetivos() != null) {

            for (int i = 0; i < ejercicio.getObjetivos().size(); i++) {

                String objetivo = ejercicio.getObjetivos().get(i);

                // Las validaciones básicas se encargan de los null.
                if (objetivo != null) {

                    if (!objetivosEncontrados.add(objetivo)) {

                        errores.put(
                                "objetivos[" + i + "]",
                                "No puedes repetir el mismo objetivo.");
                    }
                }
            }
        }

        // REGLA 3: No puede haber materiales repetidos.
        Set<String> materialesEncontrados = new HashSet<>();

        if (ejercicio.getMaterial() != null) {

            for (int i = 0; i < ejercicio.getMaterial().size(); i++) {

                MaterialEjercicio material = ejercicio.getMaterial().get(i);

                if (material != null && material.getNombre() != null) {

                    // Comprobamos que pertenece al catálogo oficial.
                    if (!materialService.existe(material.getNombre())) {

                        errores.put(
                                "material[" + i + "].nombre",
                                "El material no pertenece al catálogo oficial.");

                        continue;
                    }

                    // Normalizamos espacios y mayúsculas para comparar.
                    String nombre = material.getNombre()
                            .trim()
                            .toLowerCase(Locale.ROOT);

                    if (!nombre.isEmpty()) {

                        if (!materialesEncontrados.add(nombre)) {

                            errores.put(
                                    "material[" + i + "].nombre",
                                    "No puedes añadir dos veces el mismo material.");
                        }
                    }
                }
            }
        }

        // Devolvemos los errores encontrados.
        return errores;
    }
}
