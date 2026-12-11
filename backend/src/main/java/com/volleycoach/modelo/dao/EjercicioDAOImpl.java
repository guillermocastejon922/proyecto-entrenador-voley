package com.volleycoach.modelo.dao;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Objects;

public class EjercicioDAOImpl implements EjercicioDAO {

    private static final String COLUMNAS = "id, titulo, descripcion, tipo, "
            + "duracion_minutos, jugadores_minimos, jugadores_maximos";

    private ConexionBD conexionBD = null;

    public EjercicioDAOImpl() {
        this(new ConexionBD());
    }

    public EjercicioDAOImpl(com.volleycoach.modelo.dao.ConexionBD conexionBD) {
        this.conexionBD = Objects.requireNonNull(conexionBD);
    }

    @Override
    public ArrayList<Ejercicio> listarPorEntrenador(int entrenadorId) {
        String sql = "SELECT " + COLUMNAS
                + " FROM ejercicio WHERE entrenador_id = ? ORDER BY id";
        try (Connection conexion = conexionBD.abrirConexion()) {
            iniciarLectura(conexion);
            try {
                ArrayList<Ejercicio> ejercicios = new ArrayList<>();
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    sentencia.setInt(1, entrenadorId);
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        while (resultado.next()) {
                            ejercicios.add(leerEjercicio(resultado));
                        }
                    }
                }
                for (Ejercicio ejercicio : ejercicios) {
                    cargarRelaciones(conexion, ejercicio);
                }
                conexion.commit();
                return ejercicios;
            } catch (SQLException | RuntimeException excepcion) {
                revertir(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudieron listar los ejercicios.", excepcion);
        }
    }

    @Override
    public Ejercicio buscarPorId(int entrenadorId, int ejercicioId) {
        String sql = "SELECT " + COLUMNAS
                + " FROM ejercicio WHERE entrenador_id = ? AND id = ?";
        try (Connection conexion = conexionBD.abrirConexion()) {
            iniciarLectura(conexion);
            try {
                Ejercicio ejercicio = null;
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    sentencia.setInt(1, entrenadorId);
                    sentencia.setInt(2, ejercicioId);
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (resultado.next()) {
                            ejercicio = leerEjercicio(resultado);
                        }
                    }
                }
                // Solo leemos relaciones tras comprobar la pertenencia.
                if (ejercicio != null) {
                    cargarRelaciones(conexion, ejercicio);
                }
                conexion.commit();
                return ejercicio;
            } catch (SQLException | RuntimeException excepcion) {
                revertir(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo buscar el ejercicio.", excepcion);
        }
    }

    @Override
    public Ejercicio guardar(int entrenadorId, Ejercicio ejercicio) {
        comprobarListas(ejercicio);
        int id;
        try (Connection conexion = conexionBD.abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                id = insertarEjercicio(conexion, entrenadorId, ejercicio);
                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                revertir(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo guardar el ejercicio.", excepcion);
        }
        ejercicio.setId(id);
        return ejercicio;
    }

    @Override
    public int guardarLote(int entrenadorId, ArrayList<Ejercicio> ejercicios) {
        ArrayList<Integer> ids = new ArrayList<>();
        try (Connection conexion = conexionBD.abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                for (Ejercicio ejercicio : ejercicios) {
                    comprobarListas(ejercicio);
                    comprobarCatalogos(conexion, ejercicio);
                    ids.add(insertarEjercicio(conexion, entrenadorId, ejercicio));
                }
                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                revertir(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo guardar el lote de ejercicios.", excepcion);
        }
        for (int i = 0; i < ids.size(); i++) {
            ejercicios.get(i).setId(ids.get(i));
        }
        return ids.size();
    }

    private int insertarEjercicio(Connection conexion, int entrenadorId, Ejercicio ejercicio)
            throws SQLException {
        String sql = "INSERT INTO ejercicio (titulo, descripcion, tipo, duracion_minutos, "
                + "jugadores_minimos, jugadores_maximos, entrenador_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        int id;
        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            escribirCampos(sentencia, ejercicio);
            sentencia.setInt(7, entrenadorId);
            sentencia.executeUpdate();
            id = leerClave(sentencia);
        }
        insertarRelaciones(conexion, id, ejercicio);
        return id;
    }

    @Override
    public boolean actualizar(int entrenadorId, Ejercicio ejercicio) {
        comprobarListas(ejercicio);
        Objects.requireNonNull(ejercicio.getId(), "El ejercicio debe tener ID.");
        String sql = "UPDATE ejercicio SET titulo = ?, descripcion = ?, tipo = ?, "
                + "duracion_minutos = ?, jugadores_minimos = ?, jugadores_maximos = ? "
                + "WHERE entrenador_id = ? AND id = ?";
        try (Connection conexion = conexionBD.abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                // La existencia se comprueba bajo bloqueo, no por filas modificadas.
                if (!bloquearEjercicio(conexion, entrenadorId, ejercicio.getId())) {
                    conexion.commit();
                    return false;
                }
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    escribirCampos(sentencia, ejercicio);
                    sentencia.setInt(7, entrenadorId);
                    sentencia.setInt(8, ejercicio.getId());
                    sentencia.executeUpdate();
                }
                borrarRelaciones(conexion, ejercicio.getId());
                insertarRelaciones(conexion, ejercicio.getId(), ejercicio);
                conexion.commit();
                return true;
            } catch (SQLException | RuntimeException excepcion) {
                revertir(conexion, excepcion);
                throw excepcion;
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo actualizar el ejercicio.", excepcion);
        }
    }

    @Override
    public boolean eliminar(int entrenadorId, int ejercicioId) {
        String sql = "DELETE FROM ejercicio WHERE entrenador_id = ? AND id = ?";
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, entrenadorId);
            sentencia.setInt(2, ejercicioId);
            // InnoDB elimina las relaciones por CASCADE en la misma operación.
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo eliminar el ejercicio.", excepcion);
        }
    }

    static void iniciarLectura(Connection conexion) throws SQLException {
        // Fila y relaciones se reconstruyen desde la misma instantánea de InnoDB.
        conexion.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
        conexion.setAutoCommit(false);
    }

    private boolean bloquearEjercicio(Connection conexion, int entrenadorId, int ejercicioId)
            throws SQLException {
        String sql = "SELECT id FROM ejercicio WHERE entrenador_id = ? AND id = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, entrenadorId);
            sentencia.setInt(2, ejercicioId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    static Ejercicio leerEjercicio(ResultSet resultado) throws SQLException {
        Ejercicio ejercicio = new Ejercicio();
        ejercicio.setId(resultado.getInt("id"));
        ejercicio.setTitulo(resultado.getString("titulo"));
        ejercicio.setDescripcion(resultado.getString("descripcion"));
        ejercicio.setTipo(resultado.getString("tipo"));
        ejercicio.setDuracionMinutos(resultado.getInt("duracion_minutos"));
        ejercicio.setJugadoresMinimos(resultado.getInt("jugadores_minimos"));
        ejercicio.setJugadoresMaximos(resultado.getObject("jugadores_maximos", Integer.class));
        return ejercicio;
    }

    static void escribirCampos(PreparedStatement sentencia, Ejercicio ejercicio)
            throws SQLException {
        sentencia.setString(1, ejercicio.getTitulo());
        sentencia.setString(2, ejercicio.getDescripcion());
        sentencia.setString(3, ejercicio.getTipo());
        sentencia.setInt(4, ejercicio.getDuracionMinutos());
        sentencia.setInt(5, ejercicio.getJugadoresMinimos());
        if (ejercicio.getJugadoresMaximos() == null) {
            sentencia.setNull(6, Types.INTEGER);
        } else {
            sentencia.setInt(6, ejercicio.getJugadoresMaximos());
        }
    }

    private void cargarRelaciones(Connection conexion, Ejercicio ejercicio) throws SQLException {
        ArrayList<String> objetivos = new ArrayList<>();
        String sqlObjetivos = "SELECT objetivo_codigo FROM ejercicio_objetivo "
                + "WHERE ejercicio_id = ? ORDER BY objetivo_codigo";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlObjetivos)) {
            sentencia.setInt(1, ejercicio.getId());
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    objetivos.add(resultado.getString("objetivo_codigo"));
                }
            }
        }
        ejercicio.setObjetivos(objetivos);

        ArrayList<MaterialEjercicio> materiales = new ArrayList<>();
        String sqlMaterial = "SELECT material_nombre, cantidad FROM ejercicio_material "
                + "WHERE ejercicio_id = ? ORDER BY material_nombre";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlMaterial)) {
            sentencia.setInt(1, ejercicio.getId());
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    materiales.add(new MaterialEjercicio(resultado.getString("material_nombre"),
                            resultado.getInt("cantidad")));
                }
            }
        }
        ejercicio.setMaterial(materiales);
    }

    private void insertarRelaciones(Connection conexion, int ejercicioId, Ejercicio ejercicio)
            throws SQLException {
        String sqlObjetivos = "INSERT INTO ejercicio_objetivo (ejercicio_id, objetivo_codigo) "
                + "VALUES (?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlObjetivos)) {
            for (String objetivo : ejercicio.getObjetivos()) {
                sentencia.setInt(1, ejercicioId);
                sentencia.setString(2, objetivo);
                sentencia.addBatch();
            }
            sentencia.executeBatch();
        }
        if (!ejercicio.getMaterial().isEmpty()) {
            String sqlMaterial = "INSERT INTO ejercicio_material "
                    + "(ejercicio_id, material_nombre, cantidad) VALUES (?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sqlMaterial)) {
                for (MaterialEjercicio material : ejercicio.getMaterial()) {
                    sentencia.setInt(1, ejercicioId);
                    sentencia.setString(2, material.getNombre());
                    sentencia.setInt(3, material.getCantidad());
                    sentencia.addBatch();
                }
                sentencia.executeBatch();
            }
        }
    }

    private void borrarRelaciones(Connection conexion, int ejercicioId) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "DELETE FROM ejercicio_objetivo WHERE ejercicio_id = ?")) {
            sentencia.setInt(1, ejercicioId);
            sentencia.executeUpdate();
        }
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "DELETE FROM ejercicio_material WHERE ejercicio_id = ?")) {
            sentencia.setInt(1, ejercicioId);
            sentencia.executeUpdate();
        }
    }

    private void comprobarListas(Ejercicio ejercicio) {
        Objects.requireNonNull(ejercicio, "El ejercicio no puede ser null.");
        if (ejercicio.getObjetivos() == null || ejercicio.getObjetivos().isEmpty()) {
            throw new IllegalArgumentException("El ejercicio debe tener objetivos.");
        }
        Objects.requireNonNull(ejercicio.getMaterial(), "La lista de materiales no puede ser null.");
        for (String objetivo : ejercicio.getObjetivos()) {
            Objects.requireNonNull(objetivo, "Un objetivo no puede ser null.");
        }
        for (MaterialEjercicio material : ejercicio.getMaterial()) {
            Objects.requireNonNull(material, "Un material no puede ser null.");
        }
    }

    static void revertir(Connection conexion, Exception causa) {
        try {
            conexion.rollback();
        } catch (SQLException falloRollback) {
            causa.addSuppressed(falloRollback);
        }
    }

    static int leerClave(PreparedStatement sentencia) throws SQLException {
        try (ResultSet claves = sentencia.getGeneratedKeys()) {
            if (!claves.next()) {
                throw new SQLException("MySQL no devolvió la clave generada.");
            }
            return claves.getInt(1);
        }
    }

    static void comprobarCatalogos(Connection conexion, Ejercicio ejercicio) throws SQLException {
        // La búsqueda usa el índice. La igualdad en Java distingue los valores que la
        // collation de MySQL equipara. FOR SHARE protege las filas hasta el commit.
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT codigo FROM objetivo WHERE codigo = ? FOR SHARE")) {
            for (String objetivo : ejercicio.getObjetivos()) {
                comprobarValorExacto(sentencia, objetivo);
            }
        }
        if (!ejercicio.getMaterial().isEmpty()) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "SELECT nombre FROM material WHERE nombre = ? FOR SHARE")) {
                for (MaterialEjercicio material : ejercicio.getMaterial()) {
                    comprobarValorExacto(sentencia, material.getNombre());
                }
            }
        }
    }

    private static void comprobarValorExacto(PreparedStatement sentencia, String valor)
            throws SQLException {
        sentencia.setString(1, valor);
        try (ResultSet resultado = sentencia.executeQuery()) {
            if (!resultado.next() || !resultado.getString(1).equals(valor)) {
                throw new SQLException("El valor no coincide exactamente con el catálogo.");
            }
        }
    }
}
