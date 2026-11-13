package com.volleycoach.modelo.dao;

<<<<<<< HEAD
=======
import com.volleycoach.modelo.dao.EmailDuplicadoException;
import com.volleycoach.modelo.dao.AccesoDatosException;
import com.volleycoach.modelo.dao.ConexionBD;
import com.volleycoach.modelo.dao.EntrenadorDAO;
>>>>>>> origin/ivan
import com.volleycoach.modelo.beans.Entrenador;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

public class EntrenadorDAOImpl implements EntrenadorDAO {

    private final ConexionBD conexionBD;

    public EntrenadorDAOImpl() {
        this(new ConexionBD());
    }

    public EntrenadorDAOImpl(ConexionBD conexionBD) {
        this.conexionBD = Objects.requireNonNull(conexionBD);
    }

    @Override
    public Entrenador buscarPorEmail(String email) {
        String sql = "SELECT id, nombre, email, password_hash FROM entrenador WHERE email = ?";
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, email);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? leerEntrenador(resultado) : null;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo buscar la cuenta por email.", excepcion);
        }
    }

    @Override
    public Entrenador buscarPorId(int id) {
        String sql = "SELECT id, nombre, email, password_hash FROM entrenador WHERE id = ?";
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? leerEntrenador(resultado) : null;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo buscar la cuenta por ID.", excepcion);
        }
    }

    @Override
    public Entrenador guardar(Entrenador entrenador) {
        Objects.requireNonNull(entrenador, "El entrenador no puede ser null.");
        String sql = "INSERT INTO entrenador (nombre, email, password_hash) VALUES (?, ?, ?)";
        int id;
        try (Connection conexion = conexionBD.abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    sentencia.setString(1, entrenador.getNombre());
                    sentencia.setString(2, entrenador.getEmail());
                    sentencia.setString(3, entrenador.getPasswordHash());
                    sentencia.executeUpdate();
                    try (ResultSet claves = sentencia.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("MySQL no devolvió el ID de la cuenta.");
                        }
                        id = claves.getInt(1);
                    }
                }
                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                try {
                    conexion.rollback();
                } catch (SQLException falloRollback) {
                    excepcion.addSuppressed(falloRollback);
                }
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            // El INSERT no recibe un ID: su única clave duplicable es el email.
            if (excepcion.getErrorCode() == 1062 && "23000".equals(excepcion.getSQLState())) {
                throw new EmailDuplicadoException(excepcion);
            }
            throw new AccesoDatosException("No se pudo guardar la cuenta.", excepcion);
        }
        entrenador.setId(id);
        return entrenador;
    }

    private Entrenador leerEntrenador(ResultSet resultado) throws SQLException {
        Entrenador entrenador = new Entrenador();
        entrenador.setId(resultado.getInt("id"));
        entrenador.setNombre(resultado.getString("nombre"));
        entrenador.setEmail(resultado.getString("email"));
        entrenador.setPasswordHash(resultado.getString("password_hash"));
        return entrenador;
    }
}
