
package com.volleycoach.modelo.beans;

// Importamos las anotaciones para validar los datos.
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class MaterialEjercicio {

    // El nombre es obligatorio y no puede estar vacío.
    // Más adelante comprobaremos que pertenece al catálogo oficial.
    @NotBlank(message = "Debes seleccionar un material válido")
    private String nombre;

    // La cantidad debe ser mayor que cero.
    // Representa las unidades necesarias para el ejercicio completo.
    @Min(value = 1, message = "La cantidad debe ser mayor que cero")
    private int cantidad;

    // Constructor vacío necesario para recibir el JSON.
    public MaterialEjercicio() {
    }

    // Constructor para crear materiales desde Java.
    public MaterialEjercicio(String nombre, int cantidad) {
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    // Métodos getter y setter.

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
