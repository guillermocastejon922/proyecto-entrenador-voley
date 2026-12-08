package com.volleycoach.dto;

import com.volleycoach.modelo.beans.Ejercicio;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;

public class EntrenamientoGeneradoDTO {

    @NotBlank
    private String titulo;

    @NotBlank
    private String objetivos;

    @NotEmpty
    @Valid
    private ArrayList<@NotNull Ejercicio> ejercicios;

    public EntrenamientoGeneradoDTO() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getObjetivos() {
        return objetivos;
    }

    public void setObjetivos(String objetivos) {
        this.objetivos = objetivos;
    }

    public ArrayList<Ejercicio> getEjercicios() {
        return ejercicios;
    }

    public void setEjercicios(ArrayList<Ejercicio> ejercicios) {
        this.ejercicios = ejercicios;
    }
}