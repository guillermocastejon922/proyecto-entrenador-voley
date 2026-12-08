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

1. Confirmar con Guille y Josele el catálogo definitivo. La propuesta inicial
   incluye `balon`, `cono`, `red`, `aro` y `peto`. El
   [SQL del catálogo](../base-datos/02_catalogo_materiales.sql) sigue como
   BORRADOR y permanece sin ejecutar.
2. Tras la confirmación, preparar la carga en MySQL. Antes de cargar, verificar
   la base activa, revisar los nombres existentes y su `HEX(nombre)` para
   identificar diferencias de mayúsculas, tildes o espacios, y comprobar las
   referencias en `ejercicio_material`. Si hay variantes, acordar cómo
   tratarlas. No borrar ni renombrar datos ni automatizar esta carga.

## Pendientes de integración

- Guille se ocupa de comprobar la pertenencia exacta al catálogo en
  `EjercicioService` al crear y editar. La validación común actual detecta
  duplicados de material, pero no usa `MaterialService.existe`.
- Josele se ocupa de conectar la biblioteca y el selector al catálogo de la API.

Equipos, categorías y sesiones esperan un contrato posterior; no crear sus tablas.
