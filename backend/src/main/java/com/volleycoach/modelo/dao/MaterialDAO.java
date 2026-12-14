package com.volleycoach.modelo.dao;

import java.util.ArrayList;

// Contrato para consultar el catálogo de materiales.
// No permite crear materiales desde el formulario de ejercicios.
public interface MaterialDAO {

    // Devuelve los nombres del catálogo ordenados por nombre.
    // Si no hay materiales, devuelve una lista vacía.
    ArrayList<String> listar();

    // Comprueba el nombre exacto, incluyendo mayúsculas y tildes.
    // Devuelve false si el nombre es null o no existe.
    boolean existe(String nombre);
}