package com.volleycoach.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Objects;

/** Consulta el catálogo existente sin insertar ni normalizar nombres. */
public class MaterialDAOImpl implements MaterialDAO {

    private final ConexionBD conexionBD;

    public MaterialDAOImpl() {
        this(new ConexionBD());
    }

    public MaterialDAOImpl(ConexionBD conexionBD) {
        this.conexionBD = Objects.requireNonNull(conexionBD);
    }

    @Override
    public ArrayList<String> listar() {
        ArrayList<String> nombres = new ArrayList<>();
        String sql = "SELECT nombre FROM material ORDER BY nombre";
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                nombres.add(resultado.getString("nombre"));
            }
            return nombres;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo listar el catálogo de materiales.", excepcion);
        }
    }

    @Override
    public boolean existe(String nombre) {
        if (nombre == null) {
            return false;
        }
        // La igualdad binaria conserva mayúsculas, tildes y espacios finales,
        // independientemente de la collation (incluidas las de tipo PAD SPACE).
        String sql = "SELECT nombre FROM material WHERE CAST(nombre AS BINARY) = CAST(? AS BINARY)";
        try (Connection conexion = conexionBD.abrirConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nombre);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo consultar el material.", excepcion);
        }
    }
}
