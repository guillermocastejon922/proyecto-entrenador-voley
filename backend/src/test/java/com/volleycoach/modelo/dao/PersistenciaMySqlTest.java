package com.volleycoach.modelo.dao;

import com.volleycoach.dto.ArchivoEntrenamientoDTO;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
    private EntrenamientoDAO sesiones;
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
        sesiones = new EntrenamientoDAOImpl(conexionBD);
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
        ejecutar("DELETE FROM entrenamiento WHERE entrenador_id IN "
                + "(SELECT id FROM entrenador WHERE email IN (?, ?))", emailA, emailB);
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

    @Test
    void loteInsertaFilasNuevasConRelacionesYPropietario() {
        int propietario = cuentaA.getId();
        Ejercicio original = ejercicios.guardar(propietario, nuevoEjercicio());
        Ejercicio primero = nuevoEjercicioConRelaciones();
        primero.setId(original.getId());
        Ejercicio segundo = nuevoEjercicio();
        segundo.setTitulo("Segundo del lote");
        assertEquals(2, ejercicios.guardarLote(propietario, new ArrayList<>(List.of(primero, segundo))));
        assertNotNull(primero.getId());
        assertNotEquals(original.getId(), primero.getId());
        assertNotEquals(primero.getId(), segundo.getId());
        assertEquals(3, ejercicios.listarPorEntrenador(propietario).size());
        assertTrue(ejercicios.listarPorEntrenador(cuentaB.getId()).isEmpty());
        assertTrue(ejercicios.buscarPorId(propietario, original.getId()).getMaterial().isEmpty());
        Ejercicio leido = ejercicios.buscarPorId(propietario, primero.getId());
        assertEquals(Set.of("RECEPCION", "SAQUE"), Set.copyOf(leido.getObjetivos()));
        assertEquals(materialPrueba, leido.getMaterial().getFirst().getNombre());
        assertEquals(4, leido.getMaterial().getFirst().getCantidad());
    }

    @Test
    void loteReviertePrimeraFilaYRelacionesSiFallaLaSegunda() throws SQLException {
        Ejercicio primero = nuevoEjercicioConRelaciones();
        primero.setId(99);
        Ejercicio segundo = nuevoEjercicio();
        segundo.getMaterial().add(new MaterialEjercicio(materialPrueba + " ", 1));
        int propietario = cuentaA.getId();
        assertThrows(AccesoDatosException.class,
                () -> ejercicios.guardarLote(propietario, new ArrayList<>(List.of(primero, segundo))));
        assertEquals(99, primero.getId());
        assertNull(segundo.getId());
        assertEquals(0, contar("SELECT COUNT(*) FROM ejercicio WHERE entrenador_id = ?", propietario));
        assertEquals(0, contar("SELECT COUNT(*) FROM ejercicio_material WHERE material_nombre = ?", materialPrueba));
    }

    @Test
    void sesionReconstruyeOrdenAtributosYCopiasConVariasRelaciones() throws SQLException {
        Ejercicio primero = nuevoEjercicioConRelaciones();
        primero.getMaterial().add(new MaterialEjercicio("balon", 2));
        Ejercicio segundo = nuevoEjercicio();
        segundo.setTitulo("Segundo");
        segundo.setTipo("GLOBAL");
        segundo.setJugadoresMaximos(8);
        segundo.setDuracionMinutos(17);
        Entrenamiento entrada = nuevaSesion(primero, segundo);
        int propietario = cuentaA.getId();

        assertTrue(sesiones.listarPorEntrenador(propietario).isEmpty());
        Entrenamiento guardado = sesiones.guardar(propietario, entrada);
        assertNotNull(guardado.getId());
        assertNull(entrada.getId());
        assertNull(primero.getId());
        for (Entrenamiento leido : List.of(guardado, sesiones.buscarPorId(propietario, guardado.getId()),
                sesiones.listarPorEntrenador(propietario).getFirst())) {
            assertEquals(guardado.getId(), leido.getId());
            assertEquals(entrada.getTitulo(), leido.getTitulo());
            assertEquals(entrada.getFecha(), leido.getFecha());
            assertEquals(entrada.getObjetivos(), leido.getObjetivos());
            assertEquals(29, leido.getDuracionTotal());
            assertEquals(2, leido.getEjercicios().size());
            Ejercicio copia = leido.getEjercicios().getFirst();
            assertNotNull(copia.getId());
            assertEquals(primero.getTitulo(), copia.getTitulo());
            assertEquals(primero.getDescripcion(), copia.getDescripcion());
            assertEquals("ANALITICO", copia.getTipo());
            assertEquals(12, copia.getDuracionMinutos());
            assertEquals(2, copia.getJugadoresMinimos());
            assertNull(copia.getJugadoresMaximos());
            assertEquals(Set.of("RECEPCION", "SAQUE"), Set.copyOf(copia.getObjetivos()));
            assertEquals(2, copia.getMaterial().size());
            assertTrue(copia.getMaterial().stream().anyMatch(material ->
                    "balon".equals(material.getNombre()) && material.getCantidad() == 2));
            assertTrue(copia.getMaterial().stream().anyMatch(material ->
                    materialPrueba.equals(material.getNombre()) && material.getCantidad() == 4));
            assertEquals(segundo.getTitulo(), leido.getEjercicios().getLast().getTitulo());
            assertEquals(8, leido.getEjercicios().getLast().getJugadoresMaximos());
            assertTrue(leido.getEjercicios().getLast().getMaterial().isEmpty());
        }
        assertEquals(1, contar("SELECT COUNT(*) FROM entrenamiento_ejercicio "
                + "WHERE entrenamiento_id = ? AND posicion = 0", guardado.getId()));
        assertEquals(1, contar("SELECT COUNT(*) FROM entrenamiento_ejercicio "
                + "WHERE entrenamiento_id = ? AND posicion = 1", guardado.getId()));
    }

    @Test
    void edicionAisladaReordenaCopiasYAdmiteContenidoIdentico() {
        int propietario = cuentaA.getId();
        int ajeno = cuentaB.getId();
        Ejercicio biblioteca = ejercicios.guardar(propietario, nuevoEjercicioConRelaciones());
        Ejercicio otro = nuevoEjercicio();
        otro.setTitulo("Segundo");
        Entrenamiento entrada = nuevaSesion(biblioteca, otro);
        Entrenamiento primera = sesiones.guardar(propietario, entrada);
        Entrenamiento segunda = sesiones.guardar(propietario, entrada);
        int primeraCopia = primera.getEjercicios().getFirst().getId();
        assertNotEquals(primeraCopia, segunda.getEjercicios().getFirst().getId());
        assertTrue(sesiones.listarPorEntrenador(ajeno).isEmpty());
        assertNull(sesiones.buscarPorId(ajeno, primera.getId()));
        assertFalse(sesiones.actualizar(ajeno, primera));
        assertFalse(sesiones.eliminar(ajeno, primera.getId()));
        assertTrue(sesiones.actualizar(propietario, primera));

        primera.getEjercicios().getFirst().setTitulo("Adaptado");
        primera.setEjercicios(new ArrayList<>(primera.getEjercicios().reversed()));
        assertTrue(sesiones.actualizar(propietario, primera));
        Entrenamiento leida = sesiones.buscarPorId(propietario, primera.getId());
        assertEquals(primera.getId(), leida.getId());
        assertEquals(List.of("Segundo", "Adaptado"),
                leida.getEjercicios().stream().map(Ejercicio::getTitulo).toList());
        assertNotEquals(primeraCopia, leida.getEjercicios().getLast().getId());
        assertEquals(biblioteca.getTitulo(), sesiones.buscarPorId(propietario, segunda.getId())
                .getEjercicios().getFirst().getTitulo());
        assertEquals(biblioteca.getTitulo(), ejercicios.buscarPorId(propietario, biblioteca.getId()).getTitulo());

        assertTrue(ejercicios.eliminar(propietario, biblioteca.getId()));
        assertEquals(biblioteca.getTitulo(), sesiones.buscarPorId(propietario, segunda.getId())
                .getEjercicios().getFirst().getTitulo());
        assertEquals("Adaptado", sesiones.buscarPorId(propietario, primera.getId())
                .getEjercicios().getLast().getTitulo());
    }

    @Test
    void fallosDeHijosRevierteAltaYConservaLaSesionAnteriorEnEdicion() throws SQLException {
        int propietario = cuentaA.getId();
        Ejercicio incorrecto = nuevoEjercicio();
        incorrecto.getMaterial().add(new MaterialEjercicio(materialPrueba, 0));
        Entrenamiento entrada = nuevaSesion(nuevoEjercicioConRelaciones(), incorrecto);
        assertThrows(AccesoDatosException.class, () -> sesiones.guardar(propietario, entrada));
        assertNull(entrada.getId());
        assertNull(entrada.getEjercicios().getFirst().getId());
        assertTrue(sesiones.listarPorEntrenador(propietario).isEmpty());
        assertEquals(0, contar("SELECT COUNT(*) FROM entrenamiento_material WHERE material_nombre = ?", materialPrueba));

        Entrenamiento anterior = sesiones.guardar(propietario, nuevaSesion(nuevoEjercicioConRelaciones()));
        entrada.setId(anterior.getId());
        entrada.setTitulo("La edición debe revertirse");
        assertThrows(AccesoDatosException.class, () -> sesiones.actualizar(propietario, entrada));
        Entrenamiento leida = sesiones.buscarPorId(propietario, anterior.getId());
        assertEquals(anterior.getTitulo(), leida.getTitulo());
        assertEquals(1, leida.getEjercicios().size());
        Ejercicio copia = leida.getEjercicios().getFirst();
        assertEquals(anterior.getEjercicios().getFirst().getId(), copia.getId());
        assertEquals(Set.of("RECEPCION", "SAQUE"), Set.copyOf(copia.getObjetivos()));
        assertEquals(materialPrueba, copia.getMaterial().getFirst().getNombre());
        assertEquals(4, copia.getMaterial().getFirst().getCantidad());
    }

    @Test
    void cascadasDeSesionConservanBibliotecaYCatalogosYRechazanVariantes() throws SQLException {
        int propietario = cuentaA.getId();
        Ejercicio ej = ejercicios.guardar(propietario, nuevoEjercicioConRelaciones());
        Entrenamiento creado = sesiones.guardar(propietario, nuevaSesion(ej));
        int copia = creado.getEjercicios().getFirst().getId();
        assertTrue(sesiones.eliminar(propietario, creado.getId()));
        assertFalse(sesiones.eliminar(propietario, creado.getId()));
        assertFalse(sesiones.actualizar(propietario, creado));
        assertNull(sesiones.buscarPorId(propietario, creado.getId()));
        assertEquals(0, contar("SELECT COUNT(*) FROM entrenamiento_ejercicio WHERE id = ?", copia));
        assertEquals(0, contar("SELECT COUNT(*) FROM entrenamiento_objetivo WHERE entrenamiento_ejercicio_id = ?", copia));
        assertEquals(0, contar("SELECT COUNT(*) FROM entrenamiento_material WHERE entrenamiento_ejercicio_id = ?", copia));
        assertNotNull(ejercicios.buscarPorId(propietario, ej.getId()));
        assertEquals(1, contar("SELECT COUNT(*) FROM material WHERE nombre = ?", materialPrueba));
        assertEquals(1, contar("SELECT COUNT(*) FROM objetivo WHERE codigo = ?", "SAQUE"));

        for (String nombre : List.of("BALON", "balón", "balon ", "inexistente-" + token)) {
            Ejercicio invalido = nuevoEjercicio();
            invalido.getMaterial().add(new MaterialEjercicio(nombre, 1));
            assertThrows(AccesoDatosException.class, () -> sesiones.guardar(propietario, nuevaSesion(invalido)));
        }
        Ejercicio objetivoInvalido = nuevoEjercicio();
        objetivoInvalido.setObjetivos(new ArrayList<>(List.of("SAQUE ")));
        assertThrows(AccesoDatosException.class, () -> sesiones.guardar(propietario, nuevaSesion(objetivoInvalido)));
        assertThrows(AccesoDatosException.class, () -> sesiones.guardar(-1, nuevaSesion(nuevoEjercicio())));
        assertTrue(sesiones.listarPorEntrenador(propietario).isEmpty());
    }

    @Test
    void importarDosVecesCreaClavesNuevasYUsaSoloElPropietarioDelServicio() {
        int origen = cuentaA.getId();
        int importador = cuentaB.getId();
        Entrenamiento original = sesiones.guardar(origen, nuevaSesion(nuevoEjercicioConRelaciones()));
        EntrenamientoArchivoDAO archivos = new EntrenamientoArchivoDAOImpl();
        ArchivoEntrenamientoDTO dto = new ArchivoEntrenamientoDTO();
        dto.setVersion(1);
        dto.setEntrenamiento(original);
        int originalId = original.getId();
        int originalCopia = original.getEjercicios().getFirst().getId();
        String exportado = new String(archivos.escribir(dto), StandardCharsets.UTF_8);
        assertEquals(originalId, original.getId());
        assertEquals(originalCopia, original.getEjercicios().getFirst().getId());
        String alterado = exportado.replace("\"entrenamiento\":{",
                "\"entrenamiento\":{\"id\":" + originalId + ",\"entrenador_id\":" + origen + ",")
                .replace("\"ejercicios\":[{", "\"ejercicios\":[{\"id\":"
                        + originalCopia + ",\"entrenadorId\":" + origen + ",");
        assertNotEquals(exportado, alterado);
        ArrayList<Entrenamiento> importadas = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Entrenamiento leido = archivos.leer(new ByteArrayInputStream(
                    alterado.getBytes(StandardCharsets.UTF_8))).getEntrenamiento();
            assertNull(leido.getId());
            assertNull(leido.getEjercicios().getFirst().getId());
            importadas.add(sesiones.guardar(importador, leido));
        }
        assertEquals(2, sesiones.listarPorEntrenador(importador).size());
        assertEquals(1, sesiones.listarPorEntrenador(origen).size());
        assertNotEquals(importadas.getFirst().getId(), importadas.getLast().getId());
        assertNotEquals(importadas.getFirst().getEjercicios().getFirst().getId(),
                importadas.getLast().getEjercicios().getFirst().getId());
        for (Entrenamiento importada : importadas) {
            assertNotEquals(originalId, importada.getId());
            assertNotEquals(originalCopia, importada.getEjercicios().getFirst().getId());
            assertNull(sesiones.buscarPorId(origen, importada.getId()));
            assertEquals(original.getFecha(), importada.getFecha());
            assertEquals(original.getObjetivos(), importada.getObjetivos());
            assertEquals(4, importada.getEjercicios().getFirst().getMaterial().getFirst().getCantidad());
        }
        assertEquals(originalCopia, sesiones.buscarPorId(origen, originalId).getEjercicios().getFirst().getId());
    }

    private Entrenamiento nuevaSesion(Ejercicio... copias) {
        Entrenamiento sesion = new Entrenamiento();
        sesion.setTitulo("Sesión de recepción");
        sesion.setFecha(LocalDate.of(2026, 12, 11));
        sesion.setObjetivos("Recepción y saque");
        sesion.setEjercicios(new ArrayList<>(List.of(copias)));
        return sesion;
    }

    private Ejercicio nuevoEjercicioConRelaciones() {
        Ejercicio ejercicio = nuevoEjercicio();
        ejercicio.getObjetivos().add("RECEPCION");
        ejercicio.getMaterial().add(new MaterialEjercicio(materialPrueba, 4));
        return ejercicio;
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
