package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.procesos.EntrenamientoService;
import com.volleycoach.seguridad.EntrenadorPrincipal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

// Pendiente de activar @RestController cuando
// integremos el DAO de entrenamientos de Ivan.
@RequestMapping("/api/entrenamientos")
public class EntrenamientoController {

    private final EntrenamientoService entrenamientoService;

    public EntrenamientoController(
            EntrenamientoService entrenamientoService) {

        this.entrenamientoService = entrenamientoService;
    }

    // GET: Listar los entrenamientos propios.
    @GetMapping
    public ArrayList<Entrenamiento> listar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador) {

        return entrenamientoService.listar(entrenador.getId());
    }

    // GET: Obtener un entrenamiento concreto.
    @GetMapping("/{id}")
    public ResponseEntity<Entrenamiento> buscar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @PathVariable int id) {

        Entrenamiento entrenamiento = entrenamientoService.buscar(
                entrenador.getId(), id);

        if (entrenamiento == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(entrenamiento);
    }

    // POST: Crear un entrenamiento.
    @PostMapping
    public ResponseEntity<Entrenamiento> crear(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @Valid @RequestBody Entrenamiento entrenamiento) {

        Entrenamiento creado = entrenamientoService.crear(
                entrenador.getId(), entrenamiento);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    // PUT: Actualizar un entrenamiento propio.
    @PutMapping("/{id}")
    public ResponseEntity<Void> actualizar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @PathVariable int id,
            @Valid @RequestBody Entrenamiento entrenamiento) {

        boolean actualizado = entrenamientoService.actualizar(
                entrenador.getId(), id, entrenamiento);

        if (!actualizado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // DELETE: Eliminar un entrenamiento propio.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador,
            @PathVariable int id) {

        boolean eliminado = entrenamientoService.eliminar(
                entrenador.getId(), id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}