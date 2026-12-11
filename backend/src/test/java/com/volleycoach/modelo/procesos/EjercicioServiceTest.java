package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;

import org.junit.jupiter.api.Test;
import com.volleycoach.modelo.dao.EjercicioDAO;

import static org.mockito.Mockito.mock;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.when;

public class EjercicioServiceTest {

    // Usamos un DAO simulado: estas pruebas comprueban las reglas
    // de negocio sin necesitar una conexión con MySQL.
    private final EjercicioDAO ejercicioDAO = mock(EjercicioDAO.class);

    private final MaterialService materialService = mock(MaterialService.class);

    private final EjercicioService servicio = new EjercicioService(ejercicioDAO, materialService);

    @BeforeEach
    void prepararCatalogo() {
        when(materialService.existe("balon")).thenReturn(true);
        when(materialService.existe("cono")).thenReturn(true);
        when(materialService.existe("red")).thenReturn(true);
        when(materialService.existe("aro")).thenReturn(true);
        when(materialService.existe("peto")).thenReturn(true);
    }

    // Método auxiliar para crear un ejercicio correcto.
    // Así no repetimos los mismos datos en cada prueba.
    private Ejercicio crearEjercicioValido() {

        Ejercicio ejercicio = new Ejercicio();

        ejercicio.setTitulo("Recepción en parejas");
        ejercicio.setDescripcion("Ejercicio de recepción");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setDuracionMinutos(12);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.setJugadoresMaximos(8);

        ArrayList<String> objetivos = new ArrayList<>();
        objetivos.add("RECEPCION");
        objetivos.add("SAQUE");

        ejercicio.setObjetivos(objetivos);

        ArrayList<MaterialEjercicio> materiales = new ArrayList<>();
        materiales.add(new MaterialEjercicio("cono", 3));
        materiales.add(new MaterialEjercicio("balon", 4));

        ejercicio.setMaterial(materiales);

        return ejercicio;
    }

    // PRUEBA 1: Un ejercicio correcto no debe tener errores.
    @Test
    public void ejercicioValido() {

        Ejercicio ejercicio = crearEjercicioValido();

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertTrue(errores.isEmpty());
    }

    // PRUEBA 2: El máximo no puede ser inferior al mínimo.
    @Test
    public void jugadoresMaximosIncorrectos() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.setJugadoresMinimos(8);
        ejercicio.setJugadoresMaximos(4);

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertTrue(errores.containsKey("jugadoresMaximos"));
    }

    // PRUEBA 3: No se permiten objetivos repetidos.
    @Test
    public void objetivosRepetidos() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.getObjetivos().add("RECEPCION");

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertTrue(errores.containsKey("objetivos[2]"));
    }

    // PRUEBA 4: No se permiten materiales repetidos.
    @Test
    public void materialesRepetidos() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.getMaterial().add(
                new MaterialEjercicio("cono", 5));

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertTrue(errores.containsKey("material[2].nombre"));
    }

    // PRUEBA 5: No diferenciamos mayúsculas ni espacios
    // al comprobar materiales duplicados.
    @Test
    public void materialesRepetidosConMayusculas() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.getMaterial().add(
                new MaterialEjercicio(" CONO ", 2));

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertTrue(errores.containsKey("material[2].nombre"));
    }

    // PRUEBA 6: El máximo de jugadores es opcional.
    @Test
    public void jugadoresSinMaximo() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.setJugadoresMaximos(null);

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertFalse(errores.containsKey("jugadoresMaximos"));
    }

    @Test
    public void materialFueraDelCatalogo() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.getMaterial().add(
                new MaterialEjercicio("raqueta", 2));

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertEquals(
                "El material no pertenece al catálogo oficial.",
                errores.get("material[2].nombre"));
    }

    @Test
    public void materialConTildeNoPermitido() {

        Ejercicio ejercicio = crearEjercicioValido();

        ejercicio.getMaterial().add(
                new MaterialEjercicio("balón", 2));

        Map<String, String> errores = servicio.validarReglas(ejercicio);

        assertEquals(
                "El material no pertenece al catálogo oficial.",
                errores.get("material[2].nombre"));
    }
}
