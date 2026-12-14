# Modelo de datos de VolleyCoach

~~~mermaid
erDiagram
    ENTRENADOR ||--o{ EJERCICIO : posee
    ENTRENADOR ||--o{ ENTRENAMIENTO : posee
    EJERCICIO ||--o{ EJERCICIO_OBJETIVO : tiene
    OBJETIVO ||--o{ EJERCICIO_OBJETIVO : referencia
    EJERCICIO ||--o{ EJERCICIO_MATERIAL : usa
    MATERIAL ||--o{ EJERCICIO_MATERIAL : referencia
    ENTRENAMIENTO ||--o{ ENTRENAMIENTO_EJERCICIO : ordena
    ENTRENAMIENTO_EJERCICIO ||--o{ ENTRENAMIENTO_OBJETIVO : tiene
    OBJETIVO ||--o{ ENTRENAMIENTO_OBJETIVO : referencia
    ENTRENAMIENTO_EJERCICIO ||--o{ ENTRENAMIENTO_MATERIAL : usa
    MATERIAL ||--o{ ENTRENAMIENTO_MATERIAL : referencia
~~~

| Relación | Clave primaria | Otras columnas y referencias |
| --- | --- | --- |
| `entrenador` | `id` | `nombre`, `email` único, `password_hash` |
| `ejercicio` | `id` | `entrenador_id → entrenador.id`, título, descripción, tipo, duración, mínimo y máximo |
| `objetivo` | `codigo` | Catálogo de códigos exactos |
| `ejercicio_objetivo` | `ejercicio_id, objetivo_codigo` | Referencias a ejercicio y objetivo |
| `material` | `nombre` | Catálogo de nombres exactos |
| `ejercicio_material` | `ejercicio_id, material_nombre` | Referencias a ejercicio y material, `cantidad` positiva |
| `entrenamiento` | `id INT AUTO_INCREMENT` | `entrenador_id INT NOT NULL → entrenador.id`, `titulo VARCHAR(200) NOT NULL`, `fecha DATE NOT NULL`, `objetivos VARCHAR(2000) NOT NULL` |
| `entrenamiento_ejercicio` | `id INT AUTO_INCREMENT` | `entrenamiento_id INT NOT NULL → entrenamiento.id`, `posicion INT NOT NULL`, `titulo TEXT NOT NULL`, `descripcion TEXT NOT NULL`, `tipo VARCHAR(10) NOT NULL`, `duracion_minutos INT NOT NULL`, `jugadores_minimos INT NOT NULL`, `jugadores_maximos INT NULL` |
| `entrenamiento_objetivo` | `entrenamiento_ejercicio_id, objetivo_codigo` | `entrenamiento_ejercicio_id INT NOT NULL → entrenamiento_ejercicio.id`, `objetivo_codigo VARCHAR(32) NOT NULL → objetivo.codigo` |
| `entrenamiento_material` | `entrenamiento_ejercicio_id, material_nombre` | `entrenamiento_ejercicio_id INT NOT NULL → entrenamiento_ejercicio.id`, `material_nombre VARCHAR(100) NOT NULL → material.nombre`, `cantidad INT NOT NULL` |

Cada sesión tiene copias independientes de la biblioteca. La posición empieza
en cero y es única por entrenamiento. La duración total se calcula a partir
de las copias. InnoDB aplica cascada de sesión a copias y de cada copia a sus
relaciones, y restringe los borrados hacia entrenador y catálogos referenciados.
Los checks aseguran tipo válido, posición no negativa, duración, cantidad y
mínimo positivos, y máximo nulo o mayor o igual al mínimo. El DAO de sesiones y
el guardado por lote comprueban la igualdad exacta del catálogo dentro de la
transacción para conservar mayúsculas, tildes y espacios.

El diagrama externo de FigJam queda pendiente. El [DDL incremental](../base-datos/04_entrenamientos_relacional.sql)
contiene los índices, restricciones y collations.
