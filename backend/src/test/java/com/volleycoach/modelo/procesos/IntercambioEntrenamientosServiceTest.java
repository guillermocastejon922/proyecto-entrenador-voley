package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.ArchivoEntrenamientoDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.excepciones.DatosInvalidosException;
import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import com.volleycoach.modelo.dao.EntrenamientoArchivoDAO;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IntercambioEntrenamientosServiceTest {

    private EntrenamientoArchivoDAO archivoDAO;
    private EntrenamientoService entrenamientoService;
    private IntercambioEntrenamientosService servicio;
    private ValidatorFactory factory;

    private static final int ENTRENADOR_ID = 1;
    private static final int TAMANO_MAXIMO = 1024 * 1024;

    @BeforeEach
    void preparar() {

        archivoDAO = mock(EntrenamientoArchivoDAO.class);
        entrenamientoService = mock(EntrenamientoService.class);

        factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        servicio = new IntercambioEntrenamientosService(
                archivoDAO, entrenamientoService, validator);
    }

    @AfterEach
    void cerrar() {
        factory.close();
    }

    // Generamos un ejercicio valido.
    private Ejercicio crearEjercicio() {

        Ejercicio ejercicio = new Ejercicio();

        ejercicio.setTitulo("Recepcion por parejas");
        ejercicio.setDescripcion("Practicar el control del balon por parejas.");
        ejercicio.setTipo("ANALITICO");
        ejercicio.setObjetivos(
                new ArrayList<>(List.of("RECEPCION")));
        ejercicio.setDuracionMinutos(15);
        ejercicio.setJugadoresMinimos(2);
        ejercicio.setJugadoresMaximos(12);

        MaterialEjercicio material = new MaterialEjercicio();
        material.setNombre("balon");
        material.setCantidad(6);

        ejercicio.setMaterial(
                new ArrayList<>(List.of(material)));

        return ejercicio;
    }

    // Generamos un entrenamiento con varios ejercicios.
    private Entrenamiento crearEntrenamiento(int cantidad) {

        Entrenamiento entrenamiento = new Entrenamiento();

        entrenamiento.setTitulo("Entrenamiento de prueba");
        entrenamiento.setFecha(LocalDate.of(2026, 12, 14));
        entrenamiento.setObjetivos("Mejorar la recepcion");

        ArrayList<Ejercicio> ejercicios = new ArrayList<>();

        for (int i = 0; i < cantidad; i++) {
            ejercicios.add(crearEjercicio());
        }

        entrenamiento.setEjercicios(ejercicios);

        return entrenamiento;
    }

    private ArchivoEntrenamientoDTO crearArchivo(int cantidad) {

        ArchivoEntrenamientoDTO archivo = new ArchivoEntrenamientoDTO();

        archivo.setVersion(1);
        archivo.setEntrenamiento(
                crearEntrenamiento(cantidad));

        return archivo;
    }

    private MockMultipartFile crearMultipart(int tamano) {

        return new MockMultipartFile(
                "archivo",
                "entrenamiento.json",
                "application/json",
                new byte[tamano]);
    }

    // PRUEBA 1: No exporta entrenamientos inexistentes.
    @Test
    void noExportaEntrenamientoInexistente() {

        when(entrenamientoService.buscar(ENTRENADOR_ID, 999))
                .thenReturn(null);

        assertNull(servicio.exportar(ENTRENADOR_ID, 999));

        verifyNoInteractions(archivoDAO);
    }

    // PRUEBA 2: Permite exportar veinte ejercicios.
    @Test
    void permiteExportarVeinteEjercicios() {

        when(entrenamientoService.buscar(ENTRENADOR_ID, 1))
                .thenReturn(crearEntrenamiento(20));

        when(archivoDAO.escribir(any(ArchivoEntrenamientoDTO.class)))
                .thenReturn(new byte[100]);

        assertEquals(100,
                servicio.exportar(ENTRENADOR_ID, 1).length);
    }

    // PRUEBA 3: Rechaza exportar veintiun ejercicios.
    @Test
    void rechazaExportarVeintiunEjercicios() {

        when(entrenamientoService.buscar(ENTRENADOR_ID, 1))
                .thenReturn(crearEntrenamiento(21));

        assertThrows(DatosInvalidosException.class,
                () -> servicio.exportar(ENTRENADOR_ID, 1));

        verifyNoInteractions(archivoDAO);
    }

    // PRUEBA 4: Permite exportar exactamente 1 MiB.
    @Test
    void permiteExportarTamanoMaximo() {

        when(entrenamientoService.buscar(ENTRENADOR_ID, 1))
                .thenReturn(crearEntrenamiento(1));

        when(archivoDAO.escribir(any(ArchivoEntrenamientoDTO.class)))
                .thenReturn(new byte[TAMANO_MAXIMO]);

        assertEquals(TAMANO_MAXIMO,
                servicio.exportar(ENTRENADOR_ID, 1).length);
    }

    // PRUEBA 5: Rechaza exportaciones demasiado grandes.
    @Test
    void rechazaExportacionGrande() {

        when(entrenamientoService.buscar(ENTRENADOR_ID, 1))
                .thenReturn(crearEntrenamiento(1));

        when(archivoDAO.escribir(any(ArchivoEntrenamientoDTO.class)))
                .thenReturn(new byte[TAMANO_MAXIMO + 1]);

        assertThrows(ArchivoException.class,
                () -> servicio.exportar(ENTRENADOR_ID, 1));
    }

    // PRUEBA 6: Rechaza archivos vacios.
    @Test
    void rechazaArchivoVacio() {

        assertThrows(ArchivoException.class,
                () -> servicio.importar(
                        ENTRENADOR_ID, crearMultipart(0)));

        verifyNoInteractions(archivoDAO, entrenamientoService);
    }

    // PRUEBA 7: Rechaza archivos demasiado grandes.
    @Test
    void rechazaImportacionGrande() {

        assertThrows(MaxUploadSizeExceededException.class,
                () -> servicio.importar(
                        ENTRENADOR_ID,
                        crearMultipart(TAMANO_MAXIMO + 1)));

        verifyNoInteractions(archivoDAO, entrenamientoService);
    }

    // PRUEBA 8: Rechaza versiones incompatibles.
    @Test
    void rechazaVersionIncorrecta() {

        ArchivoEntrenamientoDTO archivo = crearArchivo(1);
        archivo.setVersion(2);

        when(archivoDAO.leer(any(InputStream.class)))
                .thenReturn(archivo);

        assertThrows(DatosInvalidosException.class,
                () -> servicio.importar(
                        ENTRENADOR_ID, crearMultipart(100)));

        verifyNoInteractions(entrenamientoService);
    }

    // PRUEBA 9: Rechaza entrenamientos sin ejercicios.
    @Test
    void rechazaEntrenamientoVacio() {

        when(archivoDAO.leer(any(InputStream.class)))
                .thenReturn(crearArchivo(0));

        assertThrows(DatosInvalidosException.class,
                () -> servicio.importar(
                        ENTRENADOR_ID, crearMultipart(100)));

        verifyNoInteractions(entrenamientoService);
    }

    // PRUEBA 10: Importa veinte ejercicios y exactamente 1 MiB.
    @Test
    void importaEntrenamientoCorrectamente() {

        ArchivoEntrenamientoDTO archivo = crearArchivo(20);

        when(archivoDAO.leer(any(InputStream.class)))
                .thenReturn(archivo);

        when(entrenamientoService.crear(
                ENTRENADOR_ID, archivo.getEntrenamiento()))
                .thenReturn(archivo.getEntrenamiento());

        Entrenamiento resultado = servicio.importar(
                ENTRENADOR_ID, crearMultipart(TAMANO_MAXIMO));

        assertNotNull(resultado);
        assertEquals(20, resultado.getEjercicios().size());

        verify(entrenamientoService).crear(
                ENTRENADOR_ID, archivo.getEntrenamiento());
    }
}