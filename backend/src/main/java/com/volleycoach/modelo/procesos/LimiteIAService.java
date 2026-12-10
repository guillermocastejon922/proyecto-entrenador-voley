package com.volleycoach.modelo.procesos;

import java.time.Instant;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class LimiteIAService {

    private static final int LIMITE_ENTRENADOR = 10;
    private static final int LIMITE_GLOBAL = 50;

    private static final Duration PERIODO = Duration.ofHours(1);

    private final Map<String, ArrayDeque<Instant>> peticionesEntrenadores = new HashMap<>();

    private final ArrayDeque<Instant> peticionesGlobales = new ArrayDeque<>();

    // Comprueba y registra una peticion de IA.
    public synchronized boolean permitirPeticion(String email) {

        Instant ahora = Instant.now();
        Instant limite = ahora.minus(PERIODO);

        limpiarAntiguos(peticionesGlobales, limite);

        peticionesEntrenadores.values().forEach(
                peticiones -> limpiarAntiguos(peticiones, limite));

        peticionesEntrenadores.entrySet().removeIf(
                entrada -> entrada.getValue().isEmpty());

        ArrayDeque<Instant> peticionesEntrenador = peticionesEntrenadores.computeIfAbsent(
                email, clave -> new ArrayDeque<>());

        if (peticionesEntrenador.size() >= LIMITE_ENTRENADOR
                || peticionesGlobales.size() >= LIMITE_GLOBAL) {

            return false;
        }

        peticionesEntrenador.addLast(ahora);
        peticionesGlobales.addLast(ahora);

        return true;
    }

    private void limpiarAntiguos(
            ArrayDeque<Instant> peticiones, Instant limite) {

        while (!peticiones.isEmpty()
                && !peticiones.peekFirst().isAfter(limite)) {

            peticiones.removeFirst();
        }
    }
}