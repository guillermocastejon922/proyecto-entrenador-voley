package com.volleycoach.modelo.dao;

import java.net.URI;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import static org.mockito.Mockito.*;

/** Datos propios dentro de una transacción revertida; no elimina filas ajenas. */
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
class MaterialMySqlTest {

    private Connection conexion;
    private MaterialDAO dao;
    private final String prefijo = "admat_" + UUID.randomUUID() + "_";
    private final String nombre = prefijo + "balon";

    @BeforeAll
    static void comprobarDestino() {
        String url = System.getenv("DB_URL");
        assertNotNull(url, "Falta DB_URL.");
        assertTrue(url.startsWith("jdbc:mysql://"));
        assertEquals("/volleycoach_test", URI.create(url.substring(5)).getPath(),
                "Solo se permite volleycoach_test.");
        assertNotNull(System.getenv("DB_USER"), "Falta DB_USER.");
        assertNotNull(System.getenv("DB_PASSWORD"), "Falta DB_PASSWORD.");
    }

    @BeforeEach
    void preparar() throws SQLException {
        conexion = new ConexionBD().abrirConexion();
        assertEquals("volleycoach_test", conexion.getCatalog());
        conexion.setAutoCommit(false);
        // El DAO usa la misma conexión transaccional; solo el test puede cerrarla.
        Connection prestada = mock(Connection.class, delegatesTo(conexion));
        doNothing().when(prestada).close();
        ConexionBD configuracion = mock(ConexionBD.class);
        when(configuracion.abrirConexion()).thenReturn(prestada);
        dao = new MaterialDAOImpl(configuracion);
        for (String valor : List.of(prefijo + "red", nombre, prefijo + "aro")) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO material (nombre) VALUES (?)")) {
                sentencia.setString(1, valor);
                sentencia.executeUpdate();
            }
        }
    }

    @AfterEach
    void revertirSoloMisDatos() throws SQLException {
        if (conexion != null) {
            try {
                conexion.rollback();
            } finally {
                conexion.close();
            }
        }
    }

    @Test
    void listaOrdenadaSinExigirCatalogoVacio() throws SQLException {
        ArrayList<String> esperado = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT nombre FROM material ORDER BY nombre");
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                esperado.add(resultado.getString("nombre"));
            }
        }
        assertEquals(esperado, dao.listar());
        ArrayList<String> propios = new ArrayList<>();
        for (String valor : dao.listar()) {
            if (valor.startsWith(prefijo)) {
                propios.add(valor);
            }
        }
        assertEquals(List.of(prefijo + "aro", nombre, prefijo + "red"), propios);
    }

    @Test
    void existente() {
        assertTrue(dao.existe(nombre));
    }

    @Test
    void inexistente() {
        assertFalse(dao.existe(prefijo + "ausente"));
    }

    @Test
    void nullNoExiste() {
        assertFalse(dao.existe(null));
    }

    @Test
    void mayusculasNoSonEquivalentes() {
        assertFalse(dao.existe(prefijo + "BALON"));
    }

    @Test
    void tildesNoSonEquivalentes() {
        assertFalse(dao.existe(prefijo + "balón"));
    }

    @Test
    void espaciosNoSonEquivalentes() {
        assertFalse(dao.existe(" " + nombre));
        assertFalse(dao.existe(nombre + " "));
        assertFalse(dao.existe(prefijo + "ba lon"));
    }

    @Test
    void nombreAlmacenadoConTildeMayusculaYEspacioSeConserva() throws SQLException {
        String variante = prefijo + "Balón ";
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "UPDATE material SET nombre = ? WHERE nombre = ?")) {
            sentencia.setString(1, variante);
            sentencia.setString(2, nombre);
            assertEquals(1, sentencia.executeUpdate());
        }
        assertTrue(dao.existe(variante));
        assertFalse(dao.existe(nombre));
        assertFalse(dao.existe(prefijo + "Balón"));
        assertTrue(dao.listar().contains(variante));
    }
}
