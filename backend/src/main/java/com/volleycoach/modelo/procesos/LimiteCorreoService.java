package com.volleycoach.modelo.procesos;

import java.time.Instant;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class LimiteCorreoService {

    private static final int LIMITE_ENTRENADOR = 5;
    private static final int LIMITE_GLOBAL = 100;

    private static final Duration PERIODO = Duration.ofHours(1);

    // Guarda los intentos de envío de cada entrenador.
    private final Map<String, ArrayDeque<Instant>> enviosEntrenadores = new HashMap<>();

    // Guarda los intentos de envío de todos los entrenadores.
    private final ArrayDeque<Instant> enviosGlobales = new ArrayDeque<>();

    // Comprueba y registra un intento de envío.
    public synchronized boolean permitirEnvio(String email) {

        Instant ahora = Instant.now();
        Instant limite = ahora.minus(PERIODO);

        // Eliminamos los registros de hace más de una hora.
        limpiarAntiguos(enviosGlobales, limite);

        enviosEntrenadores.values().forEach(
                envios -> limpiarAntiguos(envios, limite));

        enviosEntrenadores.entrySet().removeIf(
                entrada -> entrada.getValue().isEmpty());

        ArrayDeque<Instant> enviosEntrenador = enviosEntrenadores.computeIfAbsent(
                email, clave -> new ArrayDeque<>());

        // Comprobamos los límites.
        if (enviosEntrenador.size() >= LIMITE_ENTRENADOR
                || enviosGlobales.size() >= LIMITE_GLOBAL) {

            return false;
        }

        // Registramos el intento.
        enviosEntrenador.addLast(ahora);
        enviosGlobales.addLast(ahora);

        return true;
    }

    private void limpiarAntiguos(
            ArrayDeque<Instant> envios, Instant limite) {

        while (!envios.isEmpty()
                && !envios.peekFirst().isAfter(limite)) {

            envios.removeFirst();
        }
    }
}