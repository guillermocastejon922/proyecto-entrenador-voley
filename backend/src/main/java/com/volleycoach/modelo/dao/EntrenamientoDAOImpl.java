package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

import static com.volleycoach.modelo.dao.EjercicioDAOImpl.comprobarCatalogos;
import static com.volleycoach.modelo.dao.EjercicioDAOImpl.escribirCampos;
import static com.volleycoach.modelo.dao.EjercicioDAOImpl.iniciarLectura;
import static com.volleycoach.modelo.dao.EjercicioDAOImpl.leerClave;
import static com.volleycoach.modelo.dao.EjercicioDAOImpl.leerEjercicio;
import static com.volleycoach.modelo.dao.EjercicioDAOImpl.revertir;

public class EntrenamientoDAOImpl implements EntrenamientoDAO {
    private static final String CABECERAS = """
            SELECT id, titulo, fecha, objetivos FROM entrenamiento WHERE entrenador_id = ?
            """;

    private final ConexionBD conexionBD;

    public EntrenamientoDAOImpl(ConexionBD conexionBD) {
        this.conexionBD = Objects.requireNonNull(conexionBD);
    }

    @Override
    public ArrayList<Entrenamiento> listarPorEntrenador(int entrenadorId) {
        return enTransaccion("listar", true, conexion -> {
            ArrayList<Entrenamiento> sesiones = new ArrayList<>();
            try (PreparedStatement sentencia = conexion.prepareStatement(CABECERAS + " ORDER BY fecha DESC, id DESC")) {
                sentencia.setInt(1, entrenadorId);
                try (ResultSet filas = sentencia.executeQuery()) {
                    while (filas.next()) {
                        sesiones.add(leerCabecera(filas));
                    }
                }
            }
            for (Entrenamiento sesion : sesiones) {
                cargarCopias(conexion, sesion);
            }
            return sesiones;
        });
    }

    @Override
    public Entrenamiento buscarPorId(int entrenadorId, int id) {
        return enTransaccion("buscar", true, conexion -> buscar(conexion, entrenadorId, id));
    }

    @Override
    public Entrenamiento guardar(int entrenadorId, Entrenamiento entrenamiento) {
        return enTransaccion("guardar", false, conexion -> {
            String sql = "INSERT INTO entrenamiento (titulo, fecha, objetivos, entrenador_id) VALUES (?, ?, ?, ?)";
            int id;
            try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                escribirCabecera(sentencia, entrenadorId, entrenamiento);
                sentencia.executeUpdate();
                id = leerClave(sentencia);
            }
            insertarCopias(conexion, id, entrenamiento);
            // Reconstruye un resultado propio, que solo se devuelve tras el commit.
            return buscar(conexion, entrenadorId, id);
        });
    }

    @Override
    public boolean actualizar(int entrenadorId, Entrenamiento entrenamiento) {
        return enTransaccion("actualizar", false, conexion -> {
            int id = Objects.requireNonNull(entrenamiento.getId(), "El entrenamiento debe tener ID.");
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "SELECT id FROM entrenamiento WHERE entrenador_id = ? AND id = ? FOR UPDATE")) {
                sentencia.setInt(1, entrenadorId);
                sentencia.setInt(2, id);
                try (ResultSet filas = sentencia.executeQuery()) {
                    if (!filas.next()) {
                        return false;
                    }
                }
            }
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "UPDATE entrenamiento SET titulo = ?, fecha = ?, objetivos = ? WHERE entrenador_id = ? AND id = ?")) {
                escribirCabecera(sentencia, entrenadorId, entrenamiento);
                sentencia.setInt(5, id);
                sentencia.executeUpdate();
            }
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "DELETE FROM entrenamiento_ejercicio WHERE entrenamiento_id = ?")) {
                sentencia.setInt(1, id);
                sentencia.executeUpdate();
            }
            insertarCopias(conexion, id, entrenamiento);
            return true;
        });
    }

    @Override
    public boolean eliminar(int entrenadorId, int id) {
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(
                        "DELETE FROM entrenamiento WHERE entrenador_id = ? AND id = ?")) {
            sentencia.setInt(1, entrenadorId);
            sentencia.setInt(2, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException causa) {
            throw new AccesoDatosException("No se pudo eliminar el entrenamiento.", causa);
        }
    }

    private Entrenamiento buscar(Connection conexion, int entrenadorId, int id) throws SQLException {
        Entrenamiento sesion;
        try (PreparedStatement sentencia = conexion.prepareStatement(CABECERAS + " AND id = ?")) {
            sentencia.setInt(1, entrenadorId);
            sentencia.setInt(2, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                if (!filas.next()) {
                    return null;
                }
                sesion = leerCabecera(filas);
            }
        }
        cargarCopias(conexion, sesion);
        return sesion;
    }

    private Entrenamiento leerCabecera(ResultSet fila) throws SQLException {
        Entrenamiento sesion = new Entrenamiento();
        sesion.setId(fila.getInt("id"));
        sesion.setTitulo(fila.getString("titulo"));
        sesion.setFecha(fila.getObject("fecha", LocalDate.class));
        sesion.setObjetivos(fila.getString("objetivos"));
        return sesion;
    }

    private void escribirCabecera(PreparedStatement sentencia, int entrenadorId, Entrenamiento sesion)
            throws SQLException {
        sentencia.setString(1, sesion.getTitulo());
        sentencia.setObject(2, sesion.getFecha());
        sentencia.setString(3, sesion.getObjetivos());
        sentencia.setInt(4, entrenadorId);
    }

    private void cargarCopias(Connection conexion, Entrenamiento sesion) throws SQLException {
        String sql = """
                SELECT id, titulo, descripcion, tipo, duracion_minutos, jugadores_minimos, jugadores_maximos
                FROM entrenamiento_ejercicio WHERE entrenamiento_id = ? ORDER BY posicion
                """;
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, sesion.getId());
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    sesion.getEjercicios().add(leerEjercicio(filas));
                }
            }
        }
        try (PreparedStatement objetivos = conexion.prepareStatement("""
                    SELECT objetivo_codigo FROM entrenamiento_objetivo
                    WHERE entrenamiento_ejercicio_id = ? ORDER BY objetivo_codigo
                    """);
                PreparedStatement materiales = conexion.prepareStatement("""
                    SELECT material_nombre, cantidad FROM entrenamiento_material
                    WHERE entrenamiento_ejercicio_id = ? ORDER BY material_nombre
                    """)) {
            for (Ejercicio copia : sesion.getEjercicios()) {
                objetivos.setInt(1, copia.getId());
                try (ResultSet filas = objetivos.executeQuery()) {
                    while (filas.next()) {
                        copia.getObjetivos().add(filas.getString("objetivo_codigo"));
                    }
                }
                materiales.setInt(1, copia.getId());
                try (ResultSet filas = materiales.executeQuery()) {
                    while (filas.next()) {
                        copia.getMaterial().add(new MaterialEjercicio(
                                filas.getString("material_nombre"), filas.getInt("cantidad")));
                    }
                }
            }
        }
    }

    private void insertarCopias(Connection conexion, int id, Entrenamiento sesion) throws SQLException {
        String sql = """
                INSERT INTO entrenamiento_ejercicio (titulo, descripcion, tipo, duracion_minutos,
                    jugadores_minimos, jugadores_maximos, entrenamiento_id, posicion)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement copias = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                PreparedStatement objetivos = conexion.prepareStatement("""
                    INSERT INTO entrenamiento_objetivo (entrenamiento_ejercicio_id, objetivo_codigo)
                    VALUES (?, ?)
                    """);
                PreparedStatement materiales = conexion.prepareStatement("""
                    INSERT INTO entrenamiento_material (entrenamiento_ejercicio_id, material_nombre, cantidad)
                    VALUES (?, ?, ?)
                    """)) {
            int posicion = 0;
            for (Ejercicio ejercicio : sesion.getEjercicios()) {
                escribirCampos(copias, ejercicio);
                copias.setInt(7, id);
                copias.setInt(8, posicion++);
                copias.executeUpdate();
                int copiaId = leerClave(copias);
                comprobarCatalogos(conexion, ejercicio);
                for (String objetivo : ejercicio.getObjetivos()) {
                    objetivos.setInt(1, copiaId);
                    objetivos.setString(2, objetivo);
                    objetivos.addBatch();
                }
                for (MaterialEjercicio material : ejercicio.getMaterial()) {
                    materiales.setInt(1, copiaId);
                    materiales.setString(2, material.getNombre());
                    materiales.setInt(3, material.getCantidad());
                    materiales.addBatch();
                }
            }
            objetivos.executeBatch();
            materiales.executeBatch();
        }
    }

    private <T> T enTransaccion(String operacion, boolean lectura, Operacion<T> consulta) {
        try (Connection conexion = conexionBD.abrirConexion()) {
            if (lectura) {
                iniciarLectura(conexion);
            } else {
                conexion.setAutoCommit(false);
            }
            try {
                T resultado = consulta.ejecutar(conexion);
                conexion.commit();
                return resultado;
            } catch (SQLException | RuntimeException causa) {
                revertir(conexion, causa);
                throw causa;
            }
        } catch (SQLException causa) {
            throw new AccesoDatosException("No se pudo " + operacion + " el entrenamiento.", causa);
        }
    }

    @FunctionalInterface
    private interface Operacion<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }
}
