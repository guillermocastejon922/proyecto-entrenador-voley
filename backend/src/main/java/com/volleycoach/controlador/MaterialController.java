package com.volleycoach.controlador;

import com.volleycoach.modelo.procesos.MaterialService;

import java.util.ArrayList;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// Pendiente de añadir @RestController cuando esté registrado MaterialService.
@RequestMapping("/api/materiales")
public class MaterialController {

    // Servicio que consulta el catálogo.
    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    // Devolverá los nombres permitidos para el selector de React.
    // La configuración de seguridad existente exigirá sesión.
    @GetMapping
    public ArrayList<String> listar() {
        return materialService.listar();
    }
}