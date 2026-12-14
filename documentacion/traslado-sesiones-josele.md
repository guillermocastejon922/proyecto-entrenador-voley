# Traslado de sesiones provisionales de Josele

El commit `3133d5f` documenta `sesion_entrenamiento` con `id`,
`entrenador_id`, `titulo`, `fecha`, `objetivos` y `ejercicios` JSON.
Las filas están en el MySQL de Josele. El DDL relacional se puede aplicar
por separado. La transición de su frontend y DAO provisional depende de
verificar los ejemplos migrados antes de activar la nueva persistencia allí.

## Inventario y exportación de solo lectura

Josele confirma la base activa y el esquema antes de exportar.

~~~sql
SELECT DATABASE();
SHOW CREATE TABLE sesion_entrenamiento;
SELECT s.entrenador_id, COUNT(*) AS sesiones, MIN(s.fecha), MAX(s.fecha)
FROM sesion_entrenamiento s
GROUP BY s.entrenador_id ORDER BY s.entrenador_id;

SELECT s.id, s.entrenador_id, s.fecha, CHAR_LENGTH(s.objetivos) AS longitud_objetivos,
       JSON_TYPE(s.ejercicios) AS tipo_json, JSON_LENGTH(s.ejercicios) AS ejercicios
FROM sesion_entrenamiento s ORDER BY s.id;

SELECT s.id AS sesion_origen, s.entrenador_id AS entrenador_origen, e.email,
       s.titulo, s.fecha, s.objetivos, s.ejercicios
FROM sesion_entrenamiento s
LEFT JOIN entrenador e ON e.id = s.entrenador_id
ORDER BY s.id;
~~~

Exportar el último resultado en UTF-8 con campos escapados correctamente
para conservar saltos de línea y JSON. Un listado explícito y verificado de
propietarios puede sustituir el email si el equipo prefiere usar otra
referencia. Intercambiar el archivo por un canal acordado y fuera de Git.
Los hashes y las contraseñas de las cuentas quedan fuera de la exportación.

## Propuesta de DML después de recibir las filas

1. Acordar un mapa de ID de entrenador de origen a ID de entrenador
   existente en destino, verificado por email u otra referencia acordada.
   Detenerse ante cualquier cuenta ausente, discrepancia o ambigüedad.
2. Revisar todas las filas y arreglar cualquier incompatibilidad con Josele.
   Confirmar array JSON, orden, longitud de campos, cantidades, tipos,
   mínimo y máximo nullable, objetivos y nombres de materiales exactos.
   `JSON_TABLE` con `FOR ORDINALITY` puede inventariar las copias, usando
   ordinal menos uno para `posicion`. Conservar los nulos de máximo y
   comprobar los campos antes de convertirlos a tipos SQL. Si los datos
   contienen IDs de ejercicios o UUID temporales, se conservan solo en
   la exportación de origen.
3. Generar y guardar fuera de Git un lote DML reproducible para esas filas.
   Reservar en el mapa un ID de destino explícito e invariable por sesión
   de origen. Se puede conservar el ID de origen si está libre en el
   destino. Usar un intervalo acordado y comprobar todas las colisiones
   antes del primer intento. Ejecutar el mismo lote con `START TRANSACTION`,
   un `INSERT` de cabecera por sesión y sus copias ordenadas. Recuperar la
   clave de cada copia con `LAST_INSERT_ID()` inmediatamente después de su
   inserción para las relaciones. Usar los IDs de entrenador del mapa y
   valores exactos comprobados. Ejecutar sin `INSERT IGNORE` ni upserts,
   abortar al primer error y hacer rollback. Los IDs fijos hacen que un
   segundo intento tras un commit choque con la PK. Si hay un corte de
   conexión durante el commit, comprobar el mapa antes de reintentar.
   Coordinar el lote con las escrituras normales del destino.
4. Antes de confirmar el DML, comparar por el mapa cada cabecera y sus
   órdenes, cantidades, máximos y relaciones con el inventario exportado.
   Repetir la verificación desde otra conexión después del commit. Mantener
   el archivo de origen y el mapa para auditar el traslado y comprobarlo
   con Josele antes de cambiar su entorno.

~~~sql
-- Por cada sesión, sustituir ? por el ID de destino verificado del mapa.
SELECT t.id, t.entrenador_id, t.titulo, t.fecha, t.objetivos,
       c.id AS copia_id, c.posicion, c.titulo, c.descripcion, c.tipo,
       c.duracion_minutos, c.jugadores_minimos, c.jugadores_maximos
FROM entrenamiento t LEFT JOIN entrenamiento_ejercicio c ON c.entrenamiento_id = t.id
WHERE t.id = ? ORDER BY c.posicion;

SELECT c.posicion, o.objetivo_codigo
FROM entrenamiento_ejercicio c
JOIN entrenamiento_objetivo o ON o.entrenamiento_ejercicio_id = c.id
WHERE c.entrenamiento_id = ? ORDER BY c.posicion, o.objetivo_codigo;

SELECT c.posicion, m.material_nombre, HEX(m.material_nombre), m.cantidad
FROM entrenamiento_ejercicio c
JOIN entrenamiento_material m ON m.entrenamiento_ejercicio_id = c.id
WHERE c.entrenamiento_id = ? ORDER BY c.posicion, m.material_nombre;
~~~

La propuesta queda condicionada al inventario real y la autorización del
traslado. La importación ordinaria de archivos sigue creando una sesión nueva
por cada importación válida.
