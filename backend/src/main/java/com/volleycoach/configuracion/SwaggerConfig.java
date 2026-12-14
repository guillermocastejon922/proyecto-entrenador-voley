package com.volleycoach.configuracion;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.OpenApiCustomizer;
import io.swagger.v3.oas.models.PathItem;

import io.swagger.v3.oas.models.responses.ApiResponse;

@Configuration
public class SwaggerConfig {

        @Bean
        public OpenAPI volleyCoachOpenAPI() {

                return new OpenAPI()
                                .info(new Info()
                                                .title("VolleyCoach API")
                                                .version("1.0.0")
                                                .description(
                                                                "API REST para la gestion de ejercicios "
                                                                                + "y entrenamientos de voleibol. "
                                                                                + "Incluye autenticacion, inteligencia "
                                                                                + "artificial, envio de correos, "
                                                                                + "importacion y exportacion de archivos JSON "
                                                                                + "y generacion de documentos PDF."))
                                .components(new Components()
                                                .addSecuritySchemes("csrf",
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.APIKEY)
                                                                                .in(SecurityScheme.In.HEADER)
                                                                                .name("X-CSRF-TOKEN")
                                                                                .description(
                                                                                                "Token obtenido mediante "
                                                                                                                + "GET /api/auth/csrf")));
        }

        @Bean
        public OpenApiCustomizer configurarCsrf() {

                return openApi -> openApi.getPaths()
                                .forEach((ruta, path) -> path.readOperationsMap()
                                                .forEach((metodo, operacion) -> {
                                                        operacion.getResponses().addApiResponse(
                                                                        "500",
                                                                        new ApiResponse()
                                                                                        .description("Error interno del servidor"));

                                                        // Documentamos las operaciones de creacion.
                                                        if (metodo == PathItem.HttpMethod.POST
                                                                        && (ruta.equals("/api/ejercicios")
                                                                                        || ruta.equals("/api/auth/registro")
                                                                                        || ruta.equals("/api/entrenamientos"))) {

                                                                ApiResponse respuesta = operacion.getResponses()
                                                                                .remove("200");

                                                                if (!operacion.getResponses().containsKey("201")) {

                                                                        operacion.getResponses().addApiResponse(
                                                                                        "201",
                                                                                        respuesta != null
                                                                                                        ? respuesta.description(
                                                                                                                        "Recurso creado correctamente")
                                                                                                        : new ApiResponse()
                                                                                                                        .description("Recurso creado correctamente"));
                                                                }
                                                        }

                                                        // Documentamos las actualizaciones y eliminaciones.
                                                        if ((metodo == PathItem.HttpMethod.PUT
                                                                        || metodo == PathItem.HttpMethod.DELETE)
                                                                        && (ruta.equals("/api/ejercicios/{id}")
                                                                                        || ruta.equals("/api/entrenamientos/{id}"))) {

                                                                operacion.getResponses().remove("200");

                                                                operacion.getResponses().addApiResponse(
                                                                                "204",
                                                                                new ApiResponse()
                                                                                                .description("Operacion realizada correctamente"));
                                                        }

                                                        // Documentamos los errores de autenticacion.
                                                        if (!ruta.equals("/api/auth/csrf")
                                                                        && !ruta.equals("/api/auth/registro")
                                                                        && !ruta.equals("/api/auth/login")) {

                                                                operacion.getResponses().addApiResponse(
                                                                                "401",
                                                                                new ApiResponse()
                                                                                                .description("Debes iniciar sesion"));
                                                        }
                                                        // Documentamos los recursos que pueden no existir.
                                                        if (ruta.equals("/api/ejercicios/{id}")
                                                                        || ruta.equals("/api/entrenamientos/{id}")) {

                                                                operacion.getResponses().addApiResponse(
                                                                                "404",
                                                                                new ApiResponse()
                                                                                                .description("Recurso no encontrado"));
                                                        }

                                                        // Documentamos los errores de tamano de archivos.
                                                        if (ruta.equals("/api/ejercicios/importar")
                                                                        || ruta.equals("/api/entrenamientos/importar")) {

                                                                operacion.getResponses().addApiResponse(
                                                                                "413",
                                                                                new ApiResponse()
                                                                                                .description("El archivo supera el limite de 1 MiB"));
                                                        }

                                                        // Documentamos los errores de los servicios externos.
                                                        if (ruta.startsWith("/api/ia/")
                                                                        || ruta.startsWith("/api/correo/")) {

                                                                operacion.getResponses().addApiResponse(
                                                                                "429",
                                                                                new ApiResponse()
                                                                                                .description("Limite de peticiones alcanzado"));

                                                                operacion.getResponses().addApiResponse(
                                                                                "503",
                                                                                new ApiResponse()
                                                                                                .description("Servicio externo no disponible"));
                                                        }
                                                        if (metodo == PathItem.HttpMethod.POST
                                                                        || metodo == PathItem.HttpMethod.PUT
                                                                        || metodo == PathItem.HttpMethod.DELETE
                                                                        || metodo == PathItem.HttpMethod.PATCH) {

                                                                operacion.addSecurityItem(
                                                                                new SecurityRequirement()
                                                                                                .addList("csrf"));
                                                                operacion.getResponses().addApiResponse(
                                                                                "403",
                                                                                new ApiResponse()
                                                                                                .description("Token CSRF invalido o acceso denegado"));

                                                                if (metodo == PathItem.HttpMethod.POST
                                                                                || metodo == PathItem.HttpMethod.PUT
                                                                                || metodo == PathItem.HttpMethod.PATCH) {

                                                                        operacion.getResponses().addApiResponse(
                                                                                        "400",
                                                                                        new ApiResponse()
                                                                                                        .description("Datos de entrada invalidos"));
                                                                }
                                                        }
                                                }));
        }
}