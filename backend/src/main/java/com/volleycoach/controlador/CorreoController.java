package com.volleycoach.controlador;

import com.volleycoach.dto.EnviarEntrenamientoDTO;
import com.volleycoach.modelo.procesos.CorreoService;
import com.volleycoach.modelo.procesos.LimiteCorreoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/correo")
public class CorreoController {

    private final CorreoService correoService;
    private final LimiteCorreoService limiteCorreoService;

    public CorreoController(
            CorreoService correoService,
            LimiteCorreoService limiteCorreoService) {

        this.correoService = correoService;
        this.limiteCorreoService = limiteCorreoService;
    }

    @PostMapping("/entrenamientos")
    public ResponseEntity<Map<String, Object>> enviarEntrenamiento(
            @Valid @RequestBody EnviarEntrenamientoDTO datos,
            Principal principal) {

        // Obtenemos la identidad del entrenador autenticado.
        String email = principal.getName();

        // Comprobamos si puede realizar otro envío.
        if (!limiteCorreoService.permitirEnvio(email)) {

            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of(
                            "codigo", "LIMITE_CORREOS",
                            "mensaje", "Has alcanzado el límite de envíos. Inténtalo más tarde.",
                            "errores", Map.of()));
        }

        String messageId = correoService.enviarEntrenamiento(datos);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Correo aceptado para su envío.",
                "messageId", messageId));
    }
}