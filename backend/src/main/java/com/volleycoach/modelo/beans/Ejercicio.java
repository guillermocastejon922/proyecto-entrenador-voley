
package com.volleycoach.modelo.beans;

import java.util.ArrayList;

// Importamos las anotaciones de validación.
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class Ejercicio {

    // MySQL asignará el ID cuando guardemos el ejercicio.
    private Integer id;

    // El título es obligatorio y no puede estar vacío.
    @NotBlank(message = "El título del ejercicio es obligatorio")
    private String titulo;

    // La descripción también es obligatoria.
    @NotBlank(message = "La descripción del ejercicio es obligatoria")
    private String descripcion;

    // Solo admitimos los tres tipos acordados.
    @NotBlank(message = "El tipo de ejercicio es obligatorio")
    @Pattern(
        regexp = "ANALITICO|SINTETICO|GLOBAL",
        message = "El tipo debe ser ANALITICO, SINTETICO o GLOBAL"
    )
    private String tipo;

    // El ejercicio debe tener al menos un objetivo.
    // Cada objetivo debe pertenecer al catálogo oficial.
    @NotEmpty(message = "Debes seleccionar al menos un objetivo")
    private ArrayList<
        @NotBlank(message = "El objetivo no puede estar vacío")
        @Pattern(
            regexp = "RECEPCION|SAQUE|DEFENSA|COLOCACION|ATAQUE|BLOQUEO|PREPARACION_FISICA",
            message = "El objetivo no pertenece al catálogo oficial"
        )
        String
    > objetivos = new ArrayList<>();

    // Duración mínima: 1 minuto.
    @Min(value = 1, message = "La duración debe ser mayor que cero")
    private int duracionMinutos;

    // Debe participar al menos un jugador.
    @Min(value = 1, message = "Debe haber al menos un jugador")
    private int jugadoresMinimos;

    // El máximo es opcional.
    // null significa que no existe un límite definido.
    @Min(value = 1, message = "El máximo debe ser mayor que cero")
    private Integer jugadoresMaximos;

    // La lista puede estar vacía, pero no ser null.
    // @Valid comprueba las validaciones de cada MaterialEjercicio.
    @NotNull(message = "La lista de materiales no puede ser nula")
    @Valid
    private ArrayList<MaterialEjercicio> material = new ArrayList<>();

    // Constructor vacío para recibir objetos desde JSON.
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
