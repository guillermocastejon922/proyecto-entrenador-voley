package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.procesos.IntercambioEntrenamientosService;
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
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/entrenamientos")
public class ArchivoEntrenamientosController {

    private final IntercambioEntrenamientosService servicio;

    public ArchivoEntrenamientosController(
            IntercambioEntrenamientosService servicio) {

        this.servicio = servicio;
    }

    // Exportar un entrenamiento propio.
    @Operation(summary = "Exportar un entrenamiento propio a JSON", responses = {
            @ApiResponse(responseCode = "200", description = "Archivo listo para descargar",
                    headers = @Header(name = "Content-Disposition",
                            description = "Nombre del archivo adjunto",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "404", description = "Entrenamiento no encontrado",
                    content = @Content)
    })
    @GetMapping("/{id}/exportar")
    public ResponseEntity<byte[]> exportar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @PathVariable("id") int id) {

        byte[] contenido = servicio.exportar(
                entrenador.getId(), id);

        if (contenido == null) {

            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"entrenamiento-"
                                + id + ".json\"")
                .body(contenido);
    }

    // Importar un entrenamiento completo.
    @Operation(summary = "Importar un entrenamiento desde un archivo JSON",
            description = "Envía el JSON en el campo archivo de un formulario multipart.",
            responses = @ApiResponse(responseCode = "201", description = "Entrenamiento creado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Entrenamiento.class))))
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Entrenamiento> importar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @RequestPart("archivo") MultipartFile archivo) {

        Entrenamiento entrenamiento = servicio.importar(
                entrenador.getId(), archivo);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(entrenamiento);
    }
}
