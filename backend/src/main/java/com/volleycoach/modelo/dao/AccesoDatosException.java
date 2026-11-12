package main.java.com.volleycoach.modelo.dao;

/** Error de persistencia; la capa HTTP decide cómo comunicarlo al cliente. */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
