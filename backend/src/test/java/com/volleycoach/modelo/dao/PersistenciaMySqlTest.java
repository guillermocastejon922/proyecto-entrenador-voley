package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import java.net.URI;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

/** Requiere el esquema instalado previamente; solo elimina sus propios datos. */
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
class PersistenciaMySqlTest {

    // Hash BCrypt ficticio válido; el DAO no lo calcula ni verifica.
    private static final String HASH_PRUEBA =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private final String token = UUID.randomUUID().toString();
    private final String emailA = "ad-a-" + token + "@example.invalid";
    private final String emailB = "ad-b-" + token + "@example.invalid";
    private final String materialPrueba = "AD_TEST_" + token;
    private ConexionBD conexionBD;
    private EntrenadorDAO entrenadores;
    private EjercicioDAO ejercicios;
    private Entrenador cuentaA;
    private Entrenador cuentaB;

    @BeforeAll
    static void comprobarDestino() {
        String url = System.getenv("DB_URL");
        assertNotNull(url, "Falta DB_URL.");
        assertTrue(url.startsWith("jdbc:mysql://"), "Las pruebas requieren MySQL.");
        URI destino = URI.create(url.substring("jdbc:".length()));
        assertEquals("/volleycoach_test", destino.getPath(),
                "Las pruebas solo pueden usar volleycoach_test.");
        assertNotNull(System.getenv("DB_USER"), "Falta DB_USER.");
        assertNotNull(System.getenv("DB_PASSWORD"), "Falta DB_PASSWORD.");
    }

    @BeforeEach
    void prepararDatos() throws SQLException {
        conexionBD = new ConexionBD() {
            @Override
            public Connection abrirConexion() throws SQLException {
                Connection conexion = super.abrirConexion();
                if (!"volleycoach_test".equals(conexion.getCatalog())) {
                    conexion.close();
                    throw new SQLException("El catálogo activo debe ser volleycoach_test.");
                }
                return conexion;
            }
        };
        entrenadores = new EntrenadorDAOImpl(conexionBD);
        ejercicios = new EjercicioDAOImpl(conexionBD);
        cuentaA = entrenadores.guardar(nuevaCuenta(emailA));
        cuentaB = entrenadores.guardar(nuevaCuenta(emailB));
        ejecutar("INSERT INTO material (nombre) VALUES (?)", materialPrueba);
    }

    @AfterEach
    void limpiarSoloDatosPropios() throws SQLException {
        if (conexionBD == null) {
            return;
        }
        // También limpia un alta confirmada cuyo cierre de conexión hubiese fallado.
        ejecutar("DELETE FROM ejercicio WHERE entrenador_id IN "
                + "(SELECT id FROM entrenador WHERE email IN (?, ?))", emailA, emailB);
        ejecutar("DELETE FROM entrenador WHERE email IN (?, ?)", emailA, emailB);
        ejecutar("DELETE FROM material WHERE nombre = ?", materialPrueba);
    }

    @Test
    void altaBusquedaYEmailDuplicado() {
        assertNotNull(cuentaA.getId());
        Entrenador leido = entrenadores.buscarPorEmail(emailA);
        assertEquals(cuentaA.getId(), leido.getId());
        assertEquals("Entrenador de prueba", leido.getNombre());
        assertEquals(HASH_PRUEBA, leido.getPasswordHash());
        assertEquals(emailA, entrenadores.buscarPorId(cuentaA.getId()).getEmail());
        assertNull(entrenadores.buscarPorEmail("ausente-" + token + "@example.invalid"));
        Entrenador duplicado = nuevaCuenta(emailA);
        assertThrows(EmailDuplicadoException.class, () -> entrenadores.guardar(duplicado));
        assertNull(duplicado.getId());
    }

    @Test
    void reconstruyeRelacionesYNullDesdeUnaConexionNueva() {
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.getObjetivos().add("RECEPCION");
        ejercicio.getMaterial().add(new MaterialEjercicio(materialPrueba, 4));
        ejercicios.guardar(cuentaA.getId(), ejercicio);

        Ejercicio leido = new EjercicioDAOImpl(conexionBD)
                .buscarPorId(cuentaA.getId(), ejercicio.getId());

        assertEquals(ejercicio.getTitulo(), leido.getTitulo());
        assertEquals(ejercicio.getDescripcion(), leido.getDescripcion());
        assertEquals("ANALITICO", leido.getTipo());
        assertEquals(12, leido.getDuracionMinutos());
        assertEquals(2, leido.getJugadoresMinimos());
        assertNull(leido.getJugadoresMaximos());
        assertEquals(Set.of("SAQUE", "RECEPCION"), Set.copyOf(leido.getObjetivos()));
        assertEquals(1, leido.getMaterial().size());
        assertEquals(materialPrueba, leido.getMaterial().get(0).getNombre());
        assertEquals(4, leido.getMaterial().get(0).getCantidad());
    }

    @Test
    void materialVacioYActualizacionIdenticaOModificada() {
        Ejercicio ejercicio = ejercicios.guardar(cuentaA.getId(), nuevoEjercicio());
        assertTrue(ejercicios.actualizar(cuentaA.getId(), ejercicio));
        assertTrue(ejercicios.buscarPorId(cuentaA.getId(), ejercicio.getId()).getMaterial().isEmpty());

        ejercicio.setTitulo("Título modificado");
        ejercicio.setJugadoresMaximos(8);
        ejercicio.setObjetivos(new ArrayList<>());
        ejercicio.getObjetivos().add("DEFENSA");
        ejercicio.getMaterial().add(new MaterialEjercicio(materialPrueba, 3));
        assertTrue(ejercicios.actualizar(cuentaA.getId(), ejercicio));
        Ejercicio leido = ejercicios.buscarPorId(cuentaA.getId(), ejercicio.getId());
        assertEquals("Título modificado", leido.getTitulo());
        assertEquals(Integer.valueOf(8), leido.getJugadoresMaximos());
        assertEquals(Set.of("DEFENSA"), Set.copyOf(leido.getObjetivos()));
        assertEquals(3, leido.getMaterial().get(0).getCantidad());

        ejercicio.setJugadoresMaximos(null);
        ejercicio.getMaterial().clear();
        assertTrue(ejercicios.actualizar(cuentaA.getId(), ejercicio));
        leido = ejercicios.buscarPorId(cuentaA.getId(), ejercicio.getId());
        assertNull(leido.getJugadoresMaximos());
        assertTrue(leido.getMaterial().isEmpty());
    }

    @Test
    void otraCuentaNoPuedeLeerActualizarNiEliminar() {
        Ejercicio ejercicio = ejercicios.guardar(cuentaA.getId(), nuevoEjercicio());
        assertNull(ejercicios.buscarPorId(cuentaB.getId(), ejercicio.getId()));
        assertTrue(ejercicios.listarPorEntrenador(cuentaB.getId()).isEmpty());
        ejercicio.setTitulo("Cambio no autorizado");
        assertFalse(ejercicios.actualizar(cuentaB.getId(), ejercicio));
        assertFalse(ejercicios.eliminar(cuentaB.getId(), ejercicio.getId()));
        assertEquals("Saque 'por parejas'", ejercicios
                .buscarPorId(cuentaA.getId(), ejercicio.getId()).getTitulo());
        Ejercicio propioB = ejercicios.guardar(cuentaB.getId(), nuevoEjercicio());
        assertEquals(1, ejercicios.listarPorEntrenador(cuentaB.getId()).size());
        assertEquals(propioB.getId(), ejercicios.listarPorEntrenador(cuentaB.getId()).get(0).getId());
    }

    @Test
    void fkInvalidaRevierteAltaCompleta() throws SQLException {
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.getMaterial().add(new MaterialEjercicio("ausente-" + token, 1));
        assertThrows(AccesoDatosException.class, () -> ejercicios.guardar(cuentaA.getId(), ejercicio));
        assertNull(ejercicio.getId());
        assertTrue(ejercicios.listarPorEntrenador(cuentaA.getId()).isEmpty());
        assertEquals(0, contar("SELECT COUNT(*) FROM ejercicio_objetivo eo JOIN ejercicio e "
                + "ON eo.ejercicio_id = e.id WHERE e.entrenador_id = ?", cuentaA.getId()));
    }

    @Test
    void fkInvalidaEnActualizacionConservaFilaYRelacionesOriginales() {
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.getMaterial().add(new MaterialEjercicio(materialPrueba, 2));
        ejercicios.guardar(cuentaA.getId(), ejercicio);
        ejercicio.setTitulo("No debe persistir");
        ejercicio.getObjetivos().clear();
        ejercicio.getObjetivos().add("DEFENSA");
        ejercicio.getMaterial().clear();
        ejercicio.getMaterial().add(new MaterialEjercicio("ausente-" + token, 9));
        assertThrows(AccesoDatosException.class,
                () -> ejercicios.actualizar(cuentaA.getId(), ejercicio));
        Ejercicio leido = ejercicios.buscarPorId(cuentaA.getId(), ejercicio.getId());
        assertEquals("Saque 'por parejas'", leido.getTitulo());
        assertEquals(Set.of("SAQUE"), Set.copyOf(leido.getObjetivos()));
        assertEquals(materialPrueba, leido.getMaterial().get(0).getNombre());
        assertEquals(2, leido.getMaterial().get(0).getCantidad());
    }

    @Test
    void eliminarBorraRelacionesYConservaCatalogos() throws SQLException {
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.getMaterial().add(new MaterialEjercicio(materialPrueba, 2));
        ejercicios.guardar(cuentaA.getId(), ejercicio);
        assertTrue(ejercicios.eliminar(cuentaA.getId(), ejercicio.getId()));
        assertFalse(ejercicios.eliminar(cuentaA.getId(), ejercicio.getId()));
        assertFalse(ejercicios.actualizar(cuentaA.getId(), ejercicio));
        assertNull(ejercicios.buscarPorId(cuentaA.getId(), ejercicio.getId()));
        assertEquals(0, contar("SELECT COUNT(*) FROM ejercicio_objetivo WHERE ejercicio_id = ?",
                ejercicio.getId()));
        assertEquals(0, contar("SELECT COUNT(*) FROM ejercicio_material WHERE ejercicio_id = ?",
                ejercicio.getId()));
        assertEquals(1, contar("SELECT COUNT(*) FROM material WHERE nombre = ?", materialPrueba));
        assertEquals(1, contar("SELECT COUNT(*) FROM objetivo WHERE codigo = ?", "SAQUE"));
    }

    private Entrenador nuevaCuenta(String email) {
        Entrenador entrenador = new Entrenador();
        entrenador.setNombre("Entrenador de prueba");
        entrenador.setEmail(email);
        entrenador.setPasswordHash(HASH_PRUEBA);
        return entrenador;
    }

    private Ejercicio nuevoEjercicio() {
        Ejercicio ejercicio = new Ejercicio();
        ejercicio.setTitulo("Saque 'por parejas'");
        ejercicio.setDescripcion("Rotación y saque hacia una zona marcada.");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setDuracionMinutos(12);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.getObjetivos().add("SAQUE");
        return ejercicio;
    }

    private void ejecutar(String sql, String... valores) throws SQLException {
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                sentencia.setString(i + 1, valores[i]);
            }
            sentencia.executeUpdate();
        }
    }

    private int contar(String sql, Object valor) throws SQLException {
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setObject(1, valor);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }
}
