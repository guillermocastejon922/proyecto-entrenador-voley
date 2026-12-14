package com.volleycoach.controlador;

import com.volleycoach.modelo.procesos.IntercambioEjerciciosService;
import com.volleycoach.seguridad.EntrenadorPrincipal;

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