package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.procesos.EntrenamientoService;
import com.volleycoach.seguridad.EntrenadorPrincipal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrenamientoControllerTest {

    private EntrenamientoService servicio;
    private EntrenamientoController controlador;
    private EntrenadorPrincipal entrenador;

    @BeforeEach
    void preparar() {

        servicio = mock(EntrenamientoService.class);

        controlador = new EntrenamientoController(servicio);

        entrenador = new EntrenadorPrincipal(
                7,
                "Entrenador de prueba",
                "prueba@volleycoach.com",
                "hash-no-utilizado");
    }

    // Metodo auxiliar.
    private Entrenamiento crearEntrenamiento() {

        Entrenamiento entrenamiento = new Entrenamiento();

        entrenamiento.setId(25);
        entrenamiento.setTitulo("Recepcion y saque");

        return entrenamiento;
    }

    // PRUEBA 1: Listar los entrenamientos propios.
    @Test
    void listarEntrenamientos() {

        ArrayList<Entrenamiento> lista = new ArrayList<>(List.of(crearEntrenamiento()));

        when(servicio.listar(7)).thenReturn(lista);

        assertEquals(lista, controlador.listar(entrenador));

        verify(servicio).listar(7);
    }

    // PRUEBA 2: Buscar un entrenamiento existente.
    @Test
    void buscarEntrenamientoExistente() {

        Entrenamiento entrenamiento = crearEntrenamiento();

        when(servicio.buscar(7, 25))
                .thenReturn(entrenamiento);

        var respuesta = controlador.buscar(entrenador, 25);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(entrenamiento, respuesta.getBody());
    }

    // PRUEBA 3: Buscar un entrenamiento inexistente o ajeno.
    @Test
    void buscarEntrenamientoNoDisponible() {

        when(servicio.buscar(7, 25)).thenReturn(null);

        var respuesta = controlador.buscar(entrenador, 25);

        assertEquals(
                HttpStatus.NOT_FOUND,
                respuesta.getStatusCode());
    }

    // PRUEBA 4: Crear un entrenamiento.
    @Test
    void crearEntrenamientoCorrectamente() {

        Entrenamiento entrenamiento = crearEntrenamiento();

        when(servicio.crear(7, entrenamiento))
                .thenReturn(entrenamiento);

        var respuesta = controlador.crear(
                entrenador, entrenamiento);

        assertEquals(
                HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertEquals(entrenamiento, respuesta.getBody());

        verify(servicio).crear(7, entrenamiento);
    }

    // PRUEBA 5: Actualizar un entrenamiento propio.
    @Test
    void actualizarEntrenamientoCorrectamente() {

        Entrenamiento entrenamiento = crearEntrenamiento();

        when(servicio.actualizar(7, 25, entrenamiento))
                .thenReturn(true);

        var respuesta = controlador.actualizar(
                entrenador, 25, entrenamiento);

        assertEquals(
                HttpStatus.NO_CONTENT,
                respuesta.getStatusCode());

        verify(servicio).actualizar(7, 25, entrenamiento);
    }

    // PRUEBA 6: Actualizar un entrenamiento no disponible.
    @Test
    void actualizarEntrenamientoNoDisponible() {

        Entrenamiento entrenamiento = crearEntrenamiento();

        when(servicio.actualizar(7, 25, entrenamiento))
                .thenReturn(false);

        var respuesta = controlador.actualizar(
                entrenador, 25, entrenamiento);

        assertEquals(
                HttpStatus.NOT_FOUND,
                respuesta.getStatusCode());
    }

    // PRUEBA 7: Eliminar un entrenamiento propio.
    @Test
    void eliminarEntrenamientoCorrectamente() {

        when(servicio.eliminar(7, 25)).thenReturn(true);

        var respuesta = controlador.eliminar(entrenador, 25);

        assertEquals(
                HttpStatus.NO_CONTENT,
                respuesta.getStatusCode());

        verify(servicio).eliminar(7, 25);
    }

    // PRUEBA 8: Eliminar un entrenamiento no disponible.
    @Test
    void eliminarEntrenamientoNoDisponible() {

        when(servicio.eliminar(7, 25)).thenReturn(false);

        var respuesta = controlador.eliminar(entrenador, 25);

        assertEquals(
                HttpStatus.NOT_FOUND,
                respuesta.getStatusCode());
    }
}