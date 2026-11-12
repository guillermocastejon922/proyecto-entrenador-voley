package main.java.com.volleycoach.modelo.dao;
import main.java.com.volleycoach.modelo.dao.AccesoDatosException;

/** Permite que el servicio distinga un email duplicado de otros fallos SQL. */
public class EmailDuplicadoException extends AccesoDatosException {

    public EmailDuplicadoException(Throwable causa) {
        super("Ya existe una cuenta con ese email.", causa);
    }
}
