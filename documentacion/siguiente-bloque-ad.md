# Bloque AD: catálogo de materiales

Actualizado el 17/11/2026. Reparto y resultados completos en [CODEX_AD.md](CODEX_AD.md).
Este estado sustituye las instrucciones antiguas de implementación.

MaterialDAO ya existía y se conserva sin cambios:
ArrayList<String> listar(); boolean existe(String nombre).

MaterialDAOImpl está implementado: listado ordenado, comparación binaria exacta
de mayúsculas/tildes/espacios, false para null/inexistente, recursos cerrados y
AccesoDatosException con causa SQL. Sin inserciones, normalizaciones, tablas nuevas
ni bean Material. Se reutilizan material(nombre PK) y ejercicio_material.
JSON conserva nombre+cantidad, sin ID numérico.

AD entrega DAO, pruebas y borrador SQL. Guille se encarga de integración en
PersistenciaConfig, servicios, controladores y seguridad. MaterialService y
MaterialController ya existen; no duplicarlos ni editarlos desde AD.
Josele mantiene React, que consultará la API. La fuente del catálogo será MySQL.

base-datos/02_catalogo_materiales.sql está preparado y NO se ha ejecutado.
Propuesta: balon, cono, red, aro y peto; etiquetas visuales con tildes si procede.
Lista definitiva y carga compartida pendientes de confirmación por Guille/Josele.
Antes de cargar: revisar base activa, nombres y HEX(nombre). Ante variantes,
acordar su tratamiento con sus FK; no borrar ni renombrar variantes.
No automatizar la carga al arrancar ni ejecutarla en pruebas sobre volleycoach.

Resultado local: 106 correctas, 0 fallidas/errores y 15 omitidas; incluye 8 unitarias
nuevas correctas. Las 8 nuevas MySQL y las 7 anteriores requieren configuración
externa de volleycoach_test y RUN_MYSQL_TESTS=true, ausentes en esta ejecución.
Las 101 comunicadas por Guille son un resultado suyo, no de esta ejecución.

Siguiente paso: Guille integra el DAO; ejecutar las pruebas MySQL pendientes y
confirmar la lista antes de cualquier carga compartida.
Entrega con commit/push a ivan, sin merge a main ni PR automático.
Equipos, categorías y sesiones esperan un contrato posterior; no crear sus tablas.