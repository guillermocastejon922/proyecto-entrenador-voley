# Base de datos MySQL

El esquema usa MySQL 8.0.16 o posterior con InnoDB y checks activos. Iván ejecuta
los scripts en su base de trabajo. Usar un cliente que pare en el primer
error y omitir `--force`.

## Instalación nueva

Ejecutar solo [03_instalacion_volleycoach.sql](03_instalacion_volleycoach.sql)
en un servidor donde aún no exista `volleycoach`. Crea diez tablas, siete
objetivos y los materiales `balon`, `cono`, `red`, `aro` y `peto`. La
creación de la base al inicio falla si ya existe.

## Actualización de una base existente

1. Hacer copia de seguridad y seleccionar `volleycoach`. Confirmar el
   servidor, el esquema y el estado de las tablas con estas consultas.

   ~~~sql
   SELECT @@hostname, @@port, VERSION(), DATABASE();
   SHOW TABLES;
   SHOW CREATE TABLE entrenador;
   SHOW CREATE TABLE objetivo;
   SHOW CREATE TABLE material;
   SELECT codigo, HEX(codigo) FROM objetivo ORDER BY codigo;
   SELECT nombre, HEX(nombre) FROM material ORDER BY nombre;
   ~~~

2. Verificar que `entrenador.id` es INT con signo, `objetivo.codigo` es
   VARCHAR(32) con `ascii/ascii_bin`, y `material.nombre` es VARCHAR(100)
   con `utf8mb4/utf8mb4_unicode_ci`. Las tres tablas deben usar InnoDB.
   Si se instaló el [esquema inicial](01_esquema.sql) y el catálogo de
   materiales aún está vacío, aplicar [02_catalogo_materiales.sql](02_catalogo_materiales.sql).
   Si hay una carga parcial o variantes, revisar los nombres y referencias
   en `ejercicio_material` antes de aplicar cambios. La carga de los cinco
   materiales de Iván ya se verificó el 08/12/2026 en su base.
3. Confirmar que ninguna de las cuatro tablas relacionales figura en
   `SHOW TABLES`. Ejecutar [04_entrenamientos_relacional.sql](04_entrenamientos_relacional.sql)
   sobre el esquema seleccionado. Por ejemplo, desde `base-datos`, abrir
   `mysql --user=TU_USUARIO --password --database=volleycoach` y ejecutar
   `SOURCE 04_entrenamientos_relacional.sql` o ejecutar el archivo en Workbench
   sobre la conexión y esquema ya comprobados. Si hubiera un error, revisar
   qué tablas llegaron a crearse antes de reintentar. MySQL confirma cada DDL
   por separado y un rollback posterior no deshace su creación.
4. Deben aparecer las cuatro tablas nuevas vacías. Si existe
   `sesion_entrenamiento`, debe conservar sus filas. Comprobar el resultado
   con estas consultas.

   ~~~sql
   SELECT DATABASE();
   SELECT table_name, engine
   FROM information_schema.tables
   WHERE table_schema = DATABASE() AND table_name IN
       ('entrenamiento', 'entrenamiento_ejercicio', 'entrenamiento_objetivo', 'entrenamiento_material');
   SELECT table_name, referenced_table_name, delete_rule
   FROM information_schema.referential_constraints
   WHERE constraint_schema = DATABASE() AND table_name IN
       ('entrenamiento', 'entrenamiento_ejercicio', 'entrenamiento_objetivo', 'entrenamiento_material');
   SELECT 'sesiones' AS entidad, COUNT(*) AS filas FROM entrenamiento
   UNION ALL SELECT 'copias', COUNT(*) FROM entrenamiento_ejercicio
   UNION ALL SELECT 'objetivos de copias', COUNT(*) FROM entrenamiento_objetivo
   UNION ALL SELECT 'materiales de copias', COUNT(*) FROM entrenamiento_material;
   ~~~

   Se esperan cuatro tablas InnoDB, tres referencias `CASCADE` y tres
   `RESTRICT`. Revisar posiciones únicas y checks con
   `SHOW CREATE TABLE entrenamiento_ejercicio` y
   `SHOW CREATE TABLE entrenamiento_material`.

El traslado de datos provisionales de Josele tiene su
[procedimiento de inventario y verificación](../documentacion/traslado-sesiones-josele.md).

## Pruebas aisladas

Para una base nueva de pruebas, generar desde `base-datos` una copia que
seleccione explícitamente `volleycoach_test`.

~~~powershell
$instalacion = Get-Content -Raw -Encoding UTF8 .\03_instalacion_volleycoach.sql
$instalacion = $instalacion.Replace('CREATE DATABASE volleycoach', 'CREATE DATABASE volleycoach_test')
$instalacion = $instalacion.Replace('USE volleycoach;', 'USE volleycoach_test;')
$rutaPruebas = Join-Path $env:TEMP 'volleycoach_test_instalacion.sql'
[IO.File]::WriteAllText($rutaPruebas, $instalacion)
$rutaPruebas
~~~

Revisar las dos sentencias antes de ejecutar el archivo generado y confirmar
`SELECT DATABASE()`. Si el esquema de pruebas ya tiene las seis tablas
iniciales, seleccionar `volleycoach_test` y ejecutar solo el DDL incremental
tras las comprobaciones y la carga del catálogo. Para un catálogo vacío,
seleccionar `volleycoach_test` antes de ejecutar `02_catalogo_materiales.sql`.

Desde `backend`, con Java 21 y credenciales de un usuario exclusivo para
`volleycoach_test` en `DB_USER` y `DB_PASSWORD`, ejecutar lo siguiente.

~~~powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/volleycoach_test'
$env:RUN_MYSQL_TESTS = 'true'
.\mvnw.cmd clean test
~~~

Los tests comprueban la URL y el catálogo activo de sus conexiones.
