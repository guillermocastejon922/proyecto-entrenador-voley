package com.volleycoach.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.volleycoach.modelo.procesos.MaterialService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.when;

// Cargamos el contexto completo de Spring Boot.
@SpringBootTest

// Permite simular peticiones HTTP.
@AutoConfigureMockMvc

// Simulamos un entrenador autenticado durante las pruebas.
@WithMockUser(username = "entrenador@prueba.com")
public class EjercicioControllerTest {

    // Spring nos proporciona el objeto MockMvc.
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MaterialService materialService;

    @BeforeEach
    void prepararCatalogo() {
        when(materialService.existe("balon")).thenReturn(true);
        when(materialService.existe("cono")).thenReturn(true);
        when(materialService.existe("red")).thenReturn(true);
        when(materialService.existe("aro")).thenReturn(true);
        when(materialService.existe("peto")).thenReturn(true);
    }

    // PRUEBA 1: Enviar un ejercicio completamente válido.
    @Test
    public void ejercicioValido() throws Exception {

        String json = """
                {
                    "titulo": "Recepcion en parejas",
                    "descripcion": "Ejercicio de recepcion",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION"],
                    "duracionMinutos": 12,
                    "jugadoresMinimos": 2,
                    "jugadoresMaximos": 10,
                    "material": [
                        {
                            "nombre": "cono",
                            "cantidad": 3
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/ejercicios/prueba")

                // Simulamos un token CSRF válido.
                .with(csrf())

                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                // El ejercicio debe aceptarse.
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo")
                        .value("Recepcion en parejas"))
                .andExpect(jsonPath("$.duracionMinutos")
                        .value(12))
                .andExpect(jsonPath("$.material[0].cantidad")
                        .value(3));
    }

    // PRUEBA 2: Comprobar las validaciones básicas.
    @Test
    public void ejercicioConDatosInvalidos() throws Exception {

        // El título está vacío y la duración es cero.
        String json = """
                {
                    "titulo": "",
                    "descripcion": "Ejercicio de recepcion",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION"],
                    "duracionMinutos": 0,
                    "jugadoresMinimos": 2,
                    "material": []
                }
                """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                // Comprobamos que se rechaza la petición.
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))

                // Comprobamos los campos incorrectos.
                .andExpect(jsonPath("$.errores.titulo")
                        .exists())
                .andExpect(jsonPath("$.errores.duracionMinutos")
                        .exists());
    }

    // PRUEBA 3: Comprobar las reglas de negocio.
    @Test
    public void ejercicioConReglasInvalidas() throws Exception {

        // Máximo inferior al mínimo, objetivos repetidos
        // y materiales duplicados.
        String json = """
                {
                    "titulo": "Recepcion en parejas",
                    "descripcion": "Ejercicio de recepcion",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION", "RECEPCION"],
                    "duracionMinutos": 12,
                    "jugadoresMinimos": 6,
                    "jugadoresMaximos": 2,
                    "material": [
                        {
                            "nombre": "cono",
                            "cantidad": 3
                        },
                        {
                            "nombre": "cono",
                            "cantidad": 2
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))

                // Comprobamos los tres errores de negocio.
                .andExpect(jsonPath("$.errores.jugadoresMaximos")
                        .exists())
                .andExpect(jsonPath("$.errores['objetivos[1]']")
                        .exists())
                .andExpect(jsonPath("$.errores['material[1].nombre']")
                        .exists());
    }

    // PRUEBA 4: Comprobar una cantidad de material inválida.
    @Test
    public void materialConCantidadInvalida() throws Exception {

        // La cantidad de conos no puede ser cero.
        String json = """
                {
                    "titulo": "Recepcion en parejas",
                    "descripcion": "Ejercicio de recepcion",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION"],
                    "duracionMinutos": 12,
                    "jugadoresMinimos": 2,
                    "material": [
                        {
                            "nombre": "cono",
                            "cantidad": 0
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.errores['material[0].cantidad']")
                        .exists());
    }

    // PRUEBA 5: Comprobar un tipo de dato incorrecto.
    @Test
    public void duracionConTexto() throws Exception {

        // La duración debe ser un número, no un texto.
        String json = """
                {
                    "titulo": "Recepcion en parejas",
                    "descripcion": "Ejercicio de recepcion",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION"],
                    "duracionMinutos": "doce",
                    "jugadoresMinimos": 2,
                    "material": []
                }
                """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.errores.json")
                        .exists());
    }

    // PRUEBA 6: Comprobar un JSON mal formado.
    @Test
    public void jsonMalFormado() throws Exception {

        // Falta una coma entre titulo y descripcion.
        String json = """
                {
                    "titulo": "Recepcion"
                    "descripcion": "Ejercicio de voleibol",
                    "tipo": "ANALITICO",
                    "objetivos": ["RECEPCION"],
                    "duracionMinutos": 12,
                    "jugadoresMinimos": 2,
                    "material": []
                }
                """;

        mockMvc.perform(post("/api/ejercicios/prueba")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.errores.json")
                        .exists());
    }
}
