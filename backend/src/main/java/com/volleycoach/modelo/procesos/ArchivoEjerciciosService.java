package com.volleycoach.modelo.procesos;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.excepciones.DatosInvalidosException;
import com.volleycoach.modelo.beans.Ejercicio;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Service
public class ArchivoEjerciciosService {

    private final Validator validator;
    private final EjercicioService ejercicioService;

    public ArchivoEjerciciosService(
            Validator validator,
            EjercicioService ejercicioService) {

        this.validator = validator;
        this.ejercicioService = ejercicioService;
    }

    // Comprueba todos los datos antes de importar.
    public void validarImportacion(ArchivoEjerciciosDTO archivo) {

        if (archivo == null) {
            throw new ArchivoException(
                    "El archivo no contiene datos validos.");
        }

        Map<String, String> errores = new LinkedHashMap<>();

        // Aplicamos las anotaciones de validacion del DTO.
        Set<ConstraintViolation<ArchivoEjerciciosDTO>> violaciones = validator.validate(archivo);

        for (ConstraintViolation<ArchivoEjerciciosDTO> violacion : violaciones) {

            errores.put(
                    violacion.getPropertyPath().toString(),
                    violacion.getMessage());
        }

        // Si hay errores basicos, no continuamos.
        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }

        // No permitimos importar una biblioteca vacia.
        if (archivo.getEjercicios().isEmpty()) {

            throw new ArchivoException(
                    "El archivo debe contener al menos un ejercicio.");
        }

        // Comprobamos las reglas de negocio de cada ejercicio.
        for (int i = 0; i < archivo.getEjercicios().size(); i++) {

            Ejercicio ejercicio = archivo.getEjercicios().get(i);

            Map<String, String> erroresEjercicio = ejercicioService.validarReglas(ejercicio);

            for (Map.Entry<String, String> error : erroresEjercicio.entrySet()) {

                errores.put(
                        "ejercicios[" + i + "]." + error.getKey(),
                        error.getValue());
            }
        }

        // Rechazamos el archivo completo si contiene errores.
        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }

        // Eliminamos los identificadores originales.
        for (Ejercicio ejercicio : archivo.getEjercicios()) {
            ejercicio.setId(null);
        }
    }
}