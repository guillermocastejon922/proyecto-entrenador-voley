package com.volleycoach.modelo.beans;

public class MaterialEjercicio {
    // Nombre del material, por ejemplo "cono" o "balón".
    private String nombre;

    // Número de unidades de este material que necesita el ejercicio completo.
    private int cantidad;

    // Permite crear el objeto vacío al recibir los datos del JSON.
    public MaterialEjercicio() {
    }

    // Permite crear un material desde Java indicando sus dos datos.
    public MaterialEjercicio(String nombre, int cantidad) {
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
