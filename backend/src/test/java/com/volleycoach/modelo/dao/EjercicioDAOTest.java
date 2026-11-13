package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EjercicioDAOTest {

    private ConexionBD configuracion;
    private Connection conexion;
    private EjercicioDAO dao;

    @BeforeEach
    void preparar() throws SQLException {
        configuracion = mock(ConexionBD.class);
        conexion = mock(Connection.class);
        when(configuracion.abrirConexion()).thenReturn(conexion);
        dao = new EjercicioDAOImpl(configuracion);
    }

    @Test
    void falloDeConexionNoSeConvierteEnListaVacia() throws SQLException {
        SQLException causa = new SQLException("Conexión no disponible");
        when(configuracion.abrirConexion()).thenThrow(causa);
        AccesoDatosException error = assertThrows(AccesoDatosException.class,
                () -> dao.listarPorEntrenador(1));
        assertSame(causa, error.getCause());
    }

    @Test
    void falloDeMaterialRevierteElAltaYNoAsignaId() throws SQLException {
        PreparedStatement insertar = mock(PreparedStatement.class);
        ResultSet claves = mock(ResultSet.class);
        PreparedStatement objetivos = mock(PreparedStatement.class);
        PreparedStatement materiales = mock(PreparedStatement.class);
        when(conexion.prepareStatement(startsWith("INSERT INTO ejercicio ("),
                eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(insertar);
        when(insertar.getGeneratedKeys()).thenReturn(claves);
        when(claves.next()).thenReturn(true);
        when(claves.getInt(1)).thenReturn(17);
        when(conexion.prepareStatement(startsWith("INSERT INTO ejercicio_objetivo")))
                .thenReturn(objetivos);
        when(conexion.prepareStatement(startsWith("INSERT INTO ejercicio_material")))
                .thenReturn(materiales);
        SQLException causa = new SQLException("Material inexistente", "23000", 1452);
        when(materiales.executeBatch()).thenThrow(causa);
        SQLException falloRollback = new SQLException("No se pudo revertir");
        doThrow(falloRollback).when(conexion).rollback();

        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.getMaterial().add(new MaterialEjercicio("inexistente", 1));
        AccesoDatosException error = assertThrows(AccesoDatosException.class,
                () -> dao.guardar(1, ejercicio));

        assertSame(causa, error.getCause());
        assertSame(falloRollback, causa.getSuppressed()[0]);
        assertNull(ejercicio.getId());
        verify(conexion).rollback();
        verify(conexion, never()).commit();
        verify(insertar).close();
        verify(materiales).close();
        verify(conexion).close();
    }

    @Test
    void actualizarSinPertenenciaNoModificaDatosNiRelaciones() throws SQLException {
        PreparedStatement consulta = mock(PreparedStatement.class);
        ResultSet resultado = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(consulta);
        when(consulta.executeQuery()).thenReturn(resultado);
        when(resultado.next()).thenReturn(false);
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.setId(7);

        assertFalse(dao.actualizar(2, ejercicio));

        verify(consulta).setInt(1, 2);
        verify(consulta).setInt(2, 7);
        verify(consulta, never()).executeUpdate();
        verify(conexion, times(1)).prepareStatement(anyString());
    }

    @Test
    void buscarSinPertenenciaNoLeeRelaciones() throws SQLException {
        PreparedStatement consulta = mock(PreparedStatement.class);
        ResultSet resultado = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(consulta);
        when(consulta.executeQuery()).thenReturn(resultado);
        when(resultado.next()).thenReturn(false);

        assertNull(dao.buscarPorId(2, 7));

        verify(consulta).setInt(1, 2);
        verify(consulta).setInt(2, 7);
        verify(conexion, times(1)).prepareStatement(anyString());
    }

    @Test
    void rechazaListaVaciaYElementosNullAntesDeAbrirConexion() throws SQLException {
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.setObjetivos(new ArrayList<>());
        assertThrows(IllegalArgumentException.class, () -> dao.guardar(1, ejercicio));
        ejercicio.getObjetivos().add("SAQUE");
        ejercicio.getMaterial().add(null);
        assertThrows(NullPointerException.class, () -> dao.guardar(1, ejercicio));
        verify(configuracion, never()).abrirConexion();
    }

    private Ejercicio nuevoEjercicio() {
        Ejercicio ejercicio = new Ejercicio();
        ejercicio.setTitulo("Saque");
        ejercicio.setDescripcion("Saque por parejas");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setDuracionMinutos(10);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.getObjetivos().add("SAQUE");
        return ejercicio;
    }
}
