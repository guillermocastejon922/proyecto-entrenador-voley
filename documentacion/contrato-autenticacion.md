
# Contrato de autenticación - VolleyCoach

## 1. Sistema de autenticación

VolleyCoach utiliza Spring Security con sesiones
gestionadas por el servidor.

- Autenticación mediante correo y contraseña.
- Contraseñas protegidas mediante hash BCrypt.
- Cookie de sesión JSESSIONID.
- Protección CSRF activada.
- CORS configurado para el origen del frontend.
- Respuestas JSON sin redirecciones HTML.
- Registro y autenticación conectados a MySQL.
- Normalización del correo electrónico.
- Gestión centralizada de errores.

## 2. Endpoints

| Método | Ruta | Respuesta correcta | Estado |
|---|---|---|---|
| GET | /api/auth/csrf | 200 | Implementado y probado |
| POST | /api/auth/registro | 201 | Implementado y probado |
| POST | /api/auth/login | 200 | Implementado y probado |
| GET | /api/auth/me | 200 | Implementado y probado |
| POST | /api/auth/logout | 204 | Implementado y probado |

El registro y el login están conectados a MySQL
mediante los DAO de acceso a datos.

Todos los endpoints han sido comprobados mediante
pruebas automáticas y peticiones HTTP manuales.

La aplicación ya no utiliza usuarios en memoria
para realizar la autenticación.

## 3. Obtener token CSRF

GET /api/auth/csrf

No requiere autenticación.

Respuesta:

```json
{
    "headerName": "X-CSRF-TOKEN",
    "token": "token-generado"
}
```

El frontend debe enviar el token recibido en la cabecera
indicada para las operaciones que modifican datos.

El token debe utilizarse junto con la sesión
desde la que se ha obtenido.

No se debe reutilizar un token perteneciente a otra sesión.

## 4. Registro

POST /api/auth/registro

Content-Type: application/json

No requiere autenticación, pero sí un token CSRF válido.

Cuerpo:

```json
{
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com",
    "password": "VolleyCoach123"
}
```

Validaciones:

- Nombre obligatorio, máximo 150 caracteres.
- Correo obligatorio, válido y máximo 254 caracteres.
- Correo único en la base de datos.
- Contraseña obligatoria, mínimo 9 caracteres.
- Al menos una letra mayúscula.
- Al menos una letra minúscula.
- Al menos un número del 0 al 9.
- Contraseña de máximo 72 bytes en UTF-8.
- Caracteres especiales permitidos, pero no obligatorios.

Estas validaciones se aplican tanto en React como
en Spring Boot. El backend es el responsable final
de garantizar su cumplimiento.

Respuesta correcta: HTTP 201.

```json
{
    "id": 1,
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com"
}
```

El ID es generado automáticamente por MySQL.

El registro está implementado y conectado a MySQL
mediante AuthService y EntrenadorDAO.

El nombre se almacena sin espacios en los extremos.

El correo se normaliza mediante:

```java
email.trim().toLowerCase(Locale.ROOT)
```

La contraseña se almacena exclusivamente como hash BCrypt.

Si el correo ya está registrado, se devuelve HTTP 409
con el código EMAIL_DUPLICADO.

El registro no inicia sesión automáticamente.

El frontend deberá permitir que el entrenador inicie
sesión después de completar el registro.

La respuesta nunca incluye la contraseña ni su hash.

## 5. Login

POST /api/auth/login

Content-Type: application/x-www-form-urlencoded

No requiere autenticación previa.

Parámetros:

```text
email=entrenador@ejemplo.com
password=VolleyCoach123
```

Es obligatorio enviar el token CSRF.

Respuesta correcta: HTTP 200.

```json
{
    "id": 1,
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com"
}
```

El login utiliza EntrenadorDetailsService para recuperar
al entrenador mediante EntrenadorDAO.

El correo se normaliza mediante:

```java
email.trim().toLowerCase(Locale.ROOT)
```

Spring Security comprueba que la contraseña introducida
coincide con el hash BCrypt almacenado en MySQL.

Si las credenciales son correctas, el servidor crea
una sesión autenticada.

Si el correo no existe o la contraseña es incorrecta,
se devuelve HTTP 401 con el código CREDENCIALES_INVALIDAS.

No se distingue entre un correo inexistente y una
contraseña incorrecta en la respuesta al cliente.

Si se produce un error interno de acceso a MySQL,
se devuelve HTTP 500 con el código ERROR_INTERNO.

El servidor mantiene la sesión del entrenador
mediante la cookie JSESSIONID.

Después de iniciar sesión correctamente, React deberá
solicitar un nuevo token CSRF.

La respuesta nunca incluye la contraseña ni su hash.

## 6. Consultar usuario autenticado

GET /api/auth/me

Requiere una sesión autenticada.

Respuesta correcta: HTTP 200.

```json
{
    "id": 1,
    "nombre": "Entrenador de prueba",
    "email": "entrenador@ejemplo.com"
}
```

Si no existe una sesión válida, devuelve HTTP 401
con el código NO_AUTENTICADO.

Este endpoint permite comprobar si el entrenador
continúa autenticado al recargar o abrir la aplicación.

React deberá utilizar este endpoint para determinar
el estado real de la sesión.

## 7. Logout

POST /api/auth/logout

Requiere token CSRF.

Invalida la sesión del servidor y elimina
la cookie JSESSIONID.

Respuesta correcta: HTTP 204 sin contenido.

Después de cerrar sesión, cualquier intento de acceder
a un recurso protegido deberá ser rechazado si no existe
una nueva sesión autenticada.

Si se intenta cerrar sesión sin un token CSRF válido,
se devuelve HTTP 403.

React deberá limpiar su estado de autenticación
y solicitar un nuevo token CSRF después del logout.

## 8. Gestión de errores

Formato general:

```json
{
    "codigo": "CODIGO_ERROR",
    "mensaje": "Descripción del error.",
    "errores": {}
}
```

Códigos implementados:

| HTTP | Código | Descripción |
|---|---|---|
| 400 | DATOS_INVALIDOS | Los datos enviados no cumplen las validaciones. |
| 401 | NO_AUTENTICADO | No existe una sesión autenticada. |
| 401 | CREDENCIALES_INVALIDAS | Correo o contraseña incorrectos. |
| 403 | ACCESO_DENEGADO | Acceso no permitido o token CSRF inválido. |
| 409 | EMAIL_DUPLICADO | El correo electrónico ya está registrado. |
| 500 | ERROR_INTERNO | Error interno de autenticación o acceso a datos. |

Ejemplo de correo duplicado:

```json
{
    "codigo": "EMAIL_DUPLICADO",
    "mensaje": "El correo ya está registrado.",
    "errores": {
        "email": "Ya existe una cuenta con este correo."
    }
}
```

Ejemplo de credenciales incorrectas:

```json
{
    "codigo": "CREDENCIALES_INVALIDAS",
    "mensaje": "Correo o contrasena incorrectos.",
    "errores": {}
}
```

El frontend deberá utilizar el código del error
para identificar el comportamiento correspondiente.

Los errores internos de MySQL no deben mostrar
información técnica, credenciales ni detalles
de la infraestructura al cliente.

## 9. Integración con React

Todas las peticiones relacionadas con la sesión
deben incluir:

```javascript
credentials: "include"
```

Esto permite enviar y recibir las cookies
de sesión gestionadas por Spring Security.

Obtener un token CSRF:

- Al abrir la aplicación.
- Después de iniciar sesión correctamente.
- Después de cerrar sesión.

Enviar el token en las operaciones que modifican datos,
como POST, PUT, PATCH y DELETE.

El registro utiliza application/json.

El login utiliza application/x-www-form-urlencoded.

React no debe almacenar contraseñas ni utilizar
localStorage como prueba de autenticación.

El endpoint /api/auth/me determina si existe
una sesión activa.

Flujo previsto de autenticación:

1. Abrir la aplicación.
2. Obtener un token CSRF.
3. Consultar /api/auth/me.
4. Mostrar la pantalla correspondiente.
5. Permitir el registro o inicio de sesión.
6. Obtener un nuevo token CSRF después del login.
7. Acceder a los recursos protegidos.
8. Cerrar sesión cuando el entrenador lo solicite.

Origen CORS predeterminado:

http://localhost:3000

Puede modificarse mediante la variable de entorno:

```text
VOLLEYCOACH_FRONTEND_ORIGIN
```

El frontend actual utiliza Vite, cuyo puerto habitual
de desarrollo es 5173.

Durante la integración deberá configurarse CORS
para permitir el origen real del frontend.

La integración completa entre React y la API
de autenticación está pendiente.

## 10. Integración con acceso a datos

EntrenadorDAO y EntrenadorDAOImpl están implementados
y conectados al esquema de MySQL.

El DAO permite:

- Buscar un entrenador por correo electrónico.
- Buscar un entrenador por ID.
- Crear un entrenador.
- Gestionar los errores de acceso a datos.
- Detectar correos electrónicos duplicados.

La unicidad del correo está garantizada mediante
las restricciones de la base de datos.

La base de datos almacena el hash BCrypt,
nunca la contraseña original.

Clases principales:

- AuthController: endpoints de autenticación.
- AuthService: lógica de registro de entrenadores.
- RegistroEntrenadorDTO: validación de los datos de registro.
- EntrenadorDAO: interfaz de acceso a datos.
- EntrenadorDAOImpl: implementación JDBC.
- EntrenadorDetailsService: recuperación de usuarios
  para Spring Security.
- EntrenadorPrincipal: identidad del usuario autenticado.
- PasswordEncoderSeguro: protección y comprobación
  de contraseñas.
- PersistenciaConfig: registro de los DAO en Spring.
- SecurityConfig: configuración de Spring Security.
- ManejadorExcepciones: gestión centralizada de errores.
- ConexionBD: configuración de la conexión JDBC.

El servicio temporal InMemoryUserDetailsManager
ha sido sustituido por EntrenadorDetailsService.

EntrenadorPrincipal representa al usuario autenticado
dentro de Spring Security.

No sustituye a la entidad Entrenador del modelo.

La normalización del correo electrónico se realiza
en la capa de servicios, no en el DAO.

### 10.1. Configuración de MySQL

La conexión JDBC utiliza las variables de entorno:

```text
DB_URL
DB_USER
DB_PASSWORD
```

Para ejecutar las pruebas de persistencia con MySQL:

```text
RUN_MYSQL_TESTS=true
```

La base de datos utilizada durante las pruebas
es volleycoach_test.

Ejemplo de configuración en PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/volleycoach_test"
$env:DB_USER = "volleycoach_test"
$env:RUN_MYSQL_TESTS = "true"

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new(
    "",
    (Read-Host "Contraseña MySQL" -AsSecureString)
).Password
```

Las variables deben configurarse en la misma terminal
desde la que se ejecuta Spring Boot o Maven.

No se deben almacenar contraseñas reales en el código,
la documentación ni el repositorio de GitHub.

## 11. Autorización

El entrenador autenticado se obtiene desde la sesión.

React no determina la identidad del propietario
enviando un entrenadorId.

Cada operación sobre ejercicios, equipos y sesiones
deberá comprobar los permisos correspondientes.

Los roles de primer y segundo entrenador
son específicos de cada equipo.

La autenticación permite identificar al entrenador.

La autorización determina qué recursos puede consultar,
crear, modificar o eliminar.

La comprobación de permisos sobre recursos reales
se completará durante la integración de sus respectivos DAO.

## 12. Estado de las pruebas

Fecha: 13/11/2026.

86 pruebas automáticas superadas en el backend,
incluidas las 7 pruebas de persistencia con MySQL.

Resultados:

- Pruebas ejecutadas: 86.
- Fallos: 0.
- Errores: 0.
- Pruebas omitidas: 0.

Comprobaciones realizadas:

- Validación de ejercicios.
- Gestión de errores.
- Configuración de seguridad.
- CORS.
- Protección CSRF.
- Login y logout.
- Persistencia de la sesión.
- Consulta del usuario autenticado.
- Validaciones del DTO de registro.
- Límite de BCrypt en bytes.
- Rechazo de contraseñas demasiado largas en login.
- Normalización del correo electrónico.
- Almacenamiento seguro mediante BCrypt.
- Gestión de correos duplicados.
- Validación del registro.
- Gestión de errores de acceso a datos.
- Ausencia de contraseñas y hashes en las respuestas.
- El registro no inicia sesión automáticamente.
- Autenticación mediante EntrenadorDetailsService.
- Normalización del correo durante el login.
- Rechazo de contraseñas incorrectas.
- Rechazo de usuarios inexistentes.
- Protección CSRF durante el login y logout.
- Gestión de errores internos durante la autenticación.
- Invalidación de la sesión al cerrar sesión.
- Rechazo del logout sin token CSRF.
- Conservación de la sesión si el logout es rechazado.

### 12.1. Pruebas automáticas de registro

Clase: RegistroEntrenadorTest.java.

6 pruebas específicas:

1. Registro correcto, normalización y BCrypt.
2. Correo electrónico duplicado.
3. Datos de registro inválidos.
4. Registro sin token CSRF.
5. Error de acceso a la base de datos.
6. Registro sin inicio automático de sesión.

### 12.2. Pruebas automáticas de login y logout

Clase: LoginEntrenadorTest.java.

9 pruebas específicas:

1. Login correcto.
2. Normalización del correo electrónico.
3. Contraseña incorrecta.
4. Entrenador inexistente.
5. Login sin token CSRF.
6. Error de acceso a la base de datos.
7. Persistencia de la sesión autenticada.
8. Cierre de sesión correcto.
9. Logout sin token CSRF.

Estas pruebas utilizan un DAO simulado mediante Mockito.

El servicio de autenticación, Spring Security,
las validaciones y BCrypt se ejecutan realmente.

La persistencia JDBC se comprueba mediante las
pruebas específicas de acceso a datos.

### 12.3. Pruebas manuales con MySQL

También se ha comprobado el ciclo completo de autenticación
mediante peticiones HTTP desde PowerShell.

Resultados:

- Obtención de token CSRF: correcta.
- Registro de un entrenador real: correcto.
- Almacenamiento del entrenador en MySQL: correcto.
- Almacenamiento del hash BCrypt: correcto.
- Registro de un correo duplicado: rechazado.
- Login con credenciales correctas: correcto.
- Consulta del entrenador autenticado: correcta.
- Login con contraseña incorrecta: rechazado.
- Cierre de sesión: correcto.
- Acceso posterior al cierre de sesión: rechazado.

El registro, login y logout se consideran implementados
y validados en el backend.

## 13. Trabajo pendiente

- Integrar la autenticación con React.
- Configurar CORS para el origen real del frontend.
- Realizar pruebas conjuntas entre React, Spring Boot
  y MySQL.
- Integrar el CRUD de ejercicios con los DAO.
- Comprobar el aislamiento de recursos entre entrenadores.
- Implementar los permisos específicos de cada equipo.
- Configurar HTTPS y cookies seguras en producción.
- Añadir protección frente a intentos repetidos de login.
- Preparar la configuración segura del entorno
  de producción.
- Mejorar el registro y monitorización de errores.
- Añadir pruebas automáticas de extremo a extremo.

## 14. Estado actual de la autenticación

Fecha: 13/11/2026.

El backend de autenticación de VolleyCoach permite
registrar entrenadores, iniciar sesión, consultar
la identidad autenticada y cerrar sesión utilizando
una base de datos MySQL real.

Las contraseñas están protegidas mediante BCrypt
y las sesiones mediante Spring Security y CSRF.

El sistema cuenta con 86 pruebas automáticas superadas
y un ciclo completo de autenticación validado manualmente.

La siguiente fase consiste en conectar React con la API
y utilizar la identidad autenticada para gestionar
los recursos reales de cada entrenador.
