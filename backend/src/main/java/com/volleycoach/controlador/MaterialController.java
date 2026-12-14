package com.volleycoach.controlador;

import com.volleycoach.modelo.procesos.MaterialService;

import java.util.ArrayList;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    // Servicio que consulta el catalogo.
    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    // Devuelve los nombres permitidos para el selector de React.
    @GetMapping
    public ArrayList<String> listar() {
        return materialService.listar();
    }
}