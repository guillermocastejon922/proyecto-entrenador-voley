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

- Tamaño máximo al importar y exportar: 1 MiB (1.048.576 bytes UTF-8).
  Un MB decimal son 1.000.000 bytes. Contar los bytes, incluidos los
  caracteres multibyte, y bloquear la descarga si el resultado supera el límite.
- Versión admitida: 1.
- Entre 1 y 100 ejercicios por importación.
- Entre 0 y 100 por exportación. La biblioteca vacía se representa con
  `"ejercicios":[]`. Al superar un límite se rechaza la descarga completa.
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

El contrato de datos v1 está confirmado. `EjercicioArchivoDAO` lee un
`InputStream` ajeno y lo deja abierto. Escribe un `byte[]` UTF-8 sin
identificadores ni propietario, conservando el DTO recibido. La lectura
ignora los IDs de entrada y no persiste el contenido.
`EjercicioDAO.guardarLote(int entrenadorId, ArrayList<Ejercicio> ejercicios)`
guarda los ejercicios validados en una transacción.

Guille mantiene la coordinación con `ArchivoEjerciciosService`, el registro en
Spring y la activación de rutas. Quedan por conectar los límites de tamaño
y los controles de exportación. Probar en el servicio 100/101 ejercicios y
1.048.576/1.048.577 bytes en ambas direcciones.
