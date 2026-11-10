# VolleyCoach · Crear un ejercicio

Este documento define los datos que React enviará a Spring cuando un entrenador pulse «Guardar ejercicio» y la respuesta que recibirá si se guarda correctamente.

## 1. Petición que envía React

| Propiedad | Valor |
|---|---|
| Método HTTP | `POST` |
| Ruta | `/api/ejercicios` |
| Tipo de contenido | `application/json` |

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
    { "nombre": "cono", "cantidad": 3 },
    { "nombre": "balón", "cantidad": 4 }
  ]
}
```

El ejercicio admite entre 2 y 8 jugadores, ambos incluidos. Las cantidades de material corresponden al ejercicio completo. En este ejemplo se necesitan 3 conos y 4 balones en total.

Spring obtiene la identidad del entrenador a partir de su sesión. MySQL genera el identificador del ejercicio al guardarlo. Por eso React no incluye `entrenadorId` ni `id` en la petición.

## 2. Respuesta cuando se guarda correctamente

Spring devuelve el estado **HTTP 201 Created** y el ejercicio guardado. En este ejemplo, MySQL le ha asignado el identificador `7`.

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
    { "nombre": "cono", "cantidad": 3 },
    { "nombre": "balón", "cantidad": 4 }
  ]
}
```

## 3. Reglas de los campos

| Campo | Regla |
|---|---|
| `titulo` | Texto obligatorio. Debe contener al menos un carácter después de quitar los espacios de los extremos. Máximo propuesto de 120 caracteres. |
| `descripcion` | Texto obligatorio. Debe explicar cómo se realiza el ejercicio. Máximo propuesto de 5.000 caracteres. |
| `tipo` | Un único valor entre `ANALITICO`, `SINTETICO` y `GLOBAL`. |
| `objetivos` | Array con al menos un objetivo y sin valores repetidos. Se admiten `RECEPCION`, `SAQUE`, `DEFENSA`, `COLOCACION`, `ATAQUE`, `BLOQUEO` y `PREPARACION_FISICA`. |
| `duracionMinutos` | Número entero mayor que 0. |
| `jugadoresMinimos` | Número entero mayor o igual que 1. |
| `jugadoresMaximos` | Campo opcional. Si se indica, debe ser un entero mayor o igual que `jugadoresMinimos`. Si se omite o vale `null`, el ejercicio no tiene un máximo definido. |
| `material` | Array de objetos. Cada objeto representa un material y contiene `nombre` y `cantidad`. Si el ejercicio no necesita material, se envía `[]`. |
| `material[].nombre` | Nombre del material, por ejemplo `"cono"` o `"balón"`. Debe contener al menos un carácter después de quitar los espacios de los extremos. |
| `material[].cantidad` | Número entero mayor que 0. Indica cuántas unidades de ese material se necesitan en total. |

El mínimo y el máximo pueden coincidir. Por ejemplo, un ejercicio de 6 contra 6 que necesita exactamente 12 jugadores tendrá `jugadoresMinimos` y `jugadoresMaximos` con valor `12`.

## 4. Respuesta cuando los datos son incorrectos

Spring devuelve **HTTP 400 Bad Request** si algún campo incumple las reglas. El objeto `errores` indica qué campos debe corregir el entrenador.

Por ejemplo, si se envían `duracionMinutos` con valor `0`, `jugadoresMinimos` con valor `6` y `jugadoresMaximos` con valor `4`, la respuesta será:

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