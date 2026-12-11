# Archivo JSON de entrenamiento

Iván confirmó el 11/12/2026 el formato de intercambio v1 en UTF-8. Cada
archivo contiene un entrenamiento con 1–20 ejercicios, en orden de ejecución.
La fecha usa ISO `YYYY-MM-DD` y `jugadoresMaximos` admite `null`.

~~~json
{
  "version": 1,
  "entrenamiento": {
    "titulo": "Recepción y saque",
    "fecha": "2026-12-11",
    "objetivos": "Mejorar la recepción",
    "ejercicios": [{
      "titulo": "Recepción por parejas",
      "descripcion": "Recibir y dirigir el balón al colocador.",
      "tipo": "ANALITICO",
      "objetivos": ["RECEPCION"],
      "duracionMinutos": 15,
      "jugadoresMinimos": 2,
      "jugadoresMaximos": null,
      "material": [{"nombre": "balon", "cantidad": 2}]
    }]
  }
}
~~~

`ArchivoEntrenamientoDTO` contiene `Integer version` y `Entrenamiento entrenamiento`.
En `com.volleycoach.modelo.dao`, `EntrenamientoArchivoDAO` ofrece
`ArchivoEntrenamientoDTO leer(InputStream entrada)` y
`byte[] escribir(ArchivoEntrenamientoDTO archivo)`. El flujo queda abierto
y los errores técnicos se propagan con `ArchivoException`. Leer no guarda
datos. Exportar conserva los objetos recibidos.

El servicio valida versión, campos, catálogo, número de ejercicios y tamaño
de importación y exportación. El límite es **1 MiB = 1.048.576 bytes** del
JSON UTF-8, incluidos los caracteres multibyte. Un MB decimal son 1.000.000
bytes. Si se supera el límite, el servicio rechaza el archivo completo
antes de responder con una descarga. Probar 20/21 ejercicios y
1.048.576/1.048.577 bytes en el servicio.

MySQL conserva el ID de la sesión, el propietario y las claves de cada copia.
El archivo excluye ID de sesión y ejercicios, propietario, UUID temporales,
`ejercicioOrigenId` y `duracionTotal`. Los identificadores que lleguen en
la entrada se ignoran. El servicio pasa el ID autenticado a
`EntrenamientoDAO.guardar`, que obtiene claves nuevas y guarda toda la sesión
en una sola transacción. Dos importaciones del mismo archivo crean dos
sesiones independientes. Editar por CRUD conserva el ID de sesión, exige
que pertenezca al entrenador y puede sustituir las claves de las copias.

Los formatos de impresión y correo se coordinan en PSP. El contrato de
[CRUD de entrenamientos](contrato-entrenamientos.md) describe sus rutas y
respuestas.
