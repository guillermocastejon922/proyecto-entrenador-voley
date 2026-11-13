# Siguiente bloque AD: catálogo de materiales
Fecha: 13/11/2026. PROPUESTA de coordinación; no sustituye un acuerdo del equipo.

## No hacen falta tablas nuevas ahora
material(nombre PK) y ejercicio_material(ejercicio_id, material_nombre, cantidad) ya cubren el catálogo y su uso en ejercicios. No crear otra tabla de materiales, ni agregar un ID numérico al JSON.
Equipos, categorías y sesiones requieren un contrato posterior. No hay atributos definitivos suficientes para publicar su SQL de producción.

## Propuesta concreta para confirmar con Guille y Josele
Conservar los valores provisionales de frontend/src/datos/catalogos.js en josele 88025ca:
| Valor canónico en material.nombre y JSON material[].nombre | Etiqueta visual |
| --- | --- |
| balon | Balón |
| cono | Cono |
| red | Red |
| aro | Aro |
| peto | Peto |

Mantener nombre+cantidad en JSON. El campo nombre transportaría el valor canónico sin tildes, no la etiqueta. Esto es una propuesta; los ejemplos previos usan balón. Al aprobarla, actualizar ejemplos y validación del contrato común.
No ampliar la lista unilateralmente. No basar la igualdad del contrato en utf8mb4_unicode_ci, porque puede tratar variantes de tildes/mayúsculas como equivalentes.

## SQL preparado para después del acuerdo
Nombre previsto: base-datos/02_catalogo_materiales.sql.
Primero revisar la base seleccionada y todos los nombres ya presentes:
```sql
SELECT DATABASE();
SELECT nombre, HEX(nombre) AS bytes_nombre
FROM material
ORDER BY nombre;
```
Si existen variantes (p. ej. balón, BALON o espacios), detener la carga y acordar la normalización junto con sus FK; no borrar ni renombrar automáticamente. El INSERT siguiente evita duplicados bajo la collation de la tabla, pero NO convierte una variante existente en el nombre canónico.

Solo si el equipo confirma la lista y no hay variantes conflictivas:
```sql
-- Propuesta pendiente de confirmación. Seleccionar la BD conscientemente.
-- Para la aplicación: USE volleycoach;
-- Para pruebas aisladas: USE volleycoach_test;
START TRANSACTION;

INSERT INTO material (nombre)
SELECT propuesta.nombre
FROM (
    SELECT 'balon' AS nombre
    UNION ALL SELECT 'cono'
    UNION ALL SELECT 'red'
    UNION ALL SELECT 'aro'
    UNION ALL SELECT 'peto'
) AS propuesta
WHERE NOT EXISTS (
    SELECT 1 FROM material AS existente
    WHERE existente.nombre = propuesta.nombre
);

COMMIT;

SELECT nombre, HEX(nombre) AS bytes_nombre
FROM material
ORDER BY nombre;
```
El script no crea tablas, no elimina materiales adicionales y puede repetirse sin insertar los nombres equivalentes que ya existen. Ante error antes del COMMIT, hacer ROLLBACK y revisar el error. No ejecutar aquí ni en pruebas automáticas contra la base de trabajo.

## Contrato propuesto de MaterialDAO
```java
ArrayList<String> listar();
boolean existe(String nombre);
```
Listar ordena por nombre y devuelve lista vacía si no hay filas. Existe compara nombre exacto y devuelve false para null/no encontrado. No normaliza ni inserta. Errores de BD -> AccesoDatosException.
La implementación y tests locales pueden prepararse sin conocer el catálogo oficial. Revisar con Guille estas firmas antes de conectar su servicio. No crear un bean Material innecesario: una lista de nombres cubre esta propuesta.

## Preguntas concretas para Guille (y catálogo con Josele)
1. ¿Confirmamos balon, cono, red, aro, peto como valores canónicos de material.nombre y JSON, con tildes solo en las etiquetas?
2. ¿Te sirven MaterialDAO.listar() y existe(String), con coincidencia exacta? AD prepara DAO/tests; ¿te encargas de registro Spring, validación del servicio y del endpoint de catálogo si decidimos usarlo?
3. EntrenadorDAO/EjercicioDAO ya están implementados: ¿qué tarea de integración estás haciendo ahora para no duplicarla? Acordar normalización de email antes de cambiar el registro/login.

No hace falta esperar para preparar MaterialDAO con tests aislados y revisar documentación. Sí hay que cerrar nombres antes de cargar el catálogo compartido, y coordinar antes de editar servicios/seguridad comunes.

## Próximas entidades: solo preguntas de diseño
Tras el primer flujo real, concretar equipo y sus atributos, pertenencia N:M de entrenadores y rol, pertenencia de jugadores, significado de categoría (texto o catálogo), sesión por equipo, fecha/hora, objetivos y orden de ejercicios. La sesión necesita una copia histórica independiente del ejercicio original, incluidos materiales y objetivos.
No generar CREATE TABLE de esas entidades hasta acordar estas decisiones. No se bloquea el bloque actual por ello.

## Prompt breve para Codex local
Actualiza las referencias remotas sin perder mis cambios locales. Lee documentacion/CODEX_AD.md de origin/ivan y documentacion/siguiente-bloque-ad.md. Implementa el bloque MaterialDAO y sus pruebas sobre el esquema existente. Trata lista y firmas como propuesta revisable, no como aprobación del equipo. No ejecutes el catálogo compartido ni modifiques servicios de Guille. Al terminar, informa de pruebas ejecutadas/omitidas y decisiones pendientes.
