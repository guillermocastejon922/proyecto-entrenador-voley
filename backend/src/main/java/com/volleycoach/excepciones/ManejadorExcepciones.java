package com.volleycoach.excepciones;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorExcepciones {

    // CASO 1: Errores detectados por las anotaciones
    // de validación, como @NotBlank, @Min y @Pattern.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidaciones(
            MethodArgumentNotValidException excepcion) {

        Map<String, String> errores = new LinkedHashMap<>();

        // Recorremos los campos que no cumplen las reglas.
        for (FieldError error : excepcion.getBindingResult().getFieldErrors()) {

            errores.putIfAbsent(
                    error.getField(),
                    error.getDefaultMessage()
            );
        }

        // Construimos la respuesta acordada.
        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("codigo", "DATOS_INVALIDOS");
        respuesta.put("mensaje", "Revisa los datos del ejercicio.");
        respuesta.put("errores", errores);

        return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
    }

    // CASO 2: Errores de negocio detectados
    // por nuestro EjercicioService.
    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<Map<String, Object>> manejarDatosInvalidos(
            DatosInvalidosException excepcion) {

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("codigo", "DATOS_INVALIDOS");
        respuesta.put("mensaje", excepcion.getMessage());
        respuesta.put("errores", excepcion.getErrores());

        return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
    }

    // CASO 3: JSON incorrecto, incompleto sintácticamente
    // o con tipos de datos incompatibles.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonIncorrecto(
            HttpMessageNotReadableException excepcion) {

        Map<String, String> errores = new LinkedHashMap<>();

        // No mostramos detalles técnicos internos de Spring.
        errores.put(
                "json",
                "El contenido enviado no tiene un formato JSON válido."
        );

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("codigo", "DATOS_INVALIDOS");
        respuesta.put("mensaje", "Revisa los datos del ejercicio.");
        respuesta.put("errores", errores);

        return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
    }
}
