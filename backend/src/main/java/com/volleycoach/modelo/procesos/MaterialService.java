package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.dao.MaterialDAO;

import java.util.ArrayList;

public class MaterialService {

    // Acceso al catálogo de materiales almacenado en MySQL.
    private final MaterialDAO materialDAO;

    // Recibimos la implementación mediante el constructor.
    public MaterialService(MaterialDAO materialDAO) {
        this.materialDAO = materialDAO;
    }

    // Devuelve los nombres disponibles, ordenados por el DAO.
    public ArrayList<String> listar() {
        return materialDAO.listar();
    }

    // Comprueba el nombre exacto sin modificarlo.
    // Los nombres fuera del catálogo no están permitidos.
    public boolean existe(String nombre) {
        return nombre != null && materialDAO.existe(nombre);
    }
}