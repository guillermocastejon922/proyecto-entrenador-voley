package com.volleycoach.controlador;

import com.volleycoach.modelo.procesos.EntrenamientoPdfService;
import com.volleycoach.seguridad.EntrenadorPrincipal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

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
    @Operation(summary = "Descargar el PDF de un entrenamiento propio", responses = {
            @ApiResponse(responseCode = "200", description = "Archivo listo para descargar",
                    headers = @Header(name = "Content-Disposition",
                            description = "Nombre del archivo adjunto",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = "application/pdf",
                            schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "404", description = "Entrenamiento no encontrado",
                    content = @Content)
    })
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
