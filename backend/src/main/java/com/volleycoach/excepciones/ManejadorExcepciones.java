package com.volleycoach.excepciones;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorExcepciones {

    // Captura los errores que detectan las anotaciones
    // @NotBlank, @Min, @Pattern, etc. mediante @Valid.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidaciones(
            MethodArgumentNotValidException excepcion) {

        // Guardamos el campo y su mensaje de error.
        Map<String, String> errores = new LinkedHashMap<>();

        // Recorremos los errores detectados por Spring.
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

    // Captura los errores de negocio detectados
    // por nuestro EjercicioService.
    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<Map<String, Object>> manejarDatosInvalidos(
            DatosInvalidosException excepcion) {

        // Construimos la misma estructura de respuesta.
        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("codigo", "DATOS_INVALIDOS");
        respuesta.put("mensaje", excepcion.getMessage());
        respuesta.put("errores", excepcion.getErrores());

        // Devolvemos HTTP 400 con los errores.
        return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
    }
}
