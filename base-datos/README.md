# Base de datos MySQL

Iván mantiene los scripts de Acceso a Datos. Mantener las contraseñas y los datos
personales reales fuera del repositorio.

- [01_esquema.sql](01_esquema.sql) crea el esquema inicial de seis tablas y carga
  los siete objetivos. Deja vacía la tabla `material`. Para completarlo, aplicar
  `02` tras revisar la base activa, los nombres y sus referencias.
- [02_catalogo_materiales.sql](02_catalogo_materiales.sql) añade a un esquema
  existente los valores aprobados por Guille y Josele el 08/12/2026:
  `balon`, `cono`, `red`, `aro` y `peto`. Antes de cargar, revisar la base
  activa con `SELECT DATABASE()`, los nombres con `HEX(nombre)` y las referencias
  en `ejercicio_material`. Si hay variantes de mayúsculas, tildes o espacios,
  resolver expresamente su tratamiento antes de continuar. El script solo
  inserta filas.
- [03_instalacion_volleycoach.sql](03_instalacion_volleycoach.sql) es la
  instalación completa desde cero. Crea la base, las seis tablas, los siete
  objetivos y los cinco materiales. Se ejecuta por sí solo en un servidor
  donde aún no existe `volleycoach`.

Para una instalación nueva, elegir entre ejecutar `01` y completar el
catálogo con `02`, o ejecutar solo `03`. Para un esquema existente creado
con `01`, corresponde aplicar únicamente `02` tras las comprobaciones.

El 08/12/2026 se verificaron los cinco valores en la base `volleycoach` del
usuario según la [captura documentada](../documentacion/persistencia-jdbc.md#carga-de-materiales-en-mysql).
Los scripts se reutilizan por entorno y cada carga se verifica en su propia base.
