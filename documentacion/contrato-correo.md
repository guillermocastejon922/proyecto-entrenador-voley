# Contrato de correo electrónico - VolleyCoach

## Funcionalidad

Permite al entrenador compartir un entrenamiento completo por correo electrónico mediante la API externa de Brevo.

## Endpoint

**POST /api/correo/entrenamientos**

Requiere autenticación mediante sesión y token CSRF, al igual que el resto de peticiones POST protegidas.

### Ejemplo de JSON

```json
{
  "destinatario": "destinatario@ejemplo.com",
  "fecha": "2026-12-09",
  "entrenamiento": {
    "titulo": "Entrenamiento de recepción",
    "objetivos": "Mejorar la recepción",
    "ejercicios": [
      {
        "titulo": "Recepción por parejas",
        "descripcion": "Realizar recepciones dirigidas.",
        "tipo": "ANALITICO",
        "objetivos": ["RECEPCION"],
        "duracionMinutos": 15,
        "jugadoresMinimos": 12,
        "jugadoresMaximos": 12,
        "material": [
          {
            "nombre": "balon",
            "cantidad": 6
          }
        ]
      }
    ]
  }
}
```

## Respuestas HTTP

| Código | Significado |
|---|---|
| 200 | Correo aceptado por Brevo |
| 400 | Datos incorrectos |
| 401 | Usuario no autenticado |
| 403 | Acceso denegado o CSRF incorrecto |
| 429 | Límite de envíos alcanzado |
| 503 | Servicio de correo no disponible |

### Respuesta correcta

```json
{
  "mensaje": "Correo aceptado para su envío.",
  "messageId": "identificador-de-brevo"
}
```

## Validaciones

- Correo electrónico obligatorio y válido.
- Fecha obligatoria en formato YYYY-MM-DD.
- Título de hasta 200 caracteres.
- Objetivos de hasta 2.000 caracteres.
- Entre 1 y 20 ejercicios.
- Validaciones habituales de cada ejercicio.
- Materiales pertenecientes al catálogo de MySQL.
- Máximo de cinco intentos de envío por entrenador cada hora.
- Máximo de cien intentos globales cada hora.

Los contadores se almacenan en memoria y se reinician al reiniciar el servidor.

## Implementación en React

1. Añadir un botón «Enviar por correo» en la pantalla de entrenamiento.
2. Mostrar un formulario solicitando el correo del destinatario.
3. Enviar el entrenamiento actual al endpoint.
4. Deshabilitar el botón mientras se procesa la petición.
5. Mostrar un mensaje de confirmación o el error correspondiente.

El entrenamiento puede haber sido creado manualmente o mediante inteligencia artificial.

El envío no guarda ni modifica el entrenamiento en la base de datos.

## Configuración del backend

La API Key se obtiene mediante la variable de entorno BREVO_API_KEY.

React no debe conocer esta clave ni comunicarse directamente con Brevo.

## Estado

Integración con Spring Boot implementada y comprobada mediante envíos reales. Validación del catálogo comprobada y cinco pruebas automatizadas del límite de envíos superadas.

Pendiente de integración con React.