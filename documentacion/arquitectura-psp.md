# Arquitectura técnica de PSP · VolleyCoach

Este documento describe cómo funciona el backend de VolleyCoach, desde que llega una petición HTTP hasta que se consulta la base de datos o se llama a un servicio externo. La instalación y el arranque se explican en el [README principal](../README.md) y en la [guía de arranque](../backend/arranque.md).

## 1. Arquitectura general

VolleyCoach tiene un frontend en React y un backend en Java 21 con Spring Boot 4.1.2. React utiliza la API REST para gestionar la sesión del entrenador, consultar datos y enviar cambios. El backend aplica las reglas de negocio y delega la persistencia a los DAO, que se conectan a MySQL mediante JDBC.

```mermaid
flowchart TD
    React["Frontend React"] --> Security["Filtros de Spring Security"]
    Security --> Controller["Controladores REST"]
    Controller --> Service["Servicios de negocio"]
    Service --> DAO["DAO"]
    DAO --> MySQL["MySQL mediante JDBC"]
    DAO --> JSON["Lectura y escritura de JSON"]
    Service --> Groq["Groq"]
    Service --> Brevo["Brevo"]
    Service --> PDF["PDFBox"]
```

Spring Security procesa directamente el inicio y cierre de sesión. Los demás flujos de la API se atienden en los controladores correspondientes.

| Paquete dentro de `com.volleycoach` | Responsabilidad |
| --- | --- |
| `controlador` | Define las rutas REST, recibe parámetros y cuerpos de petición y construye respuestas HTTP. |
| `modelo.procesos` | Aplica reglas de negocio, coordina operaciones y llama a los DAO o a los servicios externos. |
| `modelo.dao` | Encapsula la persistencia en MySQL y el tratamiento de los archivos JSON. |
| `modelo.beans` y `dto` | Representan entidades y estructuras de intercambio, como las peticiones de registro, IA o correo. |
| `configuracion` y `seguridad` | Configuran la seguridad, CORS, Swagger, los clientes HTTP y la identificación del entrenador autenticado. |
| `validaciones` y `excepciones` | Recogen validaciones específicas y convierten excepciones en respuestas HTTP. |

## 2. Autenticación y control de acceso

1. El cliente solicita `GET /api/auth/csrf`. La respuesta incluye el token y el nombre de la cabecera que debe enviar en las peticiones que lo requieren.
2. El cliente llama a `POST /api/auth/login` con `email` y `password` como datos de formulario. Spring Security carga al entrenador y comprueba su contraseña con BCrypt.
3. Tras autenticarse, el navegador conserva la cookie de sesión. React puede consultar `GET /api/auth/me` al recargar la página para recuperar el usuario autenticado.
4. Al llamar a `POST /api/auth/logout`, Spring Security invalida la sesión.

El registro se gestiona en `AuthController` y `AuthService`. La contraseña se guarda como hash BCrypt. Un correo ya registrado produce una respuesta `409 Conflict`.

Para acceder a ejercicios o entrenamientos privados, el backend obtiene el identificador del entrenador desde `EntrenadorPrincipal`. La consulta o modificación se realiza con el identificador del recurso y el de su propietario. El mismo criterio se usa para la exportación y la descarga de PDF cuando se solicita un entrenamiento guardado.

Las peticiones de escritura incluyen el token CSRF en la cabecera `X-CSRF-TOKEN`. CORS admite el origen configurado del frontend, `http://localhost:5173` por defecto. En desarrollo, Vite también dispone de un proxy para las peticiones a `/api`.

## 3. Ejemplo de flujo · Guardar un entrenamiento

1. React envía `POST /api/entrenamientos` con la sesión, el token CSRF y los datos del entrenamiento.
2. `EntrenamientoController` recibe el cuerpo y obtiene el identificador del entrenador autenticado.
3. `EntrenamientoService` comprueba las reglas de la sesión y reutiliza las validaciones de `EjercicioService` para los ejercicios incluidos.
4. `EntrenamientoDAO` guarda la sesión y sus ejercicios en una transacción. Cada sesión conserva copias de sus ejercicios, con su orden, objetivos y materiales. Así, editar un ejercicio de la biblioteca no cambia un entrenamiento ya guardado.
5. La API devuelve `201 Created` cuando se completa el alta.

El CRUD de ejercicios sigue el mismo reparto entre controlador, servicio y DAO. Entre las reglas que comprueba el servicio están el rango de jugadores y la pertenencia de los materiales al catálogo.

## 4. Intercambio de archivos, PDF y correo

- **JSON.** Los controladores reciben las importaciones como `multipart/form-data` en el campo `archivo`. Los servicios de intercambio validan el contenido y coordinan la lectura, escritura y persistencia con los DAO. Al importar un entrenamiento, se crea una nueva sesión para el entrenador autenticado con identificadores nuevos. Consulta los contratos de [ejercicios](contrato-archivos.md) y [entrenamientos](contrato-archivo-entrenamiento.md).
- **PDF.** `EntrenamientoPdfController` permite descargar el PDF de un entrenamiento guardado. `EntrenamientoPdfService` genera el documento con Apache PDFBox y añade páginas cuando el contenido supera el espacio disponible.
- **Correo.** `CorreoController` recibe el destinatario, la fecha y el entrenamiento que se quiere compartir. `CorreoService` valida los datos, reutiliza la generación de PDF y codifica el adjunto en Base64 para enviarlo a Brevo. La respuesta incluye el identificador que devuelve Brevo al aceptar el envío. El envío no modifica la sesión en MySQL. Consulta el [contrato de correo](contrato-correo.md).

## 5. Integración con Groq y límites de uso

`IAController` expone las rutas para generar propuestas de ejercicios y entrenamientos. `IAService` envía las indicaciones a Groq, interpreta la respuesta y comprueba el contenido recibido. La generación devuelve una propuesta. Para conservarla, el cliente debe guardarla mediante el CRUD correspondiente. Consulta el [contrato de IA](contrato-ia.md).

Groq y Brevo tienen clientes `RestClient` configurados en el backend. Las claves se leen de `GROQ_API_KEY` y `BREVO_API_KEY`.

| Servicio | Límite por entrenador y hora | Límite global por hora |
| --- | ---: | ---: |
| Generación con IA | 10 | 50 |
| Envío de correo | 5 | 100 |

Al alcanzar un límite, la API responde `429 Too Many Requests`. Los contadores se mantienen en memoria y se reinician al reiniciar el backend.

## 6. Validación y respuestas de error

Los controladores usan Bean Validation para comprobar los datos de entrada y los servicios aplican reglas que requieren consultar el catálogo o revisar el contenido completo. `ManejadorExcepciones` transforma las excepciones de la aplicación en respuestas HTTP. Spring Security gestiona las respuestas de autenticación y permisos.

| Código | Ejemplo |
| --- | --- |
| `400 Bad Request` | Cuerpo inválido, validación de negocio fallida o archivo JSON incorrecto. |
| `401 Unauthorized` | Petición a una ruta protegida sin sesión válida. |
| `403 Forbidden` | Token CSRF inválido o acceso denegado por Spring Security. |
| `404 Not Found` | Recurso que no aparece entre los del entrenador autenticado. |
| `409 Conflict` | Correo electrónico ya registrado. |
| `413 Payload Too Large` | La subida supera el límite admitido. |
| `429 Too Many Requests` | Límite de generación o correo alcanzado. |
| `500 Internal Server Error` | Error de acceso a datos. |
| `503 Service Unavailable` | Fallo en la integración con Groq o Brevo. |

## 7. Pruebas y documentación de la API

La última ejecución verificada por el equipo de PSP registró **213 de 213 pruebas superadas** en el commit `1cc90c8`. Las pruebas cubren autenticación, seguridad, controladores, validaciones, persistencia, intercambio JSON, PDF, correo y límites de uso. Las pruebas que requieren MySQL se activan con `RUN_MYSQL_TESTS=true` sobre el esquema de pruebas descrito en la [guía de base de datos](../base-datos/README.md#pruebas-aisladas).

Con el backend en ejecución, [Swagger UI](http://localhost:8080/swagger-ui/index.html) permite consultar el contrato de la API. Para probar una operación protegida, se puede iniciar sesión desde React, abrir Swagger en el mismo navegador y obtener un token CSRF actualizado mediante `GET /api/auth/csrf`.