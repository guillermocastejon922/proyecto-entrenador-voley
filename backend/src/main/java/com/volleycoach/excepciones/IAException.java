package com.volleycoach.excepciones;

public class IAException extends RuntimeException {

    public IAException(String mensaje) {
        super(mensaje);
    }

    public IAException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}