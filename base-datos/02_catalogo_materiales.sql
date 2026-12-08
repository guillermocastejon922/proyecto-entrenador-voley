-- Catálogo aprobado por Guille y Josele el 08/12/2026.
-- Valores exactos: balon, cono, red, aro y peto.
-- Script reutilizable para un esquema existente, por ejemplo el creado con
-- 01_esquema.sql. El registro de cargas por entorno está en persistencia-jdbc.md.
-- Seleccionar explícitamente la base de destino y ejecutar por separado
-- estas consultas de revisión antes de iniciar la carga:
-- SELECT DATABASE();
-- SELECT nombre, HEX(nombre) FROM material ORDER BY nombre;
-- SELECT ejercicio_id, material_nombre, HEX(material_nombre)
-- FROM ejercicio_material ORDER BY ejercicio_id, material_nombre;
-- Si hay variantes de mayúsculas, tildes o espacios, incluidos los finales,
-- resolver expresamente su tratamiento y el de sus referencias antes de cargar.
-- El script solo inserta filas. Ejecutarlo en un lote que se detenga ante errores.

START TRANSACTION;

INSERT INTO material (nombre)
SELECT aprobado.nombre
FROM (
    SELECT 'balon' AS nombre
    UNION ALL SELECT 'cono'
    UNION ALL SELECT 'red'
    UNION ALL SELECT 'aro'
    UNION ALL SELECT 'peto'
) AS aprobado
WHERE NOT EXISTS (
    SELECT 1 FROM material AS existente
    WHERE existente.nombre = aprobado.nombre
);

COMMIT;

-- La comparación usa la collation de material.nombre para evitar duplicados.
-- Ante error, hacer ROLLBACK si la sesión sigue abierta y revisar la causa.
-- Verificar que se encuentran los cinco nombres con los bytes aprobados.
SELECT nombre, HEX(nombre) AS bytes_nombre FROM material ORDER BY nombre;
