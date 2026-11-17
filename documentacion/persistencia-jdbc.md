# Persistencia JDBC: estado y ejecución

Actualizado el 17/11/2026. Instrucciones vigentes y reparto en [CODEX_AD.md](CODEX_AD.md).

## Implementado

Backend existente con mysql-connector-j runtime, ConexionBD (DB_URL, DB_USER,
DB_PASSWORD), EntrenadorDAO/Impl, EjercicioDAO/Impl, AccesoDatosException y
EmailDuplicadoException. No duplicar driver, beans ni proyecto.
PreparedStatement y cierre de recursos; una conexión por operación.

Ejercicios: transacción de fila, objetivos y materiales; ID tras commit;
rollback conserva causa y añade fallos de rollback como suprimidos.
Actualización por ID y propietario con FOR UPDATE; idéntica devuelve true.
Lecturas con instantánea REPEATABLE_READ. DELETE conserva catálogos.
Ausencia devuelve colección vacía/null/false según contrato; error SQL lanza excepción.
Hash recibido del servicio; normalización del email solo en servicios.

MaterialDAO existente reutilizado sin cambio de firmas:
ArrayList<String> listar(); boolean existe(String nombre).
MaterialDAOImpl: ORDER BY nombre, lista vacía sin filas, comparación CAST AS BINARY
en ambos operandos para distinguir mayúsculas, tildes y espacios finales.
Null devuelve false sin conectar; sin inserciones ni normalización automática.
AccesoDatosException conserva la causa SQL.

Guille mantiene integración Spring, servicios, controladores y seguridad.
MaterialService y MaterialController ya existen; queda registrar MaterialDAOImpl
en PersistenciaConfig y validar el flujo. AD no modifica esos archivos.
No considerar probado el flujo completo por pasar pruebas con mocks.

## Ejecución local del 17/11/2026

Comando desde backend, Java Corretto 21.0.13:
.\mvnw.cmd '-Dmaven.repo.local=C:\Users\Lenovo\.m2\repository' clean test

BUILD SUCCESS: 121 contabilizadas, **106 correctas, 0 fallidas, 0 errores,
15 omitidas**. MaterialDAOTest aporta 8 correctas. MaterialMySqlTest (8) y
PersistenciaMySqlTest (7) omitidas: RUN_MYSQL_TESTS inactivo y DB_* ausentes.
Informes en target/surefire-reports; log ignorado maven-material-test.log.
Dos intentos previos no iniciaron pruebas por rutas/permisos de caché Maven,
resueltos usando repositorio explícito y acceso autorizado.
Las 101 comunicadas por Guille corresponden a otra ejecución.

## MySQL: ejecución pendiente y aislamiento

Configurar DB_URL=jdbc:mysql://localhost:3306/volleycoach_test, DB_USER y DB_PASSWORD
fuera de Git, con usuario exclusivo de test. Activar RUN_MYSQL_TESTS=true y ejecutar
el comando anterior. Los tests rechazan otra URL y comprueban catálogo activo.
Instalar esquema solo si no existe, usando una copia revisada de 01_esquema.sql
con destino volleycoach_test; nunca ejecutar la instalación sobre tablas existentes.

PersistenciaMySqlTest crea datos únicos y elimina solo sus propias filas.
MaterialMySqlTest usa nombres UUID y una conexión prestada durante una transacción;
cada test revierte sus cambios con rollback y cierra la conexión real al terminar.
No crea tablas ni elimina filas ajenas. Prueba orden, existente/inexistente, null,
mayúsculas, tildes, espacios y variante almacenada. Lista vacía y errores SQL
se prueban unitariamente, sin exigir vaciar datos existentes.

No usar volleycoach ni ejecutar el borrador 02_catalogo_materiales.sql en estas
pruebas. La lista definitiva y la carga compartida requieren confirmación.
No borrar/renombrar variantes automáticamente. Próximos pasos en CODEX_AD.md.
backend/validar-ad.ps1 es una herramienta histórica sobre copia temporal;
el wrapper del backend integrado es la ruta principal de validación.