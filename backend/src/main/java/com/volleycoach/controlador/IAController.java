package com.volleycoach.controlador;

import com.volleycoach.dto.GenerarEjercicioDTO;
import com.volleycoach.dto.GenerarEntrenamientoDTO;
import com.volleycoach.dto.EntrenamientoGeneradoDTO;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.procesos.IAService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia")
public class IAController {

    private final IAService iaService;

    public IAController(IAService iaService) {
        this.iaService = iaService;
    }

    // Generar un ejercicio mediante inteligencia artificial.
    @PostMapping("/ejercicios")
    public Ejercicio generarEjercicio(
            @Valid @RequestBody GenerarEjercicioDTO datos) {

        return iaService.generarEjercicio(
                datos.getIndicaciones());
    }

    // Generar un entrenamiento completo mediante IA.
    @PostMapping("/entrenamientos")
    public EntrenamientoGeneradoDTO generarEntrenamiento(
            @Valid @RequestBody GenerarEntrenamientoDTO datos) {

        return iaService.generarEntrenamiento(
                datos.getIndicaciones());
    }
}