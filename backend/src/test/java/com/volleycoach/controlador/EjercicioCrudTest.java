package com.volleycoach.controlador;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.dao.EjercicioDAO;
import com.volleycoach.seguridad.EntrenadorPrincipal;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.volleycoach.modelo.procesos.MaterialService;
import org.junit.jupiter.api.BeforeEach;

@SpringBootTest
@AutoConfigureMockMvc
class EjercicioCrudTest {

        @Autowired
        private MockMvc mockMvc;

        // Sustituimos el DAO por uno simulado.
        // Estas pruebas verifican HTTP, seguridad y servicio sin escribir en MySQL.
        @MockitoBean
        private EjercicioDAO ejercicioDAO;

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

        // Simulamos una sesión con el mismo tipo de usuario que usa la aplicación.
        private EntrenadorPrincipal entrenador() {
                return new EntrenadorPrincipal(
                                7, "Entrenador de prueba",
                                "entrenador@example.invalid", "hash-no-utilizado");
        }

        // Incluimos un ID deliberadamente: el servicio debe ignorarlo al crear.
        private String ejercicioValido() {
                return """
                                {
                                    "id": 999,
                                    "titulo": "Recepción en parejas",
                                    "descripcion": "Practicar la recepción",
                                    "tipo": "ANALITICO",
                                    "objetivos": ["RECEPCION"],
                                    "duracionMinutos": 12,
                                    "jugadoresMinimos": 2,
                                    "jugadoresMaximos": 8,
                                    "material": [{"nombre": "cono", "cantidad": 3}]
                                }
                                """;
        }

        @Test
        void listarUsaElEntrenadorDeLaSesion() throws Exception {

                // El entrenador 7 todavía no tiene ejercicios.
                when(ejercicioDAO.listarPorEntrenador(7))
                                .thenReturn(new ArrayList<>());

                mockMvc.perform(get("/api/ejercicios")
                                .with(user(entrenador())))
                                .andExpect(status().isOk())
                                .andExpect(content().json("[]"));

                // Debe consultar exclusivamente por el ID de la sesión.
                verify(ejercicioDAO).listarPorEntrenador(7);
        }

        @Test
        void crearIgnoraElIdEnviadoYUsaLaSesion() throws Exception {

                when(ejercicioDAO.guardar(eq(7), any(Ejercicio.class)))
                                .thenAnswer(invocacion -> {
                                        Ejercicio ejercicio = invocacion.getArgument(1);

                                        // El ID 999 debe haberse eliminado antes de llegar al DAO.
                                        assertNull(ejercicio.getId());

                                        // Simulamos el identificador generado por MySQL.
                                        ejercicio.setId(25);
                                        return ejercicio;
                                });

                mockMvc.perform(post("/api/ejercicios")
                                .with(user(entrenador()))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ejercicioValido()))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(25))
                                .andExpect(jsonPath("$.titulo")
                                                .value("Recepción en parejas"));

                verify(ejercicioDAO).guardar(eq(7), any(Ejercicio.class));
        }

        @Test
        void crearRechazaReglasInvalidasSinGuardar() throws Exception {

                // El máximo queda por debajo del mínimo.
                String json = ejercicioValido()
                                .replace("\"jugadoresMaximos\": 8",
                                                "\"jugadoresMaximos\": 1");

                mockMvc.perform(post("/api/ejercicios")
                                .with(user(entrenador()))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errores.jugadoresMaximos").exists());

                // Los datos incorrectos no deben llegar a persistencia.
                verifyNoInteractions(ejercicioDAO);
        }

        @Test
        void crearSinCsrfNoGuarda() throws Exception {

                // Aunque exista sesión, una escritura necesita el token CSRF.
                mockMvc.perform(post("/api/ejercicios")
                                .with(user(entrenador()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ejercicioValido()))
                                .andExpect(status().isForbidden());

                verifyNoInteractions(ejercicioDAO);
        }

        @Test
        void buscarDevuelveUnEjercicioPropio() throws Exception {

                // Simulamos un ejercicio encontrado para el entrenador 7.
                Ejercicio ejercicio = new Ejercicio();
                ejercicio.setId(25);
                ejercicio.setTitulo("Recepción en parejas");

                when(ejercicioDAO.buscarPorId(7, 25)).thenReturn(ejercicio);

                mockMvc.perform(get("/api/ejercicios/25")
                                .with(user(entrenador())))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(25))
                                .andExpect(jsonPath("$.titulo")
                                                .value("Recepción en parejas"));

                verify(ejercicioDAO).buscarPorId(7, 25);
        }

        @Test
        void buscarNoDisponibleDevuelve404() throws Exception {

                // El DAO devuelve null si no existe o pertenece a otro entrenador.
                when(ejercicioDAO.buscarPorId(7, 25)).thenReturn(null);

                mockMvc.perform(get("/api/ejercicios/25")
                                .with(user(entrenador())))
                                .andExpect(status().isNotFound());

                verify(ejercicioDAO).buscarPorId(7, 25);
        }

        @Test
        void actualizarUsaElIdDeLaUrlYElEntrenadorDeLaSesion()
                        throws Exception {

                when(ejercicioDAO.actualizar(eq(7), any(Ejercicio.class)))
                                .thenReturn(true);

                // El JSON contiene id 999, pero la URL manda sobre ese valor.
                mockMvc.perform(put("/api/ejercicios/25")
                                .with(user(entrenador()))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ejercicioValido()))
                                .andExpect(status().isNoContent());

                verify(ejercicioDAO).actualizar(
                                eq(7),
                                argThat(ejercicio -> Integer.valueOf(25).equals(ejercicio.getId())));
        }

        @Test
        void actualizarNoDisponibleDevuelve404() throws Exception {

                // El DAO no permite actualizar ejercicios ajenos o inexistentes.
                when(ejercicioDAO.actualizar(eq(7), any(Ejercicio.class)))
                                .thenReturn(false);

                mockMvc.perform(put("/api/ejercicios/25")
                                .with(user(entrenador()))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ejercicioValido()))
                                .andExpect(status().isNotFound());

                verify(ejercicioDAO).actualizar(eq(7), any(Ejercicio.class));
        }

        @Test
        void actualizarConReglasInvalidasNoLlegaAlDao() throws Exception {

                // Máximo inferior al mínimo: no debemos intentar guardar.
                String json = ejercicioValido()
                                .replace("\"jugadoresMaximos\": 8",
                                                "\"jugadoresMaximos\": 1");

                mockMvc.perform(put("/api/ejercicios/25")
                                .with(user(entrenador()))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errores.jugadoresMaximos").exists());

                verifyNoInteractions(ejercicioDAO);
        }

        @Test
        void eliminarUsaElEntrenadorDeLaSesion() throws Exception {

                when(ejercicioDAO.eliminar(7, 25)).thenReturn(true);

                mockMvc.perform(delete("/api/ejercicios/25")
                                .with(user(entrenador()))
                                .with(csrf()))
                                .andExpect(status().isNoContent());

                verify(ejercicioDAO).eliminar(7, 25);
        }

        @Test
        void eliminarNoDisponibleDevuelve404() throws Exception {

                when(ejercicioDAO.eliminar(7, 25)).thenReturn(false);

                mockMvc.perform(delete("/api/ejercicios/25")
                                .with(user(entrenador()))
                                .with(csrf()))
                                .andExpect(status().isNotFound());

                verify(ejercicioDAO).eliminar(7, 25);
        }

        @Test
        void actualizarSinCsrfNoLlegaAlDao() throws Exception {

                // Una sesión válida no sustituye al token CSRF.
                mockMvc.perform(put("/api/ejercicios/25")
                                .with(user(entrenador()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ejercicioValido()))
                                .andExpect(status().isForbidden());

                verifyNoInteractions(ejercicioDAO);
        }

        @Test
        void eliminarSinCsrfNoLlegaAlDao() throws Exception {

                mockMvc.perform(delete("/api/ejercicios/25")
                                .with(user(entrenador())))
                                .andExpect(status().isForbidden());

                verifyNoInteractions(ejercicioDAO);
        }

        @Test
        void listarSinSesionDevuelve401() throws Exception {

                // Sin autenticación no se permite consultar ejercicios.
                mockMvc.perform(get("/api/ejercicios"))
                                .andExpect(status().isUnauthorized());

                // La petición debe rechazarse antes de consultar la base de datos.
                verifyNoInteractions(ejercicioDAO);
        }

        @Test
        void crearSinSesionDevuelve401() throws Exception {

                // Incluimos CSRF para comprobar que se rechaza por falta de sesión,
                // no por ausencia del token.
                mockMvc.perform(post("/api/ejercicios")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ejercicioValido()))
                                .andExpect(status().isUnauthorized());

                verifyNoInteractions(ejercicioDAO);
        }
}