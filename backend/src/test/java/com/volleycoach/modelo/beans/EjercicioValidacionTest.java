package com.volleycoach.modelo.beans;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class EjercicioValidacionTest {

    // Herramientas para comprobar las anotaciones de validación.
    private static ValidatorFactory factory;
    private static Validator validador;

    // Se ejecuta una vez antes de comenzar las pruebas.
    @BeforeAll
    public static void prepararValidaciones() {
        factory = Validation.buildDefaultValidatorFactory();
        validador = factory.getValidator();
    }

    // Cerramos los recursos cuando terminan las pruebas.
    @AfterAll
    public static void cerrarValidaciones() {
        factory.close();
    }

    // Creamos un ejercicio correcto para utilizarlo
    // como punto de partida en todas las pruebas.
    private Ejercicio crearEjercicioValido() {

        Ejercicio ejercicio = new Ejercicio();

        ejercicio.setTitulo("Recepción por parejas");
        ejercicio.setDescripcion("Ejercicio de recepción");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setDuracionMinutos(12);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.setJugadoresMaximos(8);

        ArrayList<String> objetivos = new ArrayList<>();
        objetivos.add("RECEPCION");

        ejercicio.setObjetivos(objetivos);

        ArrayList<MaterialEjercicio> materiales = new ArrayList<>();
        materiales.add(new MaterialEjercicio("cono", 3));

        ejercicio.setMaterial(materiales);

        return ejercicio;
    }

    // Comprueba si existe un error asociado al campo indicado.
    private boolean tieneError(Ejercicio ejercicio, String campo) {

        Set<ConstraintViolation<Ejercicio>> errores =
                validador.validate(ejercicio);

        for (ConstraintViolation<Ejercicio> error : errores) {

            String ruta = error.getPropertyPath().toString();

            if (ruta.equals(campo) || ruta.startsWith(campo + "[")) {
                return true;
            }
        }

        return false;
    }

    // PRUEBA 1: Un ejercicio correcto supera las validaciones.
    @Test
    public void ejercicioCorrecto() {

        Ejercicio ejercicio = crearEjercicioValido();

        assertTrue(validador.validate(ejercicio).isEmpty());
    }

    // PRUEBA 2: El título no puede estar vacío.
    @Test
    public void tituloVacio() {

        Ejercicio ejercicio = crearEjercicioValido();
        ejercicio.setTitulo("");

        assertTrue(tieneError(ejercicio, "titulo"));
    }

    // PRUEBA 3: La descripción es obligatoria.
    @Test
    public void descripcionVacia() {

        Ejercicio ejercicio = crearEjercicioValido();
        ejercicio.setDescripcion("   ");

        assertTrue(tieneError(ejercicio, "descripcion"));
    }

    // PRUEBA 4: La duración debe ser mayor que cero.
    @Test
    public void duracionIncorrecta() {

        Ejercicio ejercicio = crearEjercicioValido();
        ejercicio.setDuracionMinutos(0);

        assertTrue(tieneError(ejercicio, "duracionMinutos"));
    }

    // PRUEBA 5: Debe existir al menos un objetivo.
    @Test
    public void objetivosVacios() {

        Ejercicio ejercicio = crearEjercicioValido();
        ejercicio.setObjetivos(new ArrayList<>());

        assertTrue(tieneError(ejercicio, "objetivos"));
    }

    // PRUEBA 6: No se permiten objetivos desconocidos.
    @Test
    public void objetivoIncorrecto() {

        Ejercicio ejercicio = crearEjercicioValido();
        ejercicio.getObjetivos().add("FUTBOL");

        assertTrue(tieneError(ejercicio, "objetivos"));
    }

    // PRUEBA 7: La cantidad de material debe ser positiva.
    @Test
    public void cantidadMaterialIncorrecta() {

        Ejercicio ejercicio = crearEjercicioValido();
        ejercicio.getMaterial().get(0).setCantidad(0);

        assertTrue(tieneError(ejercicio, "material"));
    }
}
