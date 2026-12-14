package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.dao.EjercicioArchivoDAO;
import com.volleycoach.modelo.dao.EjercicioDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.InputStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IntercambioEjerciciosServiceTest {

    private EjercicioArchivoDAO archivoDAO;
    private EjercicioDAO ejercicioDAO;
    private ArchivoEjerciciosService validacion;
    private IntercambioEjerciciosService servicio;

    private static final int ENTRENADOR_ID = 1;
    private static final int TAMANO_MAXIMO = 1024 * 1024;

    @BeforeEach
    void preparar() {

        archivoDAO = mock(EjercicioArchivoDAO.class);
        ejercicioDAO = mock(EjercicioDAO.class);
        validacion = mock(ArchivoEjerciciosService.class);

        servicio = new IntercambioEjerciciosService(
                archivoDAO, ejercicioDAO, validacion);
    }

    // Genera una lista para comprobar los limites.
    private ArrayList<Ejercicio> generarEjercicios(int cantidad) {

        ArrayList<Ejercicio> ejercicios = new ArrayList<>();

        for (int i = 0; i < cantidad; i++) {
            ejercicios.add(new Ejercicio());
        }

        return ejercicios;
    }

    // PRUEBA 1: Permite exportar 100 ejercicios.
    @Test
    void permiteExportarCienEjercicios() {

        when(ejercicioDAO.listarPorEntrenador(ENTRENADOR_ID))
                .thenReturn(generarEjercicios(100));

        byte[] contenido = new byte[100];

        when(archivoDAO.escribir(any(ArchivoEjerciciosDTO.class)))
                .thenReturn(contenido);

        assertArrayEquals(
                contenido, servicio.exportar(ENTRENADOR_ID));
    }

    // PRUEBA 2: Rechaza exportar 101 ejercicios.
    @Test
    void rechazaExportarCientoUnEjercicios() {

        when(ejercicioDAO.listarPorEntrenador(ENTRENADOR_ID))
                .thenReturn(generarEjercicios(101));

        assertThrows(ArchivoException.class,
                () -> servicio.exportar(ENTRENADOR_ID));

        verifyNoInteractions(archivoDAO);
    }

    // PRUEBA 3: Permite exportar exactamente 1 MiB.
    @Test
    void permiteExportarTamanoMaximo() {

        when(ejercicioDAO.listarPorEntrenador(ENTRENADOR_ID))
                .thenReturn(generarEjercicios(1));

        when(archivoDAO.escribir(any(ArchivoEjerciciosDTO.class)))
                .thenReturn(new byte[TAMANO_MAXIMO]);

        assertEquals(TAMANO_MAXIMO,
                servicio.exportar(ENTRENADOR_ID).length);
    }

    // PRUEBA 4: Rechaza exportaciones demasiado grandes.
    @Test
    void rechazaExportacionDemasiadoGrande() {

        when(ejercicioDAO.listarPorEntrenador(ENTRENADOR_ID))
                .thenReturn(generarEjercicios(1));

        when(archivoDAO.escribir(any(ArchivoEjerciciosDTO.class)))
                .thenReturn(new byte[TAMANO_MAXIMO + 1]);

        assertThrows(ArchivoException.class,
                () -> servicio.exportar(ENTRENADOR_ID));
    }

    // PRUEBA 5: Rechaza archivos vacios.
    @Test
    void rechazaArchivoVacio() {

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "ejercicios.json",
                "application/json",
                new byte[0]);

        assertThrows(ArchivoException.class,
                () -> servicio.importar(ENTRENADOR_ID, archivo));

        verifyNoInteractions(archivoDAO, ejercicioDAO);
    }

    // PRUEBA 6: Rechaza archivos con otra extension.
    @Test
    void rechazaExtensionIncorrecta() {

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "ejercicios.txt",
                "text/plain",
                new byte[100]);

        assertThrows(ArchivoException.class,
                () -> servicio.importar(ENTRENADOR_ID, archivo));

        verifyNoInteractions(archivoDAO, ejercicioDAO);
    }

    // PRUEBA 7: Rechaza importaciones superiores a 1 MiB.
    @Test
    void rechazaImportacionDemasiadoGrande() {

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "ejercicios.json",
                "application/json",
                new byte[TAMANO_MAXIMO + 1]);

        assertThrows(MaxUploadSizeExceededException.class,
                () -> servicio.importar(ENTRENADOR_ID, archivo));

        verifyNoInteractions(archivoDAO, ejercicioDAO);
    }

    // PRUEBA 8: Valida antes de guardar el lote.
    @Test
    void importaEjerciciosCorrectamente() {

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "ejercicios.json",
                "application/json",
                new byte[TAMANO_MAXIMO]);

        ArchivoEjerciciosDTO dto = new ArchivoEjerciciosDTO();

        dto.setVersion(1);
        dto.setEjercicios(generarEjercicios(100));

        when(archivoDAO.leer(any(InputStream.class)))
                .thenReturn(dto);

        when(ejercicioDAO.guardarLote(
                ENTRENADOR_ID, dto.getEjercicios()))
                .thenReturn(100);

        assertEquals(100,
                servicio.importar(ENTRENADOR_ID, archivo));

        var orden = inOrder(archivoDAO, validacion, ejercicioDAO);

        orden.verify(archivoDAO).leer(any(InputStream.class));
        orden.verify(validacion).validarImportacion(dto);
        orden.verify(ejercicioDAO).guardarLote(
                ENTRENADOR_ID, dto.getEjercicios());
    }
}