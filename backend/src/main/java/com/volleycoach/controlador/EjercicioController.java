package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Ejercicio;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ejercicios")
public class EjercicioController {

    // Ruta temporal para comprobar cómo recibe Spring los datos del ejercicio.
    @PostMapping(value = "/prueba", produces = "application/json;charset=UTF-8")
    public Ejercicio probarRecepcion(@RequestBody Ejercicio ejercicio) {
        // Devolvemos el objeto recibido para comprobar sus campos en la respuesta.
        return ejercicio;
    }
}
