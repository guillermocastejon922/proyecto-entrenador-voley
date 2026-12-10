# Arranque del backend de VolleyCoach

## Requisitos

- Java 21 o compatible.
- MySQL en funcionamiento.
- Base de datos volleycoach instalada.
- API Key de Groq.
- API Key de Brevo.

## Arranque en Windows

Desde la carpeta backend, ejecutar:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\arrancar.ps1
```

## Configuracion local opcional

Crear un archivo .env.local dentro de backend:

```ini
DB_URL=jdbc:mysql://localhost:3306/volleycoach
DB_USER=root
DB_PASSWORD=
GROQ_API_KEY=
BREVO_API_KEY=
```

Completar los valores con las credenciales propias.

Si el archivo no existe, el script solicita los datos
manualmente.

## Seguridad

El archivo .env.local esta excluido de Git.
Nunca se deben subir contrasenas ni claves privadas.
El archivo contiene secretos en texto plano y debe
mantenerse protegido.

## Pruebas

Ejecutar:

```powershell
.\mvnw.cmd clean test
```

Para incluir las pruebas de MySQL, configurar una base
de datos de pruebas y activar RUN_MYSQL_TESTS=true.

## Limites de servicios externos

- IA: 10 peticiones por entrenador y hora.
- IA: 50 peticiones globales por hora.
- Correo: 5 peticiones por entrenador y hora.
- Correo: 100 peticiones globales por hora.

Al superar los limites internos se devuelve HTTP 429.
Los contadores se reinician al reiniciar el backend.