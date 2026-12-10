package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.excepciones.DatosInvalidosException;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArchivoEjerciciosServiceTest {

    private ValidatorFactory factory;
    private EjercicioService ejercicioService;
    private ArchivoEjerciciosService servicio;

    @BeforeEach
    void preparar() {

        factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        ejercicioService = mock(EjercicioService.class);

        servicio = new ArchivoEjerciciosService(
                validator, ejercicioService);

        when(ejercicioService.validarReglas(any(Ejercicio.class)))
                .thenReturn(Map.of());
    }

    @AfterEach
    void cerrar() {
        factory.close();
    }

    // Crea un archivo correcto para reutilizarlo en los tests.
    private ArchivoEjerciciosDTO crearArchivoValido() {

        Ejercicio ejercicio = new Ejercicio();

        ejercicio.setId(999);
        ejercicio.setTitulo("Recepcion por parejas");
        ejercicio.setDescripcion("Practicar la recepcion");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setDuracionMinutos(15);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.setJugadoresMaximos(12);

        ejercicio.setObjetivos(
                new ArrayList<>(List.of("RECEPCION")));

        ejercicio.setMaterial(
                new ArrayList<>(List.of(
                        new MaterialEjercicio("balon", 6))));

        ArchivoEjerciciosDTO archivo = new ArchivoEjerciciosDTO();

        archivo.setVersion(1);
        archivo.setEjercicios(
                new ArrayList<>(List.of(ejercicio)));

        return archivo;
    }

    // PRUEBA 1: Un archivo correcto debe aceptarse.
    @Test
    void aceptaArchivoValido() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        assertDoesNotThrow(
                () -> servicio.validarImportacion(archivo));
    }

    // PRUEBA 2: Los identificadores originales se eliminan.
    @Test
    void eliminaIdentificadoresOriginales() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        servicio.validarImportacion(archivo);

        assertNull(archivo.getEjercicios().get(0).getId());
    }

    // PRUEBA 3: No se admiten archivos sin datos.
    @Test
    void rechazaArchivoNulo() {

        assertThrows(ArchivoException.class,
                () -> servicio.validarImportacion(null));
    }

    // PRUEBA 4: Solo admitimos la version 1.
    @Test
    void rechazaVersionIncorrecta() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        archivo.setVersion(2);

        assertThrows(DatosInvalidosException.class,
                () -> servicio.validarImportacion(archivo));
    }

    // PRUEBA 5: No se permite importar una biblioteca vacia.
    @Test
    void rechazaListaVacia() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        archivo.getEjercicios().clear();

        assertThrows(ArchivoException.class,
                () -> servicio.validarImportacion(archivo));
    }

    // PRUEBA 6: No se admiten mas de 100 ejercicios.
    @Test
    void rechazaDemasiadosEjercicios() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        for (int i = 0; i < 100; i++) {

            archivo.getEjercicios().add(
                    crearArchivoValido().getEjercicios().get(0));
        }

        assertThrows(DatosInvalidosException.class,
                () -> servicio.validarImportacion(archivo));
    }

    // PRUEBA 7: Se comprueban las anotaciones del ejercicio.
    @Test
    void rechazaEjercicioSinTitulo() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        archivo.getEjercicios().get(0).setTitulo("");

        assertThrows(DatosInvalidosException.class,
                () -> servicio.validarImportacion(archivo));
    }

    // PRUEBA 8: Se aplican las reglas de negocio.
    @Test
    void rechazaReglasDeNegocioInvalidas() {

        ArchivoEjerciciosDTO archivo = crearArchivoValido();

        when(ejercicioService.validarReglas(any(Ejercicio.class)))
                .thenReturn(Map.of(
                        "material[0].nombre",
                        "Material fuera del catalogo"));

        assertThrows(DatosInvalidosException.class,
                () -> servicio.validarImportacion(archivo));

        // Si hay errores, no se modifican los IDs.
        assertEquals(999,
                archivo.getEjercicios().get(0).getId());
    }
}