# Catálogo de materiales

Actualizado el 08/12/2026. El estado general y el reparto están en
[CODEX_AD.md](CODEX_AD.md).

## Estado tras la integración

`MaterialDAOImpl` y sus pruebas unitarias y de MySQL ya están implementados.
El DAO reutiliza `material(nombre)`, lista los nombres ordenados y comprueba su
igualdad exacta, incluidas mayúsculas, tildes y espacios. Los ejercicios
conservan nombre y cantidad en el JSON y reutilizan `ejercicio_material`.

`origin/integracion-06-12` registra el DAO y `MaterialService`, activa
`MaterialController` para `GET /api/materiales` y corrige el origen CORS
predeterminado a `http://localhost:5173`.

Guille comunica **121 pruebas correctas, ninguna fallida ni omitida**, y
comprobaciones con Postman y MySQL de autenticación, CRUD de ejercicios y
materiales para la integración del 06/12/2026. La ejecución local anterior, del
17/11/2026, registró **106 correctas y 15 omitidas**. El detalle de ambas
referencias está en [Persistencia JDBC](persistencia-jdbc.md).

## Siguiente trabajo de AD

Guille y Josele aprobaron el 08/12/2026 los valores exactos `balon`, `cono`,
`red`, `aro` y `peto`. Esos valores se usan en JSON. En pantalla se puede
mostrar la etiqueta «Balón».

El [SQL de carga](../base-datos/02_catalogo_materiales.sql) para una base
existente y la [instalación completa](../base-datos/03_instalacion_volleycoach.sql)
desde cero están preparados. La carga y su verificación en la base de destino
siguen pendientes.

1. Comprobar la base activa con `SELECT DATABASE()`, revisar nombres existentes
   y `HEX(nombre)` y comprobar las referencias en `ejercicio_material`. Si hay
   variantes de mayúsculas, tildes o espacios, resolver expresamente cómo
   tratarlas antes de cargar.
2. Ejecutar `02_catalogo_materiales.sql` en la base revisada. El script añade
   filas y conserva los datos existentes. Verificar los cinco nombres exactos
   y sus referencias después de la carga.

## Pendientes de integración

- Guille se ocupa de comprobar la pertenencia exacta al catálogo en
  `EjercicioService` al crear y editar. La validación común actual detecta
  duplicados de material, pero no usa `MaterialService.existe`.
- Josele se ocupa de conectar la biblioteca y el selector al catálogo de la API.

Equipos, categorías y sesiones esperan un contrato posterior; no crear sus tablas.
