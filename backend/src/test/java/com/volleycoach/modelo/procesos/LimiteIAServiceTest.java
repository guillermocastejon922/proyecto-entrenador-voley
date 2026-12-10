package com.volleycoach.modelo.procesos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LimiteIAServiceTest {

    private LimiteIAService servicio;

    @BeforeEach
    void preparar() {
        servicio = new LimiteIAService();
    }

    // PRUEBA 1: Permite diez peticiones por entrenador.
    @Test
    void permiteDiezPeticiones() {

        for (int i = 0; i < 10; i++) {

            assertTrue(servicio.permitirPeticion(
                    "prueba@volleycoach.com"));
        }
    }

    // PRUEBA 2: Rechaza la peticion numero once.
    @Test
    void rechazaPeticionNumeroOnce() {

        for (int i = 0; i < 10; i++) {

            servicio.permitirPeticion(
                    "prueba@volleycoach.com");
        }

        assertFalse(servicio.permitirPeticion(
                "prueba@volleycoach.com"));
    }

    // PRUEBA 3: Cada entrenador tiene su propio limite.
    @Test
    void entrenadoresIndependientes() {

        for (int i = 0; i < 10; i++) {

            servicio.permitirPeticion(
                    "prueba@volleycoach.com");
        }

        assertFalse(servicio.permitirPeticion(
                "prueba@volleycoach.com"));

        assertTrue(servicio.permitirPeticion(
                "otro@volleycoach.com"));
    }

    // PRUEBA 4: Respeta el limite global de 50 peticiones.
    @Test
    void respetaLimiteGlobal() {

        for (int i = 0; i < 50; i++) {

            assertTrue(servicio.permitirPeticion(
                    "entrenador" + i + "@volleycoach.com"));
        }

        assertFalse(servicio.permitirPeticion(
                "nuevo@volleycoach.com"));
    }

    // PRUEBA 5: Las peticiones rechazadas no consumen cuota.
    @Test
    void rechazosNoConsumenLimiteGlobal() {

        for (int i = 0; i < 10; i++) {

            assertTrue(servicio.permitirPeticion(
                    "prueba@volleycoach.com"));
        }

        for (int i = 0; i < 50; i++) {

            assertFalse(servicio.permitirPeticion(
                    "prueba@volleycoach.com"));
        }

        for (int i = 0; i < 40; i++) {

            assertTrue(servicio.permitirPeticion(
                    "otro" + i + "@volleycoach.com"));
        }

        assertFalse(servicio.permitirPeticion(
                "nuevo@volleycoach.com"));
    }
}