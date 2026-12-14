package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.dao.MaterialDAO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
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
    public boolean existe(String nombre) {
        return nombre != null && materialDAO.existe(nombre);
    }
}