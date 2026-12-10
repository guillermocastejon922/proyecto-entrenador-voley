package com.volleycoach.controlador;

import com.volleycoach.dto.GenerarEjercicioDTO;
import com.volleycoach.dto.GenerarEntrenamientoDTO;
import com.volleycoach.dto.EntrenamientoGeneradoDTO;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.procesos.IAService;
import com.volleycoach.modelo.procesos.LimiteIAService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/ia")
public class IAController {

    private final IAService iaService;
    private final LimiteIAService limiteIAService;

    public IAController(
            IAService iaService,
            LimiteIAService limiteIAService) {

        this.iaService = iaService;
        this.limiteIAService = limiteIAService;
    }

    // Generar un ejercicio mediante inteligencia artificial.
    @PostMapping("/ejercicios")
    public ResponseEntity<?> generarEjercicio(
            @Valid @RequestBody GenerarEjercicioDTO datos,
            Principal principal) {

        if (!limiteIAService.permitirPeticion(
                principal.getName())) {

            return respuestaLimite();
        }

        Ejercicio ejercicio = iaService.generarEjercicio(
                datos.getIndicaciones());

        return ResponseEntity.ok(ejercicio);
    }

    // Generar un entrenamiento completo.
    @PostMapping("/entrenamientos")
    public ResponseEntity<?> generarEntrenamiento(
            @Valid @RequestBody GenerarEntrenamientoDTO datos,
            Principal principal) {

        if (!limiteIAService.permitirPeticion(
                principal.getName())) {

            return respuestaLimite();
        }

        EntrenamientoGeneradoDTO entrenamiento = iaService.generarEntrenamiento(
                datos.getIndicaciones());

        return ResponseEntity.ok(entrenamiento);
    }

    // Respuesta comun al superar el limite.
    private ResponseEntity<?> respuestaLimite() {

        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of(
                        "codigo", "LIMITE_IA",
                        "mensaje", "Has alcanzado el limite de generaciones. Intentalo mas tarde.",
                        "errores", Map.of()));
    }
}