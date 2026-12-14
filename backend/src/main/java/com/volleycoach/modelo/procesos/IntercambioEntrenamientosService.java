package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.ArchivoEntrenamientoDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.excepciones.DatosInvalidosException;
import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.dao.EntrenamientoArchivoDAO;

import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;

@Service
public class IntercambioEntrenamientosService {

    private static final long TAMANO_MAXIMO = 1024 * 1024;

    private final EntrenamientoArchivoDAO archivoDAO;
    private final EntrenamientoService entrenamientoService;
    private final Validator validator;

    public IntercambioEntrenamientosService(
            EntrenamientoArchivoDAO archivoDAO,
            EntrenamientoService entrenamientoService,
            Validator validator) {

        this.archivoDAO = archivoDAO;
        this.entrenamientoService = entrenamientoService;
        this.validator = validator;
    }

    // Exportamos un entrenamiento propio.
    public byte[] exportar(int entrenadorId, int entrenamientoId) {

        Entrenamiento entrenamiento = entrenamientoService.buscar(
                entrenadorId, entrenamientoId);

        if (entrenamiento == null) {
            return null;
        }

        ArchivoEntrenamientoDTO archivo = new ArchivoEntrenamientoDTO();

        archivo.setVersion(1);
        archivo.setEntrenamiento(entrenamiento);

        validarArchivo(archivo);

        byte[] contenido = archivoDAO.escribir(archivo);

        if (contenido.length > TAMANO_MAXIMO) {

            throw new ArchivoException(
                    "El entrenamiento exportado supera 1 MiB.");
        }

        return contenido;
    }

    // Importamos un entrenamiento nuevo.
    public Entrenamiento importar(
            int entrenadorId, MultipartFile fichero) {

        if (fichero == null || fichero.isEmpty()) {

            throw new ArchivoException(
                    "El archivo esta vacio.");
        }

        if (fichero.getSize() > TAMANO_MAXIMO) {

            throw new MaxUploadSizeExceededException(
                    TAMANO_MAXIMO);
        }

        String nombre = fichero.getOriginalFilename();

        if (nombre == null
                || !nombre.toLowerCase(Locale.ROOT)
                        .endsWith(".json")) {

            throw new ArchivoException(
                    "Solo se admiten archivos JSON.");
        }

        ArchivoEntrenamientoDTO archivo;

        try (InputStream entrada = fichero.getInputStream()) {

            archivo = archivoDAO.leer(entrada);

        } catch (IOException e) {

            throw new ArchivoException(
                    "No se ha podido leer el archivo.", e);
        }

        validarArchivo(archivo);

        // Reutilizamos el servicio existente.
        // Valida las reglas de negocio y elimina los IDs.
        // El DAO guarda toda la sesion en una transaccion.
        return entrenamientoService.crear(
                entrenadorId, archivo.getEntrenamiento());
    }

    // Comprueba la version y las validaciones del DTO.
    private void validarArchivo(
            ArchivoEntrenamientoDTO archivo) {

        if (archivo == null) {

            throw new ArchivoException(
                    "El archivo no contiene datos validos.");
        }

        Map<String, String> errores = new LinkedHashMap<>();

        for (ConstraintViolation<ArchivoEntrenamientoDTO> error : validator.validate(archivo)) {

            errores.put(
                    error.getPropertyPath().toString(),
                    error.getMessage());
        }

        if (!errores.isEmpty()) {

            throw new DatosInvalidosException(errores);
        }
    }
}