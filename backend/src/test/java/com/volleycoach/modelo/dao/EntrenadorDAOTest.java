package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Entrenador;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EntrenadorDAOTest {

    @Test
    void distingueEmailDuplicadoDeOtrasRestricciones() throws SQLException {
        comprobarError(1062, EmailDuplicadoException.class);
        comprobarError(1048, AccesoDatosException.class);
    }

    @Test
    void configuracionIncompletaFallaAlAbrirSinConectarEnConstructor() {
        ConexionBD conexion = new ConexionBD(null, null, null);
        assertThrows(SQLException.class, conexion::abrirConexion);
    }

    private void comprobarError(int codigo, Class<? extends AccesoDatosException> tipo)
            throws SQLException {
        ConexionBD configuracion = mock(ConexionBD.class);
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        when(configuracion.abrirConexion()).thenReturn(conexion);
        when(conexion.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(sentencia);
        SQLException causa = new SQLException("Restricción", "23000", codigo);
        when(sentencia.executeUpdate()).thenThrow(causa);
        Entrenador entrenador = new Entrenador();
        entrenador.setNombre("Prueba");
        entrenador.setEmail("prueba@example.invalid");
        entrenador.setPasswordHash("hash recibido del servicio");

        AccesoDatosException error = assertThrows(tipo,
                () -> new EntrenadorDAOImpl(configuracion).guardar(entrenador));

        assertEquals(tipo, error.getClass());
        assertSame(causa, error.getCause());
        assertNull(entrenador.getId());
        verify(conexion).rollback();
        verify(conexion, never()).commit();
        verify(conexion).close();
    }
}
