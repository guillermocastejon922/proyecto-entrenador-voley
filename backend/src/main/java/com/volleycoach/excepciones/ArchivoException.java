package com.volleycoach.excepciones;

public class ArchivoException extends RuntimeException {

    public ArchivoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}