package com.volleycoach.controlador;

import com.volleycoach.modelo.procesos.EntrenamientoPdfService;
import com.volleycoach.seguridad.EntrenadorPrincipal;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/entrenamientos")
public class EntrenamientoPdfController {

    private final EntrenamientoPdfService servicio;

    public EntrenamientoPdfController(
            EntrenamientoPdfService servicio) {

        this.servicio = servicio;
    }

    // Descarga un entrenamiento propio en formato PDF.
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @PathVariable("id") int id) {

        try {

            byte[] contenido = servicio.generar(
                    entrenador.getId(), id);

            if (contenido == null) {

                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"entrenamiento-"
                                    + id + ".pdf\"")
                    .body(contenido);

        } catch (IOException e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}