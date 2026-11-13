# Siguiente bloque AD: catálogo de materiales
Fecha: 13/11/2026. Acuerdos confirmados expresamente por Guille. Solo la lista definitiva del catálogo y su carga compartida siguen pendientes.

## No hacen falta tablas nuevas ahora
material(nombre PK) y ejercicio_material(ejercicio_id, material_nombre, cantidad) ya cubren el catálogo y su uso en ejercicios. No crear otra tabla de materiales, ni agregar un ID numérico al JSON.
Equipos, categorías y sesiones requieren un contrato posterior. No hay atributos definitivos suficientes para publicar su SQL de producción.

## Convención y cinco valores iniciales aceptados
Guille acepta estos cinco valores iniciales. Puede haber ampliaciones; la lista definitiva debe confirmarse con Guille y Josele:
| Valor canónico en material.nombre y JSON material[].nombre | Etiqueta visual |
| --- | --- |
| balon | Balón |
| cono | Cono |
| red | Red |
| aro | Aro |
| peto | Peto |

Mantener nombre+cantidad en JSON. El campo nombre transporta el valor canónico en minúsculas y sin tildes; la etiqueta visual puede contener tildes. Los ejemplos antiguos con balón no definen el valor canónico. Coordinar su corrección en el contrato común; Guille implementa la validación del servicio.
No ampliar la lista unilateralmente. No basar la igualdad del contrato en utf8mb4_unicode_ci, porque puede tratar variantes de tildes/mayúsculas como equivalentes.

## SQL preparado; carga compartida todavía no autorizada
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
-- BORRADOR: lista definitiva pendiente. NO ejecutar la carga compartida todavía.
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

## Contrato confirmado de MaterialDAO
```java
ArrayList<String> listar();
boolean existe(String nombre);
```
Listar ordena por nombre y devuelve lista vacía si no hay filas. Existe compara nombre exacto y devuelve false para null/no encontrado. No normaliza ni inserta. Errores de BD -> AccesoDatosException.
Implementar MaterialDAO, MaterialDAOImpl y pruebas aisladas sin esperar la lista definitiva. Las firmas y la comparación exacta están confirmadas; no crear un bean Material. La devolución de false para null es la política local propuesta para este caso límite y debe quedar probada.

## Reparto confirmado y coordinación restante
AD implementa DAO, pruebas de persistencia y prepara el SQL; Guille registra el DAO en PersistenciaConfig.java, crea GET /api/materiales y valida en EjercicioService. React consultará la API; MySQL será la fuente de verdad.
Guille confirma AuthService.java y PersistenciaConfig.java creados y EntrenadorDAO registrado. Se ocupa de registro, login, seguridad y CRUD de ejercicios. No modificar AuthService, SecurityConfig, AuthController, EjercicioService ni PersistenciaConfig sin coordinación previa.
Email: el servicio aplica trim().toLowerCase(Locale.ROOT) en registro y login. El DAO no normaliza.
No hace falta otro acuerdo para empezar el DAO y sus pruebas. Sí falta confirmar con Guille/Josele la lista definitiva antes de cargar el catálogo compartido.
Trabajar en ivan y comunicar resultados antes de otro Pull Request. No abrirlo automáticamente.
Guille reporta su rama sincronizada con main y 71 pruebas correctas, incluidas 7 MySQL; no es una ejecución realizada durante esta edición documental.

## Próximas entidades: solo preguntas de diseño
Tras el primer flujo real, concretar equipo y sus atributos, pertenencia N:M de entrenadores y rol, pertenencia de jugadores, significado de categoría (texto o catálogo), sesión por equipo, fecha/hora, objetivos y orden de ejercicios. La sesión necesita una copia histórica independiente del ejercicio original, incluidos materiales y objetivos.
No generar CREATE TABLE de esas entidades hasta acordar estas decisiones. No se bloquea el bloque actual por ello.

## Prompt breve para Codex local
Actualiza las referencias remotas sin perder mis cambios locales. Lee documentacion/CODEX_AD.md de origin/ivan y documentacion/siguiente-bloque-ad.md. Implementa el bloque MaterialDAO y sus pruebas sobre el esquema existente. Las firmas y la convención canónica están confirmadas; solo la lista definitiva y la carga compartida siguen pendientes. Prepara el SQL como borrador sin ejecutarlo. No ejecutes el catálogo compartido ni modifiques servicios de Guille. Al terminar, informa de pruebas ejecutadas/omitidas y decisiones pendientes para comunicarlo al equipo antes de otro PR. No abras un PR automáticamente.
