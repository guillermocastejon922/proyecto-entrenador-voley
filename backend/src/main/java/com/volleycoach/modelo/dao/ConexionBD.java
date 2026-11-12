package main.java.com.volleycoach.modelo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre una conexión independiente por operación. No conecta en el constructor. */
public class ConexionBD {

    private final String url;
    private final String usuario;
    private final String password;

    public ConexionBD() {
        this(System.getenv("DB_URL"), System.getenv("DB_USER"),
                System.getenv("DB_PASSWORD"));
    }

    public ConexionBD(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    public Connection abrirConexion() throws SQLException {
        if (url == null || url.isBlank() || usuario == null || usuario.isBlank()
                || password == null) {
            throw new SQLException("Configura DB_URL, DB_USER y DB_PASSWORD.");
        }
        // JDBC carga automáticamente el driver MySQL presente en el classpath.
        return DriverManager.getConnection(url, usuario, password);
    }
}
