package com.volleycoach.controlador;

import com.volleycoach.dto.GenerarEjercicioDTO;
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

    // Spring inyecta nuestro servicio de inteligencia artificial.
    public IAController(IAService iaService) {
        this.iaService = iaService;
    }

    // POST /api/ia/ejercicios
    // Genera una propuesta de ejercicio mediante IA.
    @PostMapping("/ejercicios")
    public Ejercicio generarEjercicio(
            @Valid @RequestBody GenerarEjercicioDTO datos) {

        return iaService.generarEjercicio(
                datos.getIndicaciones());
    }
}