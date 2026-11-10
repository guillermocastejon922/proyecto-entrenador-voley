package com.volleycoach.modelo.beans;

import java.util.ArrayList;

public class Ejercicio {

    // MySQL asignará el ID al guardar el ejercicio.
    // Al crear uno nuevo, todavía puede ser null.
    private Integer id;

    private String titulo;
    private String descripcion;

    // En el JSON llegará como "ANALITICO", "SINTETICO" o "GLOBAL".
    private String tipo;

    // Un ejercicio puede trabajar varios objetivos, por ejemplo recepción y saque.
    private ArrayList<String> objetivos = new ArrayList<>();

    private int duracionMinutos;
    private int jugadoresMinimos;

    // null significa que el entrenador no ha fijado un máximo.
    private Integer jugadoresMaximos;

    // Cada elemento guarda un nombre y una cantidad, por ejemplo 3 conos.
    private ArrayList<MaterialEjercicio> material = new ArrayList<>();

    // Spring podrá crear el objeto y rellenarlo con los datos del JSON.
    public Ejercicio() {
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public ArrayList<String> getObjetivos() {
        return objetivos;
    }

    public void setObjetivos(ArrayList<String> objetivos) {
        this.objetivos = objetivos;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public int getJugadoresMinimos() {
        return jugadoresMinimos;
    }

    public void setJugadoresMinimos(int jugadoresMinimos) {
        this.jugadoresMinimos = jugadoresMinimos;
    }

    public Integer getJugadoresMaximos() {
        return jugadoresMaximos;
    }

    public void setJugadoresMaximos(Integer jugadoresMaximos) {
        this.jugadoresMaximos = jugadoresMaximos;
    }

    public ArrayList<MaterialEjercicio> getMaterial() {
        return material;
    }

    public void setMaterial(ArrayList<MaterialEjercicio> material) {
        this.material = material;
    }
}
