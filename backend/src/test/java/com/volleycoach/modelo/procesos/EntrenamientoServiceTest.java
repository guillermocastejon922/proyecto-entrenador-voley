package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.dao.EntrenamientoDAO;
import com.volleycoach.excepciones.DatosInvalidosException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrenamientoServiceTest {

    private EntrenamientoDAO entrenamientoDAO;
    private EjercicioService ejercicioService;
    private EntrenamientoService servicio;

    @BeforeEach
    void preparar() {

        entrenamientoDAO = mock(EntrenamientoDAO.class);
        ejercicioService = mock(EjercicioService.class);

        servicio = new EntrenamientoService(
                entrenamientoDAO, ejercicioService);

        when(ejercicioService.validarReglas(any(Ejercicio.class)))
                .thenReturn(Map.of());
    }

    // Metodo auxiliar para crear un entrenamiento valido.
    private Entrenamiento crearEntrenamientoValido() {

        Ejercicio ejercicio = new Ejercicio();

        ejercicio.setId(50);
        ejercicio.setTitulo("Recepcion por parejas");
        ejercicio.setDescripcion("Practicar la recepcion");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setDuracionMinutos(20);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.setJugadoresMaximos(12);

        ejercicio.setObjetivos(
                new ArrayList<>(List.of("RECEPCION")));

        Entrenamiento entrenamiento = new Entrenamiento();

        entrenamiento.setId(999);
        entrenamiento.setTitulo("Recepcion y saque");
        entrenamiento.setFecha(LocalDate.of(2026, 12, 10));
        entrenamiento.setObjetivos("Mejorar la recepcion");

        entrenamiento.setEjercicios(
                new ArrayList<>(List.of(ejercicio)));

        return entrenamiento;
    }

    // PRUEBA 1: Listar los entrenamientos propios.
    @Test
    void listarPorEntrenador() {

        ArrayList<Entrenamiento> entrenamientos = new ArrayList<>(List.of(
                crearEntrenamientoValido()));

        when(entrenamientoDAO.listarPorEntrenador(7))
                .thenReturn(entrenamientos);

        assertEquals(entrenamientos, servicio.listar(7));

        verify(entrenamientoDAO).listarPorEntrenador(7);
    }

    // PRUEBA 2: Buscar un entrenamiento propio.
    @Test
    void buscarEntrenamiento() {

        Entrenamiento entrenamiento = crearEntrenamientoValido();

        when(entrenamientoDAO.buscarPorId(7, 999))
                .thenReturn(entrenamiento);

        assertEquals(entrenamiento, servicio.buscar(7, 999));

        verify(entrenamientoDAO).buscarPorId(7, 999);
    }

    // PRUEBA 3: Crear sin conservar los IDs originales.
    @Test
    void crearEliminaIdentificadores() {

        Entrenamiento entrenamiento = crearEntrenamientoValido();

        when(entrenamientoDAO.guardar(
                eq(7), any(Entrenamiento.class)))
                .thenAnswer(invocacion -> {

                    Entrenamiento recibido = invocacion.getArgument(1);

                    assertNull(recibido.getId());

                    assertNull(recibido.getEjercicios()
                            .get(0).getId());

                    recibido.setId(25);

                    return recibido;
                });

        Entrenamiento resultado = servicio.crear(7, entrenamiento);

        assertEquals(25, resultado.getId());

        verify(entrenamientoDAO)
                .guardar(eq(7), any(Entrenamiento.class));
    }

    // PRUEBA 4: Rechazar ejercicios invalidos.
    @Test
    void rechazaEjercicioInvalido() {

        Entrenamiento entrenamiento = crearEntrenamientoValido();

        when(ejercicioService.validarReglas(
                any(Ejercicio.class)))
                .thenReturn(Map.of(
                        "jugadoresMaximos",
                        "Numero de jugadores incorrecto"));

        assertThrows(
                DatosInvalidosException.class,
                () -> servicio.crear(7, entrenamiento));

        verifyNoInteractions(entrenamientoDAO);
    }

    // PRUEBA 5: Actualizar usando el ID de la URL.
    @Test
    void actualizarUsaIdCorrecto() {

        Entrenamiento entrenamiento = crearEntrenamientoValido();

        when(entrenamientoDAO.actualizar(
                eq(7), any(Entrenamiento.class)))
                .thenReturn(true);

        assertTrue(servicio.actualizar(
                7, 25, entrenamiento));

        assertEquals(25, entrenamiento.getId());

        assertNull(entrenamiento.getEjercicios()
                .get(0).getId());

        verify(entrenamientoDAO)
                .actualizar(7, entrenamiento);
    }

    // PRUEBA 6: No actualizar datos invalidos.
    @Test
    void rechazaActualizacionInvalida() {

        Entrenamiento entrenamiento = crearEntrenamientoValido();

        when(ejercicioService.validarReglas(
                any(Ejercicio.class)))
                .thenReturn(Map.of(
                        "material[0].nombre",
                        "Material incorrecto"));

        assertThrows(
                DatosInvalidosException.class,
                () -> servicio.actualizar(
                        7, 25, entrenamiento));

        verifyNoInteractions(entrenamientoDAO);
    }

    // PRUEBA 7: Eliminar un entrenamiento propio.
    @Test
    void eliminarEntrenamiento() {

        when(entrenamientoDAO.eliminar(7, 25))
                .thenReturn(true);

        assertTrue(servicio.eliminar(7, 25));

        verify(entrenamientoDAO).eliminar(7, 25);
    }

    // PRUEBA 8: Entrenamiento inexistente o ajeno.
    @Test
    void eliminarEntrenamientoNoDisponible() {

        when(entrenamientoDAO.eliminar(7, 25))
                .thenReturn(false);

        assertFalse(servicio.eliminar(7, 25));
    }

    // PRUEBA 9: Calcular la duracion total.
    @Test
    void calcularDuracionTotal() {

        Entrenamiento entrenamiento = crearEntrenamientoValido();

        Ejercicio segundo = new Ejercicio();
        segundo.setDuracionMinutos(30);

        Ejercicio tercero = new Ejercicio();
        tercero.setDuracionMinutos(40);

        entrenamiento.getEjercicios().add(segundo);
        entrenamiento.getEjercicios().add(tercero);

        assertEquals(90, entrenamiento.getDuracionTotal());
    }
}