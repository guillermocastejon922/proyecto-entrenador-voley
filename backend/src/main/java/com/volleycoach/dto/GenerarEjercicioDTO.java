package com.volleycoach.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GenerarEjercicioDTO {

    // Indicaciones del entrenador para generar el ejercicio.
    @NotBlank(message = "Debes indicar qué ejercicio quieres generar.")
    @Size(max = 2000, message = "La descripción es demasiado larga.")
    private String indicaciones;

    public GenerarEjercicioDTO() {
    }

    public GenerarEjercicioDTO(String indicaciones) {
        this.indicaciones = indicaciones;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }
}