package com.volleycoach.dto;

import com.volleycoach.modelo.beans.Ejercicio;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;

public class ArchivoEjerciciosDTO {

    // Versión del formato de intercambio de ejercicios.
    @NotNull(message = "La versión es obligatoria.")
    @Min(value = 1, message = "Versión no compatible.")
    @Max(value = 1, message = "Versión no compatible.")
    private Integer version;

    // Ejercicios contenidos en el archivo JSON.
    @NotNull(message = "La lista de ejercicios es obligatoria.")
    @Size(max = 100, message = "El archivo no puede superar los 100 ejercicios.")
    @Valid
    private ArrayList<@NotNull Ejercicio> ejercicios;

    public ArchivoEjerciciosDTO() {
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public ArrayList<Ejercicio> getEjercicios() {
        return ejercicios;
    }

    public void setEjercicios(ArrayList<Ejercicio> ejercicios) {
        this.ejercicios = ejercicios;
    }
}