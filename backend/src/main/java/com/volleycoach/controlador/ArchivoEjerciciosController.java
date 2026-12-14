package com.volleycoach.controlador;

import com.volleycoach.modelo.procesos.IntercambioEjerciciosService;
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

import java.util.Map;

@RestController
@RequestMapping("/api/ejercicios")
public class ArchivoEjerciciosController {

    private final IntercambioEjerciciosService servicio;

    public ArchivoEjerciciosController(
            IntercambioEjerciciosService servicio) {

        this.servicio = servicio;
    }

    // Descarga la biblioteca en formato JSON.
    @Operation(summary = "Exportar la biblioteca de ejercicios a JSON", responses = {
            @ApiResponse(responseCode = "200", description = "Archivo listo para descargar",
                    headers = @Header(name = "Content-Disposition",
                            description = "Nombre del archivo adjunto",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(type = "string", format = "binary")))
    })
    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador) {

        byte[] contenido = servicio.exportar(entrenador.getId());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"ejercicios-volleycoach.json\"")
                .body(contenido);
    }

    // Recibe un archivo JSON y guarda sus ejercicios.
    @Operation(summary = "Importar ejercicios desde un archivo JSON",
            description = "Envía el JSON en el campo archivo de un formulario multipart.",
            responses = @ApiResponse(responseCode = "201", description = "Ejercicios importados",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(type = "object"))))
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> importar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @RequestPart("archivo") MultipartFile archivo) {

        int importados = servicio.importar(
                entrenador.getId(), archivo);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "mensaje", "Ejercicios importados correctamente.",
                        "importados", importados));
    }
}
