
# Contrato de autenticación - VolleyCoach

## 1. Sistema de autenticación

VolleyCoach utiliza Spring Security con sesiones
gestionadas por el servidor.

- Autenticación mediante correo y contraseña.
- Contraseñas protegidas mediante BCrypt.
- Cookie de sesión JSESSIONID.
- Protección CSRF activada.
- CORS configurado para el origen del frontend.
- Respuestas JSON sin redirecciones HTML.

## 2. Endpoints

| Método | Ruta | Respuesta correcta | Estado |
|---|---|---|---|
| GET | /api/auth/csrf | 200 | Implementado |
| POST | /api/auth/registro | 201 | Pendiente del DAO |
| POST | /api/auth/login | 200 | Probado |
| GET | /api/auth/me | 200 | Probado |
| POST | /api/auth/logout | 204 | Probado |

El login está probado con usuarios exclusivos de JUnit.
Todavía no está conectado a MySQL.

## 3. Obtener token CSRF

GET /api/auth/csrf

No requiere autenticación.

Respuesta:

{
    "headerName": "X-CSRF-TOKEN",
    "token": "token-generado"
}

El frontend debe enviar el token recibido en la cabecera
indicada para las operaciones que modifican datos.

## 4. Registro

| POST | /api/auth/registro | 201 | Implementado y probado |

Content-Type: application/json

Cuerpo:

{
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com",
    "password": "VolleyCoach123"
}

Validaciones:

- Nombre obligatorio, máximo 150 caracteres.
- Correo obligatorio, válido y máximo 254 caracteres.
- Correo único en la base de datos.
- Contraseña obligatoria, mínimo 9 caracteres.
- Al menos una letra mayúscula.
- Al menos una letra minúscula.
- Al menos un número.
- Contraseña de máximo 72 bytes en UTF-8.
- Caracteres especiales permitidos, pero no obligatorios.

Estas validaciones se aplican tanto en React como
en Spring Boot. El backend es el responsable final
de garantizar su cumplimiento.

Respuesta prevista: HTTP 201.

{
    "id": 1,
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com"
}

El registro no inicia sesión automáticamente.

El registro está implementado y conectado a MySQL
mediante AuthService y EntrenadorDAO.

El nombre se almacena sin espacios en los extremos.
El correo se normaliza mediante trim() y
toLowerCase(Locale.ROOT).

La contraseña se almacena exclusivamente como hash BCrypt.

El registro requiere un token CSRF válido y no inicia
sesión automáticamente.

## 5. Login

POST /api/auth/login

Content-Type: application/x-www-form-urlencoded

Parámetros:

email=entrenador@ejemplo.com
password=VolleyCoach123

Es obligatorio enviar el token CSRF.

Respuesta correcta: HTTP 200.

{
    "id": 1,
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com"
}

Respuesta incorrecta: HTTP 401.

El servidor mantiene la sesión del entrenador.

## 6. Consultar usuario autenticado

GET /api/auth/me

Respuesta correcta: HTTP 200.

{
    "id": 1,
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com"
}

Si no existe una sesión válida, devuelve HTTP 401.

## 7. Logout

POST /api/auth/logout

Requiere token CSRF.

Invalida la sesión del servidor y elimina
la cookie JSESSIONID.

Respuesta: HTTP 204 sin contenido.

## 8. Gestión de errores

Formato general:

{
    "codigo": "CODIGO_ERROR",
    "mensaje": "Descripción del error.",
    "errores": {}
}

Códigos implementados:

- 400: DATOS_INVALIDOS.
- 401: NO_AUTENTICADO.
- 401: CREDENCIALES_INVALIDAS.
- 403: ACCESO_DENEGADO.
- 409: EMAIL_DUPLICADO.
- 500: ERROR_INTERNO en errores de acceso a datos.
Este comportamiento todavía está pendiente.

## 9. Integración con React

Todas las peticiones relacionadas con la sesión
deben incluir:

credentials: "include"

Obtener un token CSRF:

- Al abrir la aplicación.
- Después de iniciar sesión correctamente.
- Después de cerrar sesión.

Enviar el token en las operaciones POST, PUT y DELETE.

React no debe almacenar contraseñas ni utilizar
localStorage como prueba de autenticación.

El endpoint /api/auth/me determina si existe
una sesión activa.

Origen CORS predeterminado:

http://localhost:3000

Puede modificarse mediante la variable de entorno:

VOLLEYCOACH_FRONTEND_ORIGIN

## 10. Integración con acceso a datos

Iván deberá proporcionar un DAO que permita:

- Buscar un entrenador por correo electrónico.
- Buscar un entrenador por ID.
- Crear un entrenador.
- Garantizar que el correo sea único.

La base de datos almacenará el hash BCrypt,
nunca la contraseña original.

El servicio temporal InMemoryUserDetailsManager
será sustituido por un servicio conectado al DAO.

EntrenadorPrincipal representa al usuario autenticado
dentro de Spring Security.

No sustituye a la entidad Entrenador del modelo.

## 11. Autorización

El entrenador autenticado se obtiene desde la sesión.

React no determina la identidad del propietario
enviando un entrenadorId.

Cada operación sobre ejercicios, equipos y sesiones
deberá comprobar los permisos correspondientes.

Los roles de primer y segundo entrenador
son específicos de cada equipo.

## 12. Estado de las pruebas

Fecha: 13/11/2026.

77 pruebas automáticas superadas en el backend,
incluidas las 7 pruebas de persistencia con MySQL.

Comprobaciones realizadas:

- Validación de ejercicios.
- Gestión de errores.
- Configuración de seguridad.
- CORS.
- CSRF.
- Login y logout.
- Persistencia de la sesión.
- Consulta del usuario autenticado.
- Validaciones del DTO de registro.
- Límite de BCrypt en bytes.
- Rechazo de contraseñas demasiado largas en login.
- Registro real de entrenadores en MySQL.
- Normalización del correo electrónico.
- Almacenamiento seguro mediante BCrypt.
- Gestión de correos duplicados.
- Validación del registro y protección CSRF.
- Gestión de errores de acceso a datos.
- Ausencia de contraseñas y hashes en las respuestas.
- El registro no inicia sesión automáticamente.

## 13. Trabajo pendiente

- Autenticar usuarios almacenados en MySQL.
- Aplicar la normalización del correo al login.
- Comprobar permisos sobre recursos reales.
- Realizar pruebas conjuntas con React.
- Configurar HTTPS y cookies seguras en producción.
- Añadir protección frente a intentos repetidos de login.
