package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.modelo.dao.EjercicioArchivoDAO;
import com.volleycoach.modelo.dao.EjercicioDAO;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.io.InputStream;

@Service
public class IntercambioEjerciciosService {

    private static final long TAMANO_MAXIMO = 1024 * 1024;

    private final EjercicioArchivoDAO archivoDAO;
    private final EjercicioDAO ejercicioDAO;
    private final ArchivoEjerciciosService validacion;

    public IntercambioEjerciciosService(
            EjercicioArchivoDAO archivoDAO,
            EjercicioDAO ejercicioDAO,
            ArchivoEjerciciosService validacion) {

        this.archivoDAO = archivoDAO;
        this.ejercicioDAO = ejercicioDAO;
        this.validacion = validacion;
    }

    // Exportamos la biblioteca del entrenador.
    public byte[] exportar(int entrenadorId) {

        ArchivoEjerciciosDTO archivo = new ArchivoEjerciciosDTO();

        archivo.setVersion(1);
        archivo.setEjercicios(
                ejercicioDAO.listarPorEntrenador(entrenadorId));

        if (archivo.getEjercicios().size() > 100) {
            throw new ArchivoException(
                    "No se pueden exportar mas de 100 ejercicios.");
        }

        byte[] contenido = archivoDAO.escribir(archivo);

        if (contenido.length > TAMANO_MAXIMO) {
            throw new ArchivoException(
                    "La biblioteca exportada supera 1 MiB.");
        }

        return contenido;
    }

    // Importamos ejercicios mediante una transaccion.
    public int importar(int entrenadorId, MultipartFile fichero) {

        if (fichero == null || fichero.isEmpty()) {
            throw new ArchivoException("El archivo esta vacio.");
        }

        if (fichero.getSize() > TAMANO_MAXIMO) {
            throw new MaxUploadSizeExceededException(TAMANO_MAXIMO);
        }

        String nombre = fichero.getOriginalFilename();

        if (nombre == null
                || !nombre.toLowerCase(java.util.Locale.ROOT)
                        .endsWith(".json")) {

            throw new ArchivoException(
                    "Solo se admiten archivos JSON.");
        }

        ArchivoEjerciciosDTO archivo;

        try (InputStream entrada = fichero.getInputStream()) {

            archivo = archivoDAO.leer(entrada);

        } catch (IOException e) {

            throw new ArchivoException(
                    "No se ha podido leer el archivo.", e);
        }

        // Validamos todos los ejercicios antes de guardar.
        validacion.validarImportacion(archivo);

        // Ivan garantiza que el lote se guarda en una transaccion.
        return ejercicioDAO.guardarLote(
                entrenadorId, archivo.getEjercicios());
    }
}