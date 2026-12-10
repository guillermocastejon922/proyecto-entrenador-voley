
package com.volleycoach.controlador;

import java.util.LinkedHashMap;
import java.util.Map;

import com.volleycoach.seguridad.EntrenadorPrincipal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.volleycoach.dto.RegistroEntrenadorDTO;
import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.procesos.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // Servicio encargado de gestionar la autenticación.
    private final AuthService authService;

    // Spring inyectará automáticamente nuestro servicio.
    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    // ENDPOINT 1: Obtener el token CSRF.
    @GetMapping("/csrf")
    public Map<String, String> obtenerCsrf(
            @Parameter(hidden = true) CsrfToken csrfToken) {

        Map<String, String> respuesta = new LinkedHashMap<>();

        // Nombre de la cabecera que deberá enviar React.
        respuesta.put("headerName", csrfToken.getHeaderName());

        // Token generado por Spring Security.
        respuesta.put("token", csrfToken.getToken());

        return respuesta;
    }

    // ENDPOINT 2: Obtener el entrenador autenticado.
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> obtenerEntrenador(
            @AuthenticationPrincipal EntrenadorPrincipal entrenador) {

        // Comprobamos que la identidad autenticada
        // tiene el formato que espera VolleyCoach.
        if (entrenador == null) {

            Map<String, Object> respuesta = new LinkedHashMap<>();

            respuesta.put("codigo", "ERROR_INTERNO");
            respuesta.put("mensaje",
                    "No se pudo identificar al entrenador.");
            respuesta.put("errores", Map.of());

            return ResponseEntity.internalServerError()
                    .body(respuesta);
        }

        // Devolvemos exclusivamente los datos públicos.
        // Nunca devolvemos la contraseña ni su hash.
        return ResponseEntity.ok(entrenador.datosPublicos());
    }

    // ENDPOINT 3: Registrar un nuevo entrenador.
    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(
            @Valid @RequestBody RegistroEntrenadorDTO datos) {

        // Registramos el entrenador mediante el servicio.
        Entrenador entrenador = authService.registrar(datos);

        // Construimos una respuesta con los datos públicos.
        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("id", entrenador.getId());
        respuesta.put("nombre", entrenador.getNombre());
        respuesta.put("email", entrenador.getEmail());

        // Devolvemos HTTP 201: recurso creado correctamente.
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(respuesta);
    }
}
