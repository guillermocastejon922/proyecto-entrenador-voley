
package com.volleycoach.configuracion;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;

import com.volleycoach.seguridad.EntrenadorPrincipal;
import com.volleycoach.seguridad.PasswordEncoderSeguro;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import com.volleycoach.modelo.dao.EntrenadorDAO;
import com.volleycoach.seguridad.EntrenadorDetailsService;

import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        // Configuracion principal de seguridad.
        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http,
                        JsonMapper jsonMapper) throws Exception {

                http

                                // Permitimos la comunicacion con React.
                                .cors(Customizer.withDefaults())

                                // Configuramos los permisos de las rutas.
                                .authorizeHttpRequests(autorizacion -> autorizacion

                                                // Obtener el token CSRF es publico.
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/auth/csrf")
                                                .permitAll()

                                                // Permitimos el registro y el inicio de sesión
                                                // sin necesidad de estar autenticado.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/auth/login",
                                                                "/api/auth/registro")
                                                .permitAll()

                                                // Permitimos consultar la documentacion Swagger.
                                                .requestMatchers(
                                                                "/swagger-ui.html",
                                                                "/swagger-ui/**",
                                                                "/v3/api-docs",
                                                                "/v3/api-docs/**")
                                                .permitAll()

                                                // Las demas rutas requieren autenticacion.
                                                .anyRequest().authenticated())

                                // Configuramos el inicio de sesion.
                                .formLogin(formulario -> formulario

                                                .loginPage("/api/auth/login")
                                                .loginProcessingUrl("/api/auth/login")

                                                // Parametros enviados desde React.
                                                .usernameParameter("email")
                                                .passwordParameter("password")

                                                // LOGIN CORRECTO.
                                                .successHandler(
                                                                (request, response, autenticacion) -> {

                                                                        if (autenticacion
                                                                                        .getPrincipal() instanceof EntrenadorPrincipal entrenador) {

                                                                                response.setStatus(200);
                                                                                response.setContentType(
                                                                                                "application/json");
                                                                                response.setCharacterEncoding("UTF-8");

                                                                                // Devolvemos los datos publicos.
                                                                                response.getWriter().write(
                                                                                                jsonMapper.writeValueAsString(
                                                                                                                entrenador.datosPublicos()));

                                                                        } else {

                                                                                // Invalidamos una identidad inesperada.
                                                                                new SecurityContextLogoutHandler()
                                                                                                .logout(request, response,
                                                                                                                autenticacion);

                                                                                escribirError(
                                                                                                response,
                                                                                                500,
                                                                                                "ERROR_INTERNO",
                                                                                                "No se pudo identificar al entrenador.");
                                                                        }
                                                                })

                                                // LOGIN INCORRECTO.
                                                .failureHandler(
                                                                (request, response, excepcion) -> {

                                                                        if (excepcion instanceof AuthenticationServiceException) {

                                                                                escribirError(
                                                                                                response,
                                                                                                500,
                                                                                                "ERROR_INTERNO",
                                                                                                "No se pudo completar la autenticacion.");

                                                                        } else {

                                                                                escribirError(
                                                                                                response,
                                                                                                401,
                                                                                                "CREDENCIALES_INVALIDAS",
                                                                                                "Correo o contrasena incorrectos.");
                                                                        }
                                                                }))

                                // No utilizamos HTTP Basic.
                                .httpBasic(basic -> basic.disable())

                                // Configuramos el cierre de sesion.
                                .logout(logout -> logout

                                                .logoutUrl("/api/auth/logout")

                                                // Eliminamos la sesion y la autenticacion.
                                                .invalidateHttpSession(true)
                                                .clearAuthentication(true)

                                                // Eliminamos la cookie.
                                                .deleteCookies("JSESSIONID")

                                                // Devolvemos HTTP 204 sin contenido.
                                                .logoutSuccessHandler(
                                                                (request, response, autenticacion) -> {
                                                                        response.setStatus(204);
                                                                }))

                                // Personalizamos los errores de seguridad.
                                .exceptionHandling(excepciones -> excepciones

                                                .authenticationEntryPoint(
                                                                (request, response, excepcion) -> {

                                                                        escribirError(
                                                                                        response,
                                                                                        401,
                                                                                        "NO_AUTENTICADO",
                                                                                        "Debes iniciar sesion.");
                                                                })

                                                .accessDeniedHandler(
                                                                (request, response, excepcion) -> {

                                                                        escribirError(
                                                                                        response,
                                                                                        403,
                                                                                        "ACCESO_DENEGADO",
                                                                                        "No tienes permiso o el token CSRF no es valido.");
                                                                }));

                // Mantenemos activada la proteccion CSRF.
                return http.build();
        }

        // Metodo auxiliar para devolver errores en JSON.
        private void escribirError(
                        HttpServletResponse response,
                        int estado,
                        String codigo,
                        String mensaje) throws IOException {

                response.setStatus(estado);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                String json = """
                                {
                                    "codigo": "%s",
                                    "mensaje": "%s",
                                    "errores": {}
                                }
                                """.formatted(codigo, mensaje);

                response.getWriter().write(json);
        }

        // Utilizamos nuestro BCrypt con validacion adicional.
        @Bean
        public PasswordEncoder passwordEncoder() {

                return new PasswordEncoderSeguro();
        }

        // Servicio de autenticación conectado a MySQL.
        @Bean
        public UserDetailsService userDetailsService(
                        EntrenadorDAO entrenadorDAO) {

                // Spring utilizará este servicio para recuperar
                // los entrenadores durante el inicio de sesión.
                return new EntrenadorDetailsService(entrenadorDAO);
        }
}
