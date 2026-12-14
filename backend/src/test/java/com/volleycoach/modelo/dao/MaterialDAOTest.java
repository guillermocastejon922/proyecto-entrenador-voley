package com.volleycoach.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class MaterialDAOTest {

    private ConexionBD configuracion;
    private Connection conexion;
    private PreparedStatement sentencia;
    private ResultSet resultado;
    private MaterialDAO dao;

    @BeforeEach
    void preparar() throws SQLException {
        configuracion = mock(ConexionBD.class);
        conexion = mock(Connection.class);
        sentencia = mock(PreparedStatement.class);
        resultado = mock(ResultSet.class);
        when(configuracion.abrirConexion()).thenReturn(conexion);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultado);
        dao = new MaterialDAOImpl(configuracion);
    }

    @Test
    void listaVaciaYCierraRecursos() throws SQLException {
        assertTrue(dao.listar().isEmpty());
        verify(resultado).close();
        verify(sentencia).close();
        verify(conexion).close();
    }

    @Test
    void conservaLosNombresRecibidosEnOrden() throws SQLException {
        when(resultado.next()).thenReturn(true, true, false);
        when(resultado.getString("nombre")).thenReturn("aro", "balón ");
        assertEquals(List.of("aro", "balón "), dao.listar());
    }

    @Test
    void nullNoAbreConexion() {
        assertFalse(dao.existe(null));
        verifyNoInteractions(configuracion);
    }

    @Test
    void existenciaUsaParametroSinNormalizarYCierraRecursos() throws SQLException {
        when(resultado.next()).thenReturn(true);
        assertTrue(dao.existe(" Balón ' "));
        verify(sentencia).setString(1, " Balón ' ");
        verify(resultado).close();
        verify(sentencia).close();
        verify(conexion).close();
    }

    @Test
    void inexistenteDevuelveFalse() {
        assertFalse(dao.existe("ausente"));
    }

    @Test
    void erroresDeConexionConservanCausaEnAmbosMetodos() throws SQLException {
        SQLException causa = new SQLException("Conexión no disponible");
        when(configuracion.abrirConexion()).thenThrow(causa);
        assertSame(causa, assertThrows(AccesoDatosException.class, dao::listar).getCause());
        assertSame(causa, assertThrows(AccesoDatosException.class,
                () -> dao.existe("aro")).getCause());
    }

    @Test
    void erroresDeConsultaConservanCausaYCierranRecursos() throws SQLException {
        SQLException causa = new SQLException("Consulta rechazada");
        when(sentencia.executeQuery()).thenThrow(causa);
        assertSame(causa, assertThrows(AccesoDatosException.class, dao::listar).getCause());
        assertSame(causa, assertThrows(AccesoDatosException.class,
                () -> dao.existe("aro")).getCause());
        verify(sentencia, times(2)).close();
        verify(conexion, times(2)).close();
    }

    @Test
    void errorDeLecturaNoDevuelveListaParcial() throws SQLException {
        SQLException causa = new SQLException("Lectura interrumpida");
        when(resultado.next()).thenReturn(true).thenThrow(causa);
        when(resultado.getString("nombre")).thenReturn("aro");
        assertSame(causa, assertThrows(AccesoDatosException.class, dao::listar).getCause());
        verify(resultado).close();
        verify(sentencia).close();
        verify(conexion).close();
    }
}
