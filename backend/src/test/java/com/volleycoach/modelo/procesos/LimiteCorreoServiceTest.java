package com.volleycoach.modelo.procesos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LimiteCorreoServiceTest {

    private LimiteCorreoService servicio;

    @BeforeEach
    void preparar() {
        servicio = new LimiteCorreoService();
    }

    // Un entrenador puede realizar cinco envíos.
    @Test
    void permiteCincoEnvios() {

        for (int i = 0; i < 5; i++) {
            assertTrue(servicio.permitirEnvio(
                    "prueba@volleycoach.com"));
        }
    }

    // El sexto intento debe rechazarse.
    @Test
    void rechazaSextoEnvio() {

        for (int i = 0; i < 5; i++) {
            servicio.permitirEnvio("prueba@volleycoach.com");
        }

        assertFalse(servicio.permitirEnvio(
                "prueba@volleycoach.com"));
    }

    // Cada entrenador tiene su propio límite.
    @Test
    void entrenadoresIndependientes() {

        for (int i = 0; i < 5; i++) {
            servicio.permitirEnvio("prueba@volleycoach.com");
        }

        assertFalse(servicio.permitirEnvio(
                "prueba@volleycoach.com"));

        assertTrue(servicio.permitirEnvio(
                "otro@volleycoach.com"));
    }

    // El límite global es de cien intentos.
    @Test
    void respetaLimiteGlobal() {

        for (int i = 0; i < 100; i++) {

            assertTrue(servicio.permitirEnvio(
                    "entrenador" + i + "@volleycoach.com"));
        }

        assertFalse(servicio.permitirEnvio(
                "nuevo@volleycoach.com"));
    }

    // Los intentos rechazados no consumen cuota global.
    @Test
    void rechazosNoConsumenLimiteGlobal() {

        for (int i = 0; i < 5; i++) {
            assertTrue(servicio.permitirEnvio(
                    "prueba@volleycoach.com"));
        }

        for (int i = 0; i < 100; i++) {
            assertFalse(servicio.permitirEnvio(
                    "prueba@volleycoach.com"));
        }

        for (int i = 0; i < 95; i++) {
            assertTrue(servicio.permitirEnvio(
                    "otro" + i + "@volleycoach.com"));
        }

        assertFalse(servicio.permitirEnvio(
                "nuevo@volleycoach.com"));
    }
}