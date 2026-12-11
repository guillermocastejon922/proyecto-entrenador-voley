package com.volleycoach.modelo.dao;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import com.volleycoach.dto.ArchivoEntrenamientoDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.Entrenamiento;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class ArchivosJsonDAOTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String EJERCICIO = """
            {
              "id": {"temporal": true},
              "entrenadorId": ["ajeno"],
              "ejercicioOrigenId": "UUID",
              "titulo": "Recepción 🏐",
              "descripcion": "Primera línea\\nSegunda línea",
              "tipo": "ANALITICO",
              "objetivos": ["RECEPCION", "SAQUE"],
              "duracionMinutos": 15,
              "jugadoresMinimos": 2,
              "jugadoresMaximos": null,
              "material": [{"id": "m", "nombre": "balon", "cantidad": 2},
                           {"nombre": "red", "cantidad": 1}]
            }
            """;
    private static final String SESION = """
            {"version":1,"entrenamiento":{
              "id":["identificador ajeno"], "entrenador_id":17, "duracionTotal":500,
              "titulo":"Recepción y saque","fecha":"2026-12-11","objetivos":"Mejorar la recepción",
              "ejercicios":[%s]
            }}
            """.formatted(EJERCICIO);

    private final EjercicioArchivoDAO ejercicios = new EjercicioArchivoDAOImpl();
    private final EntrenamientoArchivoDAO sesiones = new EntrenamientoArchivoDAOImpl();

    @Test
    void ejerciciosLeeYEscribeUnoOVariosSinIdentificadores() {
        for (String lista : List.of(EJERCICIO, EJERCICIO + ","
                + EJERCICIO.replace("Recepción 🏐", "Otro").replace("\"jugadoresMaximos\": null",
                        "\"jugadoresMaximos\": 10"))) {
            FlujoPropio entrada = new FlujoPropio("{\"version\":1,\"ejercicios\":[" + lista + "]}");
            ArchivoEjerciciosDTO dto = ejercicios.leer(entrada);
            assertFalse(entrada.cerrado);
            assertEquals(1, dto.getVersion());
            assertEjercicio(dto.getEjercicios().getFirst());
            var segundoEsperado = JSON.readTree("[" + lista + "]");
            assertEquals(segundoEsperado.size(), dto.getEjercicios().size());
            dto.getEjercicios().getFirst().setId(98);

            byte[] bytes = ejercicios.escribir(dto);
            JsonNode documento = JSON.readTree(bytes);
            assertEquals(2, documento.size());
            assertEquals(1, documento.get("version").asInt());
            assertEquals(segundoEsperado.size(), documento.get("ejercicios").size());
            assertEjercicioExportado(documento.get("ejercicios").get(0));
            assertTrue(new String(bytes, StandardCharsets.UTF_8).contains("Recepción"));
            assertEquals(98, dto.getEjercicios().getFirst().getId());

            ArchivoEjerciciosDTO vuelta = ejercicios.leer(new ByteArrayInputStream(bytes));
            assertEjercicio(vuelta.getEjercicios().getFirst());
            assertEquals(documento, JSON.readTree(ejercicios.escribir(vuelta)));
            if (vuelta.getEjercicios().size() == 2) {
                assertEquals(10, vuelta.getEjercicios().getLast().getJugadoresMaximos());
            }
        }
    }

    @Test
    void exportacionVaciaEsUnaListaYPuedeLeerse() {
        ArchivoEjerciciosDTO dto = new ArchivoEjerciciosDTO();
        dto.setVersion(1);
        dto.setEjercicios(new ArrayList<>());
        byte[] bytes = ejercicios.escribir(dto);
        assertEquals(JSON.readTree("{\"version\":1,\"ejercicios\":[]}"), JSON.readTree(bytes));
        assertTrue(ejercicios.leer(new ByteArrayInputStream(bytes)).getEjercicios().isEmpty());
    }

    @Test
    void sesionConservaFechaObjetivosYCopiasYOmiteDatosDePersistencia() {
        FlujoPropio flujo = new FlujoPropio(SESION);
        ArchivoEntrenamientoDTO dto = sesiones.leer(flujo);
        assertFalse(flujo.cerrado);
        assertEquals(1, dto.getVersion());
        assertSesion(dto.getEntrenamiento());
        assertNull(dto.getEntrenamiento().getId());

        dto.getEntrenamiento().setId(97);
        dto.getEntrenamiento().getEjercicios().getFirst().setId(98);
        byte[] bytes = sesiones.escribir(dto);
        JsonNode documento = JSON.readTree(bytes);
        assertEquals(2, documento.size());
        assertEquals(1, documento.get("version").asInt());
        JsonNode sesion = documento.get("entrenamiento");
        assertEquals(4, sesion.size());
        assertFalse(sesion.has("duracionTotal"));
        assertFalse(sesion.has("entrenador_id"));
        assertEquals("2026-12-11", sesion.get("fecha").asString());
        assertEjercicioExportado(sesion.get("ejercicios").get(0));
        assertEquals(97, dto.getEntrenamiento().getId());
        assertEquals(98, dto.getEntrenamiento().getEjercicios().getFirst().getId());

        ArchivoEntrenamientoDTO vuelta = sesiones.leer(new ByteArrayInputStream(bytes));
        assertNull(vuelta.getEntrenamiento().getId());
        assertSesion(vuelta.getEntrenamiento());
        assertEquals(documento, JSON.readTree(sesiones.escribir(vuelta)));
    }

    @Test
    void ambasLecturasRechazanSintaxisRaizIncorrectaYContenidoExtraSinCerrarFlujo() {
        for (String incorrecto : List.of("", "null", "[]", "1", "\"texto\"", "{}", "{malformado",
                "{\"version\":1,\"ejercicios\":[]}", SESION + " {}")) {
            FlujoPropio entrada = new FlujoPropio(incorrecto);
            assertThrows(ArchivoException.class, () -> sesiones.leer(entrada), incorrecto);
            assertFalse(entrada.cerrado);
        }
        for (String incorrecto : List.of("", "null", "[]", "true", "{}", "{malformado", SESION,
                "{\"version\":1,\"ejercicios\":{}}", "{\"version\":1,\"ejercicios\":[1]}",
                "{\"version\":1,\"ejercicios\":[]} true",
                "{\"version\":1,\"ejercicios\":[" + EJERCICIO.replace("\"cantidad\": 2",
                        "\"cantidad\": \"2\"") + "]}")) {
            FlujoPropio entrada = new FlujoPropio(incorrecto);
            assertThrows(ArchivoException.class, () -> ejercicios.leer(entrada), incorrecto);
            assertFalse(entrada.cerrado);
        }
    }

    @Test
    void fechaIsoEsEstrictaYConservaCausaDeUnaFechaImposible() {
        for (String fecha : List.of("11/12/2026", "2026-2-01", "2026-12-11T00:00:00")) {
            assertThrows(ArchivoException.class,
                    () -> sesiones.leer(new FlujoPropio(SESION.replace("2026-12-11", fecha))));
        }
        ArchivoException error = assertThrows(ArchivoException.class,
                () -> sesiones.leer(new FlujoPropio(SESION.replace("2026-12-11", "2026-02-29"))));
        assertNotNull(error.getCause());
    }

    @Test
    void fallosDeFlujoConservanCausaYElFlujoSigueAbierto() {
        FlujoAveriado lecturaEjercicios = new FlujoAveriado();
        FlujoAveriado lecturaSesiones = new FlujoAveriado();
        assertFalloFlujo(lecturaEjercicios,
                assertThrows(ArchivoException.class, () -> ejercicios.leer(lecturaEjercicios)));
        assertFalloFlujo(lecturaSesiones,
                assertThrows(ArchivoException.class, () -> sesiones.leer(lecturaSesiones)));
        byte[] bytesInvalidos = "{\"version\":1,\"ejercicios\":[],\"x\":\"".getBytes(StandardCharsets.UTF_8);
        byte[] rotos = java.util.Arrays.copyOf(bytesInvalidos, bytesInvalidos.length + 3);
        rotos[bytesInvalidos.length] = (byte) 0xC3;
        rotos[bytesInvalidos.length + 1] = '"';
        rotos[bytesInvalidos.length + 2] = '}';
        assertNotNull(assertThrows(ArchivoException.class,
                () -> ejercicios.leer(new ByteArrayInputStream(rotos))).getCause());
    }

    private void assertSesion(Entrenamiento sesion) {
        assertEquals("Recepción y saque", sesion.getTitulo());
        assertEquals(LocalDate.of(2026, 12, 11), sesion.getFecha());
        assertEquals("Mejorar la recepción", sesion.getObjetivos());
        assertEquals(15, sesion.getDuracionTotal());
        assertEquals(1, sesion.getEjercicios().size());
        assertEjercicio(sesion.getEjercicios().getFirst());
    }

    private void assertEjercicio(Ejercicio ejercicio) {
        assertNull(ejercicio.getId());
        assertEquals("Recepción 🏐", ejercicio.getTitulo());
        assertEquals("Primera línea\nSegunda línea", ejercicio.getDescripcion());
        assertEquals("ANALITICO", ejercicio.getTipo());
        assertEquals(List.of("RECEPCION", "SAQUE"), ejercicio.getObjetivos());
        assertEquals(15, ejercicio.getDuracionMinutos());
        assertEquals(2, ejercicio.getJugadoresMinimos());
        assertNull(ejercicio.getJugadoresMaximos());
        assertEquals(2, ejercicio.getMaterial().size());
        assertEquals("balon", ejercicio.getMaterial().getFirst().getNombre());
        assertEquals(2, ejercicio.getMaterial().getFirst().getCantidad());
        assertEquals("red", ejercicio.getMaterial().getLast().getNombre());
        assertEquals(1, ejercicio.getMaterial().getLast().getCantidad());
    }

    private void assertEjercicioExportado(JsonNode ejercicio) {
        assertEquals(8, ejercicio.size());
        assertTrue(ejercicio.get("jugadoresMaximos").isNull());
        assertEquals(2, ejercicio.get("material").get(0).size());
        assertFalse(ejercicio.has("id"));
        assertFalse(ejercicio.has("entrenadorId"));
        assertFalse(ejercicio.has("ejercicioOrigenId"));
    }

    private void assertFalloFlujo(FlujoAveriado entrada, ArchivoException excepcion) {
        Throwable causa = excepcion;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        assertSame(entrada.fallo, causa);
        assertFalse(entrada.cerrado);
    }

    private static class FlujoPropio extends ByteArrayInputStream {
        boolean cerrado;

        FlujoPropio(String texto) {
            super(texto.getBytes(StandardCharsets.UTF_8));
        }

        @Override
        public void close() {
            cerrado = true;
        }
    }

    private static class FlujoAveriado extends InputStream {
        final IOException fallo = new IOException("Lectura interrumpida");
        boolean cerrado;

        @Override
        public int read() throws IOException {
            throw fallo;
        }

        @Override
        public void close() {
            cerrado = true;
        }
    }
}
