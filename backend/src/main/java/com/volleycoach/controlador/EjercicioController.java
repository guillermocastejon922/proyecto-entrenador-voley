package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.procesos.EjercicioService;
import com.volleycoach.excepciones.DatosInvalidosException;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.volleycoach.seguridad.EntrenadorPrincipal;

import java.util.ArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/ejercicios")
public class EjercicioController {

    // Servicio que contiene las reglas de negocio.
    private final EjercicioService ejercicioService;

    // Spring nos proporciona automáticamente el servicio.
    public EjercicioController(EjercicioService ejercicioService) {
        this.ejercicioService = ejercicioService;
    }

    // GET /api/ejercicios
    // Devuelve únicamente los ejercicios del entrenador autenticado.
    @GetMapping
    public ArrayList<Ejercicio> listar(
            @AuthenticationPrincipal(errorOnInvalidType = true) EntrenadorPrincipal entrenador) {

        // La identidad procede de la sesión, nunca del JSON del cliente.
        return ejercicioService.listar(entrenador.getId());
    }

    // POST /api/ejercicios
    // Valida y guarda un ejercicio para el entrenador autenticado.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ejercicio crear(
            @AuthenticationPrincipal(errorOnInvalidType = true) EntrenadorPrincipal entrenador,
            @Valid @RequestBody Ejercicio ejercicio) {

        // El servicio comprueba las reglas de negocio y utiliza el DAO.
        return ejercicioService.crear(entrenador.getId(), ejercicio);
    }

    // GET /api/ejercicios/{id}
    // Consulta un ejercicio del entrenador autenticado.
    @GetMapping("/{id}")
    public ResponseEntity<Ejercicio> buscar(
            @AuthenticationPrincipal(errorOnInvalidType = true) EntrenadorPrincipal entrenador,
            @PathVariable("id") int id) {

        Ejercicio ejercicio = ejercicioService.buscar(entrenador.getId(), id);

        // Respondemos igual si no existe o pertenece a otro entrenador.
        // Así no revelamos la existencia de ejercicios ajenos.
        if (ejercicio == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ejercicio);
    }

    // PUT /api/ejercicios/{id}
    // Sustituye los datos de un ejercicio propio.
    @PutMapping("/{id}")
    public ResponseEntity<Void> actualizar(
            @AuthenticationPrincipal(errorOnInvalidType = true) EntrenadorPrincipal entrenador,
            @PathVariable("id") int id,
            @Valid @RequestBody Ejercicio ejercicio) {

        boolean actualizado = ejercicioService.actualizar(
                entrenador.getId(), id, ejercicio);

        if (!actualizado) {
            return ResponseEntity.notFound().build();
        }

        // 204 indica que se actualizó correctamente, sin cuerpo de respuesta.
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/ejercicios/{id}
    // Borra exclusivamente un ejercicio del entrenador autenticado.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @AuthenticationPrincipal(errorOnInvalidType = true) EntrenadorPrincipal entrenador,
            @PathVariable("id") int id) {

        boolean eliminado = ejercicioService.eliminar(entrenador.getId(), id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Endpoint temporal para probar las validaciones.
    @PostMapping(value = "/prueba", produces = "application/json;charset=UTF-8")
    public Ejercicio probarRecepcion(
            @Valid @RequestBody Ejercicio ejercicio) {

        // Comprobamos las reglas de negocio.
        Map<String, String> errores = ejercicioService.validarReglas(ejercicio);

        // Si hay errores, lanzamos nuestra excepción.
        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }

        // Si todo está correcto, devolvemos el ejercicio.
        // Todavía NO se guarda en MySQL.
        return ejercicio;
    }
}
