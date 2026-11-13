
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

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // ENDPOINT 1: Obtener el token CSRF.
    @GetMapping("/csrf")
    public Map<String, String> obtenerCsrf(CsrfToken csrfToken) {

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
}
