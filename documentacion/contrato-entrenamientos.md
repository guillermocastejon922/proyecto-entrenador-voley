# Contrato de entrenamientos - VolleyCoach

## Funcionalidad

Se reutilizarán las pantallas de entrenamientos existentes en React.

Los entrenadores podrán crear sesiones manualmente o mediante IA, editarlas, guardarlas, duplicarlas, eliminarlas y compartirlas por correo electrónico.

## Endpoints REST

| Método | Ruta | Respuesta correcta |
|---|---|---|
| GET | /api/entrenamientos | 200 |
| GET | /api/entrenamientos/{id} | 200 |
| POST | /api/entrenamientos | 201 |
| PUT | /api/entrenamientos/{id} | 204 |
| DELETE | /api/entrenamientos/{id} | 204 |

Todas las operaciones requieren autenticación. Las operaciones de escritura requieren token CSRF.

## Ejemplo JSON de creación

```json
{
  "titulo": "Recepción y saque",
  "fecha": "2026-12-10",
  "objetivos": "Mejorar la recepción y la precisión del saque",
  "ejercicios": [
    {
      "titulo": "Recepción por parejas",
      "descripcion": "Realizar recepciones dirigidas",
      "tipo": "ANALITICO",
      "objetivos": ["RECEPCION"],
      "duracionMinutos": 20,
      "jugadoresMinimos": 6,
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

## Respuesta del servidor

El servidor devolverá el entrenamiento con su identificador numérico y la duración total calculada.

Los identificadores definitivos serán asignados por MySQL.

## Identificadores temporales

React puede continuar utilizando crypto.randomUUID() para gestionar los borradores y las copias temporales.

Antes de enviar un entrenamiento al backend, deberá eliminar los UUID temporales, los identificadores de los ejercicios y el campo ejercicioOrigenId.

## Copias independientes

Al añadir un ejercicio de la biblioteca se crea una copia independiente.

El entrenador podrá modificar libremente:

- Título.
- Descripción.
- Tipo.
- Objetivos.
- Duración.
- Número de jugadores.
- Materiales y cantidades.

Modificar o eliminar una copia no afecta a la biblioteca ni a otros entrenamientos.

## Validaciones

- Título obligatorio: máximo 200 caracteres.
- Fecha obligatoria: formato YYYY-MM-DD.
- Objetivos obligatorios: máximo 2000 caracteres.
- Entre 1 y 20 ejercicios al guardar definitivamente.
- Validaciones habituales de cada ejercicio.
- Materiales pertenecientes al catálogo oficial.
- Duración total calculada automáticamente.
- El orden de la lista determina el orden de realización.

Los borradores locales de React pueden estar vacíos, pero no se podrán guardar definitivamente sin ejercicios.

## Inteligencia artificial

Utilizar POST /api/ia/entrenamientos.

El resultado debe poder editarse antes de guardarlo.

Los ejercicios generados no se incorporan automáticamente a la biblioteca.

## Compartir por correo

Utilizar POST /api/correo/entrenamientos, siguiendo contrato-correo.md.

## Seguridad y errores

- 400: datos incorrectos.
- 401: usuario no autenticado.
- 403: acceso denegado o CSRF incorrecto.
- 404: entrenamiento inexistente o perteneciente a otro entrenador.
- 500: error interno.

## Estado

El esquema y las firmas JDBC están confirmados. `EntrenamientoDAOImpl`
implementa el CRUD con copias ordenadas y filtro de propietario.
Guille debe registrar el DAO y el servicio y activar el controlador antes
de exponer las rutas. La pantalla de entrenamientos existente se reutilizará.
El [contrato JSON de intercambio](contrato-archivo-entrenamiento.md) define
la descarga e importación de una sesión.
