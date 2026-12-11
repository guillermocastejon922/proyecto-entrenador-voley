package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.Entrenamiento;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;

@Component
public class EntrenamientoDAOImpl implements EntrenamientoDAO {
    private static final String SELECT = """
            SELECT id, titulo, fecha, objetivos, ejercicios
            FROM sesion_entrenamiento WHERE entrenador_id = ?
            """;
    private final ConexionBD bd = new ConexionBD();
    private final JsonMapper json;

    public EntrenamientoDAOImpl(JsonMapper json) {
        this.json = json;
    }

    private Entrenamiento leer(ResultSet fila) throws SQLException {
        Entrenamiento sesion = new Entrenamiento();
        sesion.setId(fila.getInt("id"));
        sesion.setTitulo(fila.getString("titulo"));
        sesion.setFecha(fila.getDate("fecha").toLocalDate());
        sesion.setObjetivos(fila.getString("objetivos"));
        Ejercicio[] ejercicios = json.readValue(fila.getString("ejercicios"), Ejercicio[].class);
        sesion.setEjercicios(new ArrayList<>(Arrays.asList(ejercicios)));
        return sesion;
    }

    private void escribir(PreparedStatement p, int propietario, Entrenamiento sesion)
            throws SQLException {
        p.setString(1, sesion.getTitulo());
        p.setDate(2, Date.valueOf(sesion.getFecha()));
        p.setString(3, sesion.getObjetivos());
        p.setString(4, json.writeValueAsString(sesion.getEjercicios()));
        p.setInt(5, propietario);
    }

    @Override
    public ArrayList<Entrenamiento> listarPorEntrenador(int propietario) {
        try (Connection c = bd.abrirConexion();
             PreparedStatement p = c.prepareStatement(SELECT + " ORDER BY fecha DESC, id DESC")) {
            p.setInt(1, propietario);
            ArrayList<Entrenamiento> sesiones = new ArrayList<>();
            try (ResultSet filas = p.executeQuery()) {
                while (filas.next()) sesiones.add(leer(filas));
            }
            return sesiones;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron cargar las sesiones.", e);
        }
    }

    @Override
    public Entrenamiento buscarPorId(int propietario, int id) {
        try (Connection c = bd.abrirConexion();
             PreparedStatement p = c.prepareStatement(SELECT + " AND id = ?")) {
            p.setInt(1, propietario);
            p.setInt(2, id);
            try (ResultSet filas = p.executeQuery()) {
                return filas.next() ? leer(filas) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar la sesión.", e);
        }
    }

    @Override
    public Entrenamiento guardar(int propietario, Entrenamiento sesion) {
        String sql = """
                INSERT INTO sesion_entrenamiento (titulo, fecha, objetivos, ejercicios, entrenador_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = bd.abrirConexion();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            escribir(p, propietario, sesion);
            p.executeUpdate();
            try (ResultSet claves = p.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("Falta el identificador de sesión.");
                sesion.setId(claves.getInt(1));
            }
            return sesion;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar la sesión.", e);
        }
    }

    @Override
    public boolean actualizar(int propietario, Entrenamiento sesion) {
        String sql = """
                UPDATE sesion_entrenamiento SET titulo = ?, fecha = ?, objetivos = ?, ejercicios = ?
                WHERE entrenador_id = ? AND id = ?
                """;
        try (Connection c = bd.abrirConexion();
             PreparedStatement p = c.prepareStatement(sql)) {
            escribir(p, propietario, sesion);
            p.setInt(6, sesion.getId());
            return p.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar la sesión.", e);
        }
    }

    @Override
    public boolean eliminar(int propietario, int id) {
        try (Connection c = bd.abrirConexion();
             PreparedStatement p = c.prepareStatement(
                     "DELETE FROM sesion_entrenamiento WHERE entrenador_id = ? AND id = ?")) {
            p.setInt(1, propietario);
            p.setInt(2, id);
            return p.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar la sesión.", e);
        }
    }
}
