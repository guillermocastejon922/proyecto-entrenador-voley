package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Entrenamiento;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrenamientoDAOTest {
    @Test
    void falloSqlDeLecturaNoSeConfundeConAusenciaYConservaElFalloDeRollback() throws SQLException {
        ConexionBD bd = mock(ConexionBD.class);
        Connection conexion = mock(Connection.class);
        SQLException original = new SQLException("Fallo de consulta");
        SQLException secundario = new SQLException("Fallo de rollback");
        when(bd.abrirConexion()).thenReturn(conexion);
        when(conexion.prepareStatement(anyString())).thenThrow(original);
        doThrow(secundario).when(conexion).rollback();
        EntrenamientoDAO dao = new EntrenamientoDAOImpl(bd);
        verifyNoInteractions(bd);

        AccesoDatosException error = assertThrows(AccesoDatosException.class, () -> dao.buscarPorId(1, 2));
        assertSame(original, error.getCause());
        assertArrayEquals(new Throwable[]{secundario}, original.getSuppressed());
        verify(conexion, never()).commit();
        verify(conexion, never()).setAutoCommit(true);
        verify(conexion).close();
    }

    @Test
    void falloDeEjecucionRevierteLaTransaccion() throws SQLException {
        ConexionBD bd = mock(ConexionBD.class);
        Connection conexion = mock(Connection.class);
        when(bd.abrirConexion()).thenReturn(conexion);

        EntrenamientoDAO dao = new EntrenamientoDAOImpl(bd);
        assertThrows(NullPointerException.class, () -> dao.actualizar(1, new Entrenamiento()));
        verify(conexion).rollback();
        verify(conexion, never()).commit();
        verify(conexion).close();
    }
}
