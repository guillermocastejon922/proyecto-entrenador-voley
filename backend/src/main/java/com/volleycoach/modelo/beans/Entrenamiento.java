package com.volleycoach.modelo.beans;

import java.time.LocalDate;
import java.util.ArrayList;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Entrenamiento {

    private Integer id;

    @NotBlank(message = "El titulo es obligatorio.")
    @Size(max = 200)
    private String titulo;

    @NotNull(message = "La fecha es obligatoria.")
    private LocalDate fecha;

    @NotBlank(message = "Los objetivos son obligatorios.")
    @Size(max = 2000)
    private String objetivos;

    @NotEmpty(message = "Debes incluir al menos un ejercicio.")
    @Size(max = 20)
    @Valid
    private ArrayList<@NotNull Ejercicio> ejercicios = new ArrayList<>();

    public Entrenamiento() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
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

    // Calculamos la duracion a partir de los ejercicios.
    public int getDuracionTotal() {

        int total = 0;

        if (ejercicios != null) {
            for (Ejercicio ejercicio : ejercicios) {

                if (ejercicio != null) {
                    total += ejercicio.getDuracionMinutos();
                }
            }
        }

        return total;
    }
}