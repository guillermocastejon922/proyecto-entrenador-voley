package com.volleycoach.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class EnviarEntrenamientoDTO {

    // Correo electrónico del destinatario.
    @NotBlank(message = "Debes indicar un correo electrónico.")
    @Email(message = "El correo electrónico no es válido.")
    @Size(max = 254, message = "El correo electrónico es demasiado largo.")
    private String destinatario;

    // Fecha del entrenamiento.
    @NotNull(message = "Debes indicar la fecha.")
    private LocalDate fecha;

    // Entrenamiento que queremos compartir.
    @NotNull(message = "Debes indicar un entrenamiento.")
    @Valid
    private EntrenamientoGeneradoDTO entrenamiento;

    public EnviarEntrenamientoDTO() {
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public EntrenamientoGeneradoDTO getEntrenamiento() {
        return entrenamiento;
    }

    public void setEntrenamiento(
            EntrenamientoGeneradoDTO entrenamiento) {
        this.entrenamiento = entrenamiento;
    }
}