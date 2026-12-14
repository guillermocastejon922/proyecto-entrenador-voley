# VolleyCoach

VolleyCoach es una aplicación web para entrenadores de voleibol. Se ha desarrollado como proyecto intermodular de segundo de Desarrollo de Aplicaciones Multiplataforma (DAM).

La aplicación reúne en un mismo sitio los ejercicios y las sesiones que un entrenador puede tener repartidos entre notas, documentos y hojas de cálculo. Permite reutilizar ejercicios de una biblioteca propia, organizar sesiones y compartirlas con otros entrenadores.

## Funcionalidades

- Registro de entrenadores, inicio y cierre de sesión y recuperación de la sesión activa.
- Biblioteca de ejercicios con objetivos, duración, número de jugadores y materiales. Cada ejercicio se clasifica como analítico, sintético o global.
- Creación, consulta, edición y eliminación de ejercicios y entrenamientos mediante la API. Una sesión guarda sus propias copias de los ejercicios para conservar su contenido aunque cambie la biblioteca.
- Generación de propuestas de ejercicios y entrenamientos mediante Groq.
- Importación y exportación de ejercicios y entrenamientos en JSON.
- Generación de PDF de entrenamientos con paginación automática y envío por correo con el PDF adjunto mediante Brevo.

**Estado de la interfaz.** React ya utiliza la API para la autenticación, la biblioteca, la consulta del catálogo, el listado y guardado de entrenamientos y la generación de propuestas con IA. La integración en React de las operaciones de intercambio JSON, descarga PDF y envío por correo está pendiente en esta revisión. Estas operaciones están disponibles en la API.

## Tecnologías

| Área | Tecnología y versión |
| --- | --- |
| Backend | Java 21 y Spring Boot 4.1.2 |
| Compilación | Maven 3.10.0 mediante Maven Wrapper 3.3.4 |
| Seguridad | Spring Security y BCrypt |
| Persistencia | MySQL 8.0.16 o posterior, InnoDB y JDBC con MySQL Connector/J |
| Frontend | React 19.3.1, Vite 8.3.6 y Bootstrap 5.3.8 |
| Documentación de la API | OpenAPI y Swagger UI mediante springdoc-openapi 3.2.1 |
| Archivos PDF | Apache PDFBox 3.0.7 |
| Servicios externos | API de Groq para IA y API de Brevo para correo |
| Pruebas | JUnit 5 y herramientas de pruebas de Spring Boot y Spring Security |

## Arquitectura y estructura

React consume la API REST de Spring Boot. Los controladores reciben las peticiones y delegan la lógica de negocio en los servicios. Los DAO encapsulan el acceso a MySQL mediante JDBC y el tratamiento de los archivos JSON. Las llamadas a Groq y Brevo se realizan desde el servidor.

| Ruta | Contenido |
| --- | --- |
| [`backend/`](backend/) | Aplicación Spring Boot, Maven Wrapper y script de arranque para Windows |
| `backend/src/main/java/com/volleycoach/controlador/` | Controladores REST |
| `backend/src/main/java/com/volleycoach/modelo/` | Entidades en `beans`, servicios en `procesos` y acceso a datos y archivos en `dao` |
| `backend/src/main/java/com/volleycoach/` | Paquetes de DTO, configuración, seguridad, validaciones y excepciones |
| `backend/src/test/` | Pruebas automatizadas del backend |
| [`frontend/`](frontend/) | Aplicación React con páginas, componentes y servicios HTTP en `src/` |
| [`base-datos/`](base-datos/) | Scripts SQL y guía de instalación y actualización |
| [`documentacion/`](documentacion/) | Contratos de la API y documentación técnica |

## Equipo

| Integrante | Responsabilidad |
| --- | --- |
| Guillermo | PSP. API REST, seguridad, servicios externos y lógica de negocio en Spring Boot |
| Iván | Acceso a Datos. Diseño de MySQL, persistencia con JDBC y DAO, y tratamiento de archivos |
| Josele | Frontend. Desarrollo de la interfaz React e integración con la API |

## Instalación en Windows

### Requisitos

- Git y PowerShell.
- JDK 21 con `JAVA_HOME` configurado. El repositorio incluye Maven Wrapper.
- Node.js 20.19 o posterior dentro de la rama 20, o Node.js 22.12 o posterior, con npm.
- MySQL 8.0.16 o posterior en ejecución y un cliente como MySQL Workbench.
- Claves de Groq y Brevo para usar la generación con IA y el envío de correo. Para el correo, la cuenta de Brevo debe tener autorizado el remitente configurado en el backend.

Desde PowerShell, clona la rama de integración y abre el proyecto en VS Code.

```powershell
git clone --branch integracion-final https://github.com/guillermocastejon922/proyecto-entrenador-voley.git
cd proyecto-entrenador-voley
code .
```

### Base de datos MySQL

1. Para una instalación nueva, abre y ejecuta únicamente [`base-datos/03_instalacion_volleycoach.sql`](base-datos/03_instalacion_volleycoach.sql) en MySQL Workbench con un usuario que pueda crear la base y sus tablas. El script crea `volleycoach`, diez tablas y los catálogos iniciales de objetivos y materiales.
2. Comprueba que existen las tablas y que el catálogo está cargado.

   ```sql
   SHOW TABLES FROM volleycoach;
   SELECT nombre FROM volleycoach.material ORDER BY nombre;
   ```

3. Configura para el backend un usuario MySQL con permisos de lectura y escritura sobre `volleycoach`.

Si ya existe una base `volleycoach`, consulta la [guía de actualización](base-datos/README.md). Para un esquema inicial, la guía indica cuándo aplicar `02_catalogo_materiales.sql` y `04_entrenamientos_relacional.sql`.

### Variables de entorno

Para el arranque local, crea `backend/.env.local` con este contenido y sustituye los valores de ejemplo por los tuyos. Si el archivo no existe, el script solicita los datos de forma interactiva.

```ini
DB_URL=jdbc:mysql://localhost:3306/volleycoach
DB_USER=TU_USUARIO_MYSQL
DB_PASSWORD=TU_CONTRASENA_MYSQL
GROQ_API_KEY=
BREVO_API_KEY=
```

| Variable | Uso |
| --- | --- |
| `DB_URL` | URL JDBC de la base MySQL. Ajusta el host y el puerto si son distintos |
| `DB_USER`, `DB_PASSWORD` | Credenciales del usuario de MySQL |
| `GROQ_API_KEY` | Clave para generar propuestas con Groq |
| `BREVO_API_KEY` | Clave para enviar correos con Brevo |

El archivo `.env.local` está excluido de Git. Guarda las claves en el entorno del backend y mantén el archivo fuera del repositorio. Consulta la [guía de arranque](backend/arranque.md) para más detalles.

### Backend

Abre una terminal PowerShell en la raíz del proyecto.

```powershell
cd backend
powershell -NoProfile -ExecutionPolicy Bypass -File .\arrancar.ps1
```

El backend queda disponible en `http://localhost:8080`. Si ya tienes las variables definidas en la terminal, puedes arrancarlo desde `backend` con `.\mvnw.cmd spring-boot:run`.

### Frontend

Abre una segunda terminal PowerShell en la raíz del proyecto y mantén el backend en ejecución.

```powershell
cd frontend
npm ci
npm run dev
```

Abre [http://localhost:5173](http://localhost:5173). En desarrollo, Vite redirige las peticiones a `/api` al backend del puerto `8080`. Usa `localhost` en ambas direcciones para las pruebas de sesión con Swagger.

## API REST

| Recurso | Método y ruta | Operación |
| --- | --- | --- |
| Autenticación | `GET /api/auth/csrf` | Obtener el nombre de la cabecera y el token CSRF |
| Autenticación | `POST /api/auth/registro`, `POST /api/auth/login` | Registrar un entrenador e iniciar sesión, respectivamente |
| Sesión | `GET /api/auth/me`, `POST /api/auth/logout` | Consultar la sesión y cerrarla, respectivamente |
| Ejercicios | `GET`, `POST /api/ejercicios` | Listar y crear ejercicios |
| Ejercicios | `GET`, `PUT`, `DELETE /api/ejercicios/{id}` | Consultar, actualizar y eliminar un ejercicio |
| Materiales | `GET /api/materiales` | Consultar el catálogo |
| Entrenamientos | `GET`, `POST /api/entrenamientos` | Listar y crear entrenamientos |
| Entrenamientos | `GET`, `PUT`, `DELETE /api/entrenamientos/{id}` | Consultar, actualizar y eliminar un entrenamiento |
| JSON de ejercicios | `GET /api/ejercicios/exportar`, `POST /api/ejercicios/importar` | Descargar e importar ejercicios |
| JSON de entrenamientos | `GET /api/entrenamientos/{id}/exportar`, `POST /api/entrenamientos/importar` | Descargar e importar un entrenamiento |
| PDF | `GET /api/entrenamientos/{id}/pdf` | Descargar un entrenamiento en PDF |
| IA | `POST /api/ia/ejercicios`, `POST /api/ia/entrenamientos` | Generar propuestas de ejercicios y entrenamientos |
| Correo | `POST /api/correo/entrenamientos` | Enviar un entrenamiento por correo con el PDF adjunto |

El inicio de sesión recibe `email` y `password` como datos de formulario. Para importar JSON, envía el archivo en el campo `archivo` de una petición `multipart/form-data`. Los modelos, ejemplos y códigos de respuesta están en los [contratos de la API](documentacion/).

### Swagger y OpenAPI

- [Swagger UI](http://localhost:8080/swagger-ui/index.html)
- [Documento OpenAPI en JSON](http://localhost:8080/v3/api-docs)

Para probar una operación protegida, inicia sesión en React y abre Swagger en el mismo navegador. Ejecuta `GET /api/auth/csrf`, copia el valor de `token` e introdúcelo en **Authorize** para el esquema `csrf`. Swagger enviará la cabecera `X-CSRF-TOKEN` en las operaciones que la requieran.

## Seguridad

- Spring Security gestiona la autenticación mediante sesión y almacena las contraseñas con BCrypt.
- La API comprueba que los ejercicios y entrenamientos privados pertenecen al entrenador autenticado.
- La protección CSRF se aplica a las operaciones de escritura, incluidas las de registro e inicio de sesión. CORS permite el origen del frontend configurado y admite cookies de sesión.
- La API valida los datos de entrada y centraliza el tratamiento de errores.
- La IA admite hasta 10 peticiones por entrenador y 50 globales por hora. El correo admite hasta 5 por entrenador y 100 globales por hora. Cuando se supera un límite, la API devuelve `429`. Los contadores se reinician al reiniciar el backend.

## Pruebas automatizadas

El último resultado verificado por el equipo de PSP fue de **213/213 pruebas superadas** en el commit `1cc90c8`. La suite cubre autenticación, seguridad, controladores, validaciones, servicios, persistencia, tratamiento de JSON, generación de PDF y límites de uso.

Desde `backend`, ejecuta lo siguiente.

```powershell
.\mvnw.cmd clean test
```

Los informes se generan en `backend/target/surefire-reports/`. Las pruebas de integración que requieren MySQL se activan con `RUN_MYSQL_TESTS=true`. Antes de activarlas, prepara el esquema aislado `volleycoach_test` y configura `DB_URL`, `DB_USER` y `DB_PASSWORD` según la [guía de pruebas de MySQL](base-datos/README.md#pruebas-aisladas).

## Posibles mejoras futuras

- Completar la integración en React de las operaciones de intercambio JSON, descarga PDF y envío por correo.
- Automatizar las pruebas de extremo a extremo desde el navegador y su ejecución en GitHub Actions.
- Incorporar un historial de sesiones con filtros por fecha y objetivo.