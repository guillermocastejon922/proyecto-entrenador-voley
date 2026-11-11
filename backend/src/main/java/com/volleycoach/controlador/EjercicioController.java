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

@RestController
@RequestMapping("/api/ejercicios")
public class EjercicioController {

    // Servicio que contiene las reglas de negocio.
    private final EjercicioService ejercicioService;

    // Spring nos proporciona automáticamente el servicio.
    public EjercicioController(EjercicioService ejercicioService) {
        this.ejercicioService = ejercicioService;
    }

    // Endpoint temporal para probar las validaciones.
    @PostMapping(
        value = "/prueba",
        produces = "application/json;charset=UTF-8"
    )
    public Ejercicio probarRecepcion(
            @Valid @RequestBody Ejercicio ejercicio) {

        // Comprobamos las reglas de negocio.
        Map<String, String> errores =
                ejercicioService.validarReglas(ejercicio);

        // Si hay errores, lanzamos nuestra excepción.
        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }

        // Si todo está correcto, devolvemos el ejercicio.
        // Todavía NO se guarda en MySQL.
        return ejercicio;
    }
}
