package com.volleycoach.excepciones;

public class CorreoException extends RuntimeException {

    public CorreoException(String mensaje) {
        super(mensaje);
    }

    public CorreoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}