package com.volleycoach.excepciones;

import java.util.LinkedHashMap;
import java.util.Map;

// Excepción que utilizaremos cuando un ejercicio
// incumpla alguna regla de negocio.
public class DatosInvalidosException extends RuntimeException {

    // Almacena los campos incorrectos y sus mensajes.
    private final Map<String, String> errores;

    // Constructor que recibe los errores encontrados.
    public DatosInvalidosException(Map<String, String> errores) {

        // Mensaje general de la excepción.
        super("Revisa los datos del ejercicio.");

        // Guardamos una copia de los errores recibidos.
        this.errores = new LinkedHashMap<>(errores);
    }

    // Permite obtener los errores desde el manejador.
    public Map<String, String> getErrores() {
        return new LinkedHashMap<>(errores);
    }
}
