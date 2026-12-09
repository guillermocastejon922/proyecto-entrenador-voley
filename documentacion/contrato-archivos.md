# Contrato de importación y exportación - VolleyCoach

## Exportar ejercicios

GET /api/ejercicios/exportar

Devuelve un archivo JSON con los ejercicios de la biblioteca del entrenador autenticado.

Nombre del archivo: ejercicios-volleycoach.json.

Content-Type: application/json.

## Importar ejercicios

POST /api/ejercicios/importar

Content-Type: multipart/form-data.

Nombre del campo del archivo: archivo.

Requiere autenticación mediante sesión y token CSRF.

### Formato JSON

```json
{
  "version": 1,
  "ejercicios": [
    {
      "titulo": "Recepción por parejas",
      "descripcion": "Practicar la recepción",
      "tipo": "ANALITICO",
      "objetivos": ["RECEPCION"],
      "duracionMinutos": 15,
      "jugadoresMinimos": 2,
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

### Respuesta correcta de importación propuesta

HTTP 201

```json
{
  "mensaje": "Ejercicios importados correctamente.",
  "importados": 1
}
```

## Validaciones

- Tamaño máximo del archivo: 1 MB.
- Versión admitida: 1.
- Entre 1 y 100 ejercicios por importación.
- Validaciones habituales de los ejercicios.
- Materiales pertenecientes al catálogo oficial.
- Se ignoran los identificadores originales.
- Los ejercicios pertenecen al entrenador autenticado.
- No se sobrescriben ejercicios existentes.
- Si falla algún ejercicio, no se guarda ninguno.

## Respuestas HTTP previstas

- 200: exportación correcta.
- 201: importación correcta.
- 400: archivo o datos incorrectos.
- 401: usuario no autenticado.
- 403: acceso denegado o CSRF incorrecto.
- 413: archivo demasiado grande.
- 500: error interno.

## Implementación en React

- Añadir un botón «Exportar ejercicios».
- Añadir un botón «Importar ejercicios».
- Permitir seleccionar archivos JSON.
- Mostrar el resultado de la importación.
- Actualizar la biblioteca tras una importación correcta.
- Deshabilitar los botones durante las peticiones.

## Estado

Contrato provisional. DTO, excepciones, límites de tamaño y servicio de validación implementados.

Pendiente de integrar el DAO de archivos, la persistencia mediante transacciones JDBC y los controladores REST.