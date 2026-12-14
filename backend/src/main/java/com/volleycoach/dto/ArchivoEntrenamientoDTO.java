package com.volleycoach.dto;

import com.volleycoach.modelo.beans.Entrenamiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ArchivoEntrenamientoDTO {
    @NotNull
    @Min(1)
    @Max(1)
    private Integer version;

    @NotNull
    @Valid
    private Entrenamiento entrenamiento;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Entrenamiento getEntrenamiento() {
        return entrenamiento;
    }

    public void setEntrenamiento(Entrenamiento entrenamiento) {
        this.entrenamiento = entrenamiento;
    }
}
