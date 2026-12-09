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

import com.volleycoach.modelo.dao.EmailDuplicadoException;
import com.volleycoach.modelo.dao.AccesoDatosException;

import org.springframework.web.multipart.MaxUploadSizeExceededException;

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
                                        error.getDefaultMessage());
                }

                // Construimos la respuesta acordada.
                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "DATOS_INVALIDOS");
                respuesta.put("mensaje", "Revisa los datos enviados.");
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
                                "El contenido enviado no tiene un formato JSON válido.");

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "DATOS_INVALIDOS");
                respuesta.put("mensaje", "Revisa los datos enviados.");
                respuesta.put("errores", errores);

                return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
        }

        // CASO 4: El correo electrónico ya está registrado.
        @ExceptionHandler(EmailDuplicadoException.class)
        public ResponseEntity<Map<String, Object>> manejarEmailDuplicado(
                        EmailDuplicadoException excepcion) {

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "EMAIL_DUPLICADO");
                respuesta.put("mensaje", "El correo ya está registrado.");
                respuesta.put("errores", Map.of(
                                "email", "Ya existe una cuenta con este correo."));

                // HTTP 409: conflicto con un recurso existente.
                return new ResponseEntity<>(respuesta, HttpStatus.CONFLICT);
        }

        // CASO 5: Error interno de acceso a la base de datos.
        @ExceptionHandler(AccesoDatosException.class)
        public ResponseEntity<Map<String, Object>> manejarAccesoDatos(
                        AccesoDatosException excepcion) {

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "ERROR_INTERNO");
                respuesta.put("mensaje",
                                "No se pudo completar la operación.");
                respuesta.put("errores", Map.of());

                // No devolvemos información interna de MySQL al cliente.
                return new ResponseEntity<>(
                                respuesta, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // CASO 6: Errores durante la generación mediante IA.
        @ExceptionHandler(IAException.class)
        public ResponseEntity<Map<String, Object>> manejarErrorIA(
                        IAException excepcion) {

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "ERROR_IA");
                respuesta.put("mensaje", excepcion.getMessage());
                respuesta.put("errores", Map.of());

                return new ResponseEntity<>(
                                respuesta, HttpStatus.SERVICE_UNAVAILABLE);
        }

        // CASO 7: Errores durante el envío de correos.
        @ExceptionHandler(CorreoException.class)
        public ResponseEntity<Map<String, Object>> manejarErrorCorreo(
                        CorreoException excepcion) {

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "ERROR_CORREO");
                respuesta.put("mensaje", excepcion.getMessage());
                respuesta.put("errores", Map.of());

                return new ResponseEntity<>(
                                respuesta, HttpStatus.SERVICE_UNAVAILABLE);
        }

        // Errores relacionados con archivos de importación.
        @ExceptionHandler(ArchivoException.class)
        public ResponseEntity<Map<String, Object>> manejarErrorArchivo(
                        ArchivoException excepcion) {

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "ARCHIVO_INVALIDO");
                respuesta.put("mensaje", excepcion.getMessage());
                respuesta.put("errores", Map.of());

                return new ResponseEntity<>(
                                respuesta, HttpStatus.BAD_REQUEST);
        }

        // Controla los archivos que superan el tamaño permitido.
        @ExceptionHandler(MaxUploadSizeExceededException.class)
        public ResponseEntity<Map<String, Object>> manejarArchivoGrande(
                        MaxUploadSizeExceededException excepcion) {

                Map<String, Object> respuesta = new LinkedHashMap<>();

                respuesta.put("codigo", "ARCHIVO_DEMASIADO_GRANDE");
                respuesta.put("mensaje", "El archivo no puede superar 1 MB.");
                respuesta.put("errores", Map.of());

                return new ResponseEntity<>(
                                respuesta, HttpStatus.PAYLOAD_TOO_LARGE);
        }

}
