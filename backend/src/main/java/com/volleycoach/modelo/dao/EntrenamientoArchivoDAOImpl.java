package com.volleycoach.modelo.dao;

import com.volleycoach.dto.ArchivoEntrenamientoDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.dao.JsonIntercambio.EjercicioJson;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EntrenamientoArchivoDAOImpl implements EntrenamientoArchivoDAO {
    @Override
    public ArchivoEntrenamientoDTO leer(InputStream entrada) {
        Documento datos = JsonIntercambio.leer(entrada, Documento.class);
        EntrenamientoJson sesion = JsonIntercambio.exigir(datos.entrenamiento());
        Entrenamiento entrenamiento = new Entrenamiento();
        entrenamiento.setTitulo(sesion.titulo());
        entrenamiento.setFecha(leerFecha(sesion.fecha()));
        entrenamiento.setObjetivos(sesion.objetivos());
        entrenamiento.setEjercicios(JsonIntercambio.leerEjercicios(sesion.ejercicios()));

        ArchivoEntrenamientoDTO archivo = new ArchivoEntrenamientoDTO();
        archivo.setVersion(datos.version());
        archivo.setEntrenamiento(entrenamiento);
        return archivo;
    }

    @Override
    public byte[] escribir(ArchivoEntrenamientoDTO archivo) {
        Entrenamiento sesion = JsonIntercambio.exigir(
                JsonIntercambio.exigir(archivo).getEntrenamiento());
        String fecha = JsonIntercambio.exigir(sesion.getFecha()).toString();
        leerFecha(fecha);
        return JsonIntercambio.escribir(new Documento(archivo.getVersion(),
                new EntrenamientoJson(sesion.getTitulo(), fecha, sesion.getObjetivos(),
                        JsonIntercambio.escribirEjercicios(sesion.getEjercicios()))));
    }

    private LocalDate leerFecha(String fecha) {
        if (fecha == null) {
            return null;
        }
        if (!fecha.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw new ArchivoException("La fecha del archivo debe usar el formato ISO YYYY-MM-DD.");
        }
        try {
            return LocalDate.parse(fecha);
        } catch (DateTimeParseException causa) {
            throw new ArchivoException("La fecha del archivo JSON no es válida.", causa);
        }
    }

    record Documento(Integer version, EntrenamientoJson entrenamiento) {
    }

    record EntrenamientoJson(String titulo, String fecha, String objetivos, List<EjercicioJson> ejercicios) {
    }
}
