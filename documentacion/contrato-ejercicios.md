# VolleyCoach · Contrato de creación de ejercicios

**Versión revisada: 11/11/2026**

Este documento define los datos que React enviará a Spring Boot cuando un entrenador cree un ejercicio, las reglas de validación y las respuestas del backend.

Su objetivo es mantener un contrato común entre Guille (Spring Boot), Iván (MySQL y DAO) y Josele (React).

## 1. Crear un ejercicio

| Propiedad | Valor |
|---|---|
| Método HTTP | `POST` |
| Ruta | `/api/ejercicios` |
| Content-Type | `application/json` |
| Respuesta correcta | `201 Created` |
| Respuesta de validación incorrecta | `400 Bad Request` |

### Ejemplo de petición

```json
{
  "titulo": "Recepción en parejas",
  "descripcion": "Un jugador saca y su compañero recibe hacia una zona marcada con conos. Cambian de rol cada cinco saques.",
  "tipo": "ANALITICO",
  "objetivos": ["RECEPCION", "SAQUE"],
  "duracionMinutos": 12,
  "jugadoresMinimos": 2,
  "jugadoresMaximos": 8,
  "material": [
    {
      "nombre": "cono",
      "cantidad": 3
    },
    {
      "nombre": "balon",
      "cantidad": 4
    }
  ]
}
```

Las cantidades corresponden al ejercicio completo, no a cada jugador.

El entrenador no envía `id` ni `entrenadorId`. El backend obtiene su identidad de la sesión autenticada y MySQL genera el identificador.

## 2. Respuesta correcta

Si se guarda correctamente, Spring devuelve `HTTP 201 Created` junto con el ejercicio creado.

```json
{
  "id": 7,
  "titulo": "Recepción en parejas",
  "descripcion": "Un jugador saca y su compañero recibe hacia una zona marcada con conos. Cambian de rol cada cinco saques.",
  "tipo": "ANALITICO",
  "objetivos": ["RECEPCION", "SAQUE"],
  "duracionMinutos": 12,
  "jugadoresMinimos": 2,
  "jugadoresMaximos": 8,
  "material": [
    {
      "nombre": "cono",
      "cantidad": 3
    },
    {
      "nombre": "balon",
      "cantidad": 4
    }
  ]
}
```

## 3. Reglas de validación

| Campo | Regla |
|---|---|
| `titulo` | Obligatorio, no vacío tras quitar espacios exteriores. |
| `descripcion` | Obligatoria, no vacía tras quitar espacios exteriores. |
| `tipo` | Obligatorio. `ANALITICO`, `SINTETICO` o `GLOBAL`. |
| `objetivos` | Array obligatorio con al menos un objetivo, sin repetidos. |
| `duracionMinutos` | Entero mayor que 0. |
| `jugadoresMinimos` | Entero mayor o igual que 1. |
| `jugadoresMaximos` | Opcional. Si existe, debe ser mayor o igual que `jugadoresMinimos`. |
| `material` | Array de materiales, que puede estar vacío. |
| `material[].nombre` | Nombre perteneciente al catálogo oficial. |
| `material[].cantidad` | Entero mayor que 0. |

Los límites propuestos anteriormente para título (120 caracteres) y descripción (5.000 caracteres) quedan pendientes de confirmación antes de aplicarlos como restricciones definitivas.

### Objetivos permitidos

Los objetivos tendrán un catálogo fijo para esta primera versión:

- `RECEPCION`
- `SAQUE`
- `DEFENSA`
- `COLOCACION`
- `ATAQUE`
- `BLOQUEO`
- `PREPARACION_FISICA`

React mostrará los nombres legibles, pero enviará los códigos establecidos.

Un mismo ejercicio puede trabajar varios objetivos, pero ninguno podrá repetirse.

### Número de jugadores

`jugadoresMinimos` es obligatorio.

`jugadoresMaximos` es opcional:

- Si no se indica o se envía `null`, no habrá un máximo definido.
- Si se indica, debe ser mayor o igual que el mínimo.
- Ambos valores pueden coincidir.

Ejemplo: un ejercicio que necesita exactamente 12 jugadores tendrá mínimo 12 y máximo 12.

## 4. Catálogo de materiales

**Decisión funcional confirmada:** los entrenadores no escribirán libremente los nombres de los materiales.

React mostrará un selector que utilizará un catálogo común de nombres normalizados.

Cada material seleccionado tendrá una cantidad entera positiva.

Por ejemplo:

```json
{
  "material": [
    {
      "nombre": "cono",
      "cantidad": 3
    },
    {
      "nombre": "balon",
      "cantidad": 4
    }
  ]
}
```

### Reglas

1. El usuario seleccionará materiales de la lista disponible.
2. No podrá introducir un nombre arbitrario.
3. El backend comprobará que cada nombre pertenece al catálogo autorizado.
4. No se permitirá repetir el mismo material dentro de un ejercicio.
5. Si no necesita material, se enviará `"material": []`.
6. Las cantidades serán enteros positivos.
7. Los filtros de la biblioteca reutilizarán el mismo catálogo.

Esto evitará registrar diferentes variantes para un único concepto, como «bola», «pelota» y «balón».

Guille y Josele aprobaron el catálogo el 08/12/2026. Los valores exactos
enviados en JSON son `balon`, `cono`, `red`, `aro` y `peto`. Las etiquetas
visuales pueden llevar tilde, como «Balón». La ejecución y la verificación de
la carga en MySQL siguen pendientes.

Se mantiene provisionalmente el formato `nombre` + `cantidad` ya acordado con React. Cualquier cambio a identificadores numéricos deberá coordinarse con Iván y Josele.

## 5. Tipos de ejercicios

Cada ejercicio individual tendrá un tipo:

- `ANALITICO`
- `SINTETICO`
- `GLOBAL`

En la creación de un ejercicio, el entrenador seleccionará el tipo correspondiente.

**Regla importante para el futuro módulo de sesiones:**

No será obligatorio que una sesión incluya ejercicios de los tres tipos.

Si una sesión no contiene alguno, React podrá mostrar un aviso informativo, pero el entrenador podrá guardarla igualmente.

Este aviso no debe convertirse en una restricción del backend que impida guardar la sesión.

## 6. Errores de validación

Cuando los datos no sean válidos, Spring devolverá `HTTP 400 Bad Request`.

Ejemplo:

```json
{
  "codigo": "DATOS_INVALIDOS",
  "mensaje": "Revisa los datos del ejercicio.",
  "errores": {
    "duracionMinutos": "La duración debe ser mayor que cero.",
    "jugadoresMaximos": "El máximo de jugadores debe ser mayor o igual que el mínimo."
  }
}
```

El objeto `errores` permitirá que React muestre un mensaje junto al campo correspondiente.

También deberán detectarse objetivos desconocidos, objetivos repetidos, materiales no autorizados, materiales duplicados y cantidades incorrectas.

Otras respuestas del contrato general:

| Estado HTTP | Significado |
|---|---|
| `400` | Datos inválidos |
| `401` | Entrenador no autenticado |
| `403` | Operación no permitida |
| `404` | Ejercicio inexistente o no accesible |
| `409` | Conflicto |
| `500` | Error interno controlado |

No se devolverán contraseñas, datos internos de conexión ni trazas de errores.

## 7. Responsabilidades

**Josele — React**

Implementará el formulario, los selectores de objetivos y materiales, los mensajes de validación y las peticiones HTTP.

**Guille — Spring Boot**

Validará los datos recibidos, comprobará la identidad del entrenador, aplicará las reglas de negocio y devolverá respuestas HTTP coherentes.

**Iván — MySQL y DAO**

Implementará la persistencia de ejercicios, objetivos y materiales siguiendo el contrato acordado, mediante JDBC y DAO.

Los tres utilizarán los mismos nombres de campos y estructuras JSON.

## 8. Estado de implementación

Este documento define el comportamiento esperado, pero no implica que todos los endpoints y validaciones estén ya implementados.

Actualmente se ha preparado el modelo de ejercicios y se han realizado pruebas iniciales de intercambio JSON con Spring Boot.

Queda pendiente completar las validaciones, conectar el servicio
