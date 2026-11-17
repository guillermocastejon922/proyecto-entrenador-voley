-- BORRADOR: lista definitiva pendiente de confirmación con Guille y Josele.
-- NO ejecutar la carga compartida ni automatizar este archivo.
-- Antes de autorizarlo: revisar SELECT DATABASE() y
-- SELECT nombre, HEX(nombre) FROM material ORDER BY nombre;
-- Si hay variantes de mayúsculas, tildes o espacios, detenerse y acordar
-- su tratamiento junto con sus FK. No borrar ni renombrar variantes.
-- Seleccionar explícitamente la base autorizada antes de ejecutar.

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

-- La comparación anterior evita duplicados según la collation, pero NO
-- convierte nombres existentes al canónico. Ante error: ROLLBACK y revisar.
SELECT nombre, HEX(nombre) AS bytes_nombre FROM material ORDER BY nombre;
