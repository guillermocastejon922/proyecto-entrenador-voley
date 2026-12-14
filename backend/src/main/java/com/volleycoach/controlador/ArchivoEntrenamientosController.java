package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.procesos.IntercambioEntrenamientosService;
import com.volleycoach.seguridad.EntrenadorPrincipal;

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