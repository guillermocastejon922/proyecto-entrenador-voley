package com.volleycoach.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GenerarEntrenamientoDTO {

    // Indicaciones del entrenador.
    @NotBlank(message = "Debes indicar qué entrenamiento quieres generar.")
    @Size(max = 2000, message = "Las indicaciones son demasiado largas.")
    private String indicaciones;

    public GenerarEntrenamientoDTO() {
    }

    public GenerarEntrenamientoDTO(String indicaciones) {
        this.indicaciones = indicaciones;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }
}