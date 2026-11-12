package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class EjercicioService {

    // Comprueba las reglas de negocio del ejercicio.
    // Devuelve un mapa vacío si todo es correcto.
    public Map<String, String> validarReglas(Ejercicio ejercicio) {

        // Guardamos el campo y el mensaje de cada error.
        Map<String, String> errores = new LinkedHashMap<>();

        // REGLA 1: El máximo no puede ser menor que el mínimo.
        if (ejercicio.getJugadoresMaximos() != null) {

            if (ejercicio.getJugadoresMaximos()
                    < ejercicio.getJugadoresMinimos()) {

                errores.put(
                    "jugadoresMaximos",
                    "El máximo de jugadores debe ser mayor o igual que el mínimo."
                );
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
                            "No puedes repetir el mismo objetivo."
                        );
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

                    // Normalizamos espacios y mayúsculas para comparar.
                    String nombre = material.getNombre()
                            .trim()
                            .toLowerCase(Locale.ROOT);

                    if (!nombre.isEmpty()) {

                        if (!materialesEncontrados.add(nombre)) {

                            errores.put(
                                "material[" + i + "].nombre",
                                "No puedes añadir dos veces el mismo material."
                            );
                        }
                    }
                }
            }
        }

        // Devolvemos los errores encontrados.
        return errores;
    }
}
