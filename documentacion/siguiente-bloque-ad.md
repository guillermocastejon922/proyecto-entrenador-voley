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

## Pruebas del backend

La ejecución completa del 08/12/2026 sobre `705c159` en `ivan` dio
**121 pruebas correctas de 121, con 0 fallidas, 0 errores y 0 omitidas**.
Incluye 8 de `MaterialMySqlTest` y 7 de `PersistenciaMySqlTest` contra
`volleycoach_test` en una instancia temporal. La ejecución cubre el backend
y deja pendiente la comprobación del flujo completo de React.
[Comando e informes de Surefire](persistencia-jdbc.md#batería-completa-ejecutada-el-08122026).

Guille comunica **121 pruebas correctas, ninguna fallida ni omitida**, y
comprobaciones con Postman y MySQL de autenticación, CRUD de ejercicios y
materiales para la integración del 06/12/2026. La ejecución local anterior, del
17/11/2026, registró **106 correctas y 15 omitidas**. El detalle de ambas
referencias está en [Persistencia JDBC](persistencia-jdbc.md).

## Catálogo aprobado y carga verificada

Guille y Josele aprobaron el 08/12/2026 los valores exactos `balon`, `cono`,
`red`, `aro` y `peto`. Esos valores se usan en JSON. En pantalla se puede
mostrar la etiqueta «Balón».

El usuario cargó el catálogo en su base `volleycoach` el 08/12/2026 y aportó
una captura con los [cinco nombres y sus bytes](persistencia-jdbc.md#carga-de-materiales-en-mysql).
La evidencia corresponde exclusivamente a esa base. Para otros entornos,
las rutas de carga e instalación están en el [README de MySQL](../base-datos/README.md).

## Pendientes de integración

- Guille se ocupa de comprobar la pertenencia exacta al catálogo en
  `EjercicioService` al crear y editar. La validación común actual detecta
  duplicados de material, pero no usa `MaterialService.existe`.
- Josele se ocupa de conectar la biblioteca y el selector al catálogo de la API.

Equipos, categorías y sesiones esperan un contrato posterior; no crear sus tablas.
