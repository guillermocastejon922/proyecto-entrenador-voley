# Contrato de inteligencia artificial — VolleyCoach

## 1. Información general

Proveedor: Groq.
Modelo: openai/gpt-oss-20b.
Coste: plan gratuito.
URL del backend: http://localhost:8080.

Ambos endpoints requieren una sesión autenticada y un token CSRF válido. La clave de Groq se configura exclusivamente en el backend.

## 2. Generar un ejercicio

**POST /api/ia/ejercicios**

Petición:

```json
{
    "indicaciones": "Crea un ejercicio de recepción para 12 jugadores infantiles de 15 minutos."
}
```

Respuesta HTTP 200:

```json
{
    "id": null,
    "titulo": "Recepción por parejas",
    "descripcion": "Organizar a los jugadores en seis parejas...",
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
```

React deberá rellenar el formulario de ejercicios con los datos recibidos. El entrenador podrá modificar cualquier campo.

Al confirmar, se utilizará POST /api/ejercicios para guardarlo en la biblioteca.

Si cancela, no se guardará nada.

## 3. Generar un entrenamiento

**POST /api/ia/entrenamientos**

Petición:

```json
{
    "indicaciones": "Genera un entrenamiento de 90 minutos para 12 jugadores infantiles centrado en recepción y saque."
}
```

Respuesta HTTP 200:

```json
{
    "titulo": "Recepción y saque infantil",
    "objetivos": "Mejorar la recepción y el saque.",
    "ejercicios": [
        {
            "id": null,
            "titulo": "Recepción por parejas",
            "descripcion": "Trabajo de recepción...",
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
```

El ejemplo muestra únicamente un ejercicio para ilustrar la estructura.

React deberá permitir:

- Seleccionar la fecha del entrenamiento.
- Revisar y modificar los ejercicios generados.
- Eliminar ejercicios de la sesión.
- Añadir otros ejercicios desde la biblioteca.
- Reordenar los ejercicios.
- Guardar opcionalmente un ejercicio generado en la biblioteca.
- Calcular la duración total.

Los ejercicios generados no se añadirán automáticamente a la biblioteca.

No es obligatorio incluir ejercicios de los tres tipos.

La persistencia definitiva de entrenamientos queda pendiente de integración.

## 4. Gestión de errores

- HTTP 400: indicaciones incorrectas.
- HTTP 401: usuario no autenticado.
- HTTP 403: acceso denegado o CSRF incorrecto.
- HTTP 503: error del servicio de IA, cuota agotada o respuesta inválida.

Ejemplo:

```json
{
    "codigo": "ERROR_IA",
    "mensaje": "Se ha alcanzado el límite de uso de la IA. Inténtalo más tarde.",
    "errores": {}
}
```

## 5. Requisitos de interfaz

- Mostrar un indicador de carga durante la generación.
- Deshabilitar el botón mientras se procesa la petición.
- Evitar peticiones duplicadas.
- Mostrar los mensajes de error del backend.
- Permitir continuar mediante creación manual si falla la IA.
- No guardar automáticamente las propuestas generadas.
- No enviar información personal innecesaria al proveedor de IA.

## 6. Estado

Los dos endpoints han sido implementados y probados mediante peticiones HTTP autenticadas. Quedan pendientes las pruebas automáticas específicas de IA y su integración completa con React.


## Limites de uso

Los endpoints de generacion de ejercicios y entrenamientos
comparten un limite de 10 peticiones por entrenador y hora
y 50 peticiones globales por hora.

Al superar el limite se devuelve HTTP 429 con el codigo
LIMITE_IA.

El frontend debe informar al usuario y evitar reintentos
automaticos inmediatos.