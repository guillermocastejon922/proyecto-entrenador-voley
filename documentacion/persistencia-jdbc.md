# Persistencia JDBC: estado y ejecución

Actualizado el 08/12/2026. Instrucciones vigentes y reparto en [CODEX_AD.md](CODEX_AD.md).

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

Las pruebas `MaterialDAOTest` y `MaterialMySqlTest` ya están implementadas.

`origin/integracion-06-12` registra `MaterialDAOImpl` como bean `MaterialDAO`
en `PersistenciaConfig`, registra `MaterialService`, activa
`MaterialController` para `GET /api/materiales` y fija el origen CORS
predeterminado en `http://localhost:5173`.

Guille mantiene la integración Spring, los servicios, los controladores y la
seguridad. Tiene pendiente validar la pertenencia exacta al catálogo en
`EjercicioService` al crear y editar. La validación común comprueba duplicados
de material y no consulta `MaterialService.existe`. Josele se ocupa de
conectar la biblioteca y el selector al catálogo de la API.

## Pruebas comunicadas por Guille con la integración del 06/12/2026

Guille comunica **121 pruebas correctas, ninguna fallida ni omitida**, y
comprobaciones de autenticación, CRUD de ejercicios y materiales con Postman
y MySQL. La actualización documental se verificó por revisión del código.

## Ejecución local del 17/11/2026

Comando desde `backend` con Java Corretto 21.0.13.

~~~powershell
.\mvnw.cmd '-Dmaven.repo.local=C:\Users\Lenovo\.m2\repository' clean test
~~~

BUILD SUCCESS: 121 contabilizadas, **106 correctas, 0 fallidas, 0 errores,
15 omitidas**. MaterialDAOTest aporta 8 correctas. MaterialMySqlTest (8) y
PersistenciaMySqlTest (7) omitidas: RUN_MYSQL_TESTS inactivo y DB_* ausentes.
Informes en target/surefire-reports; log ignorado maven-material-test.log.
Dos intentos previos no iniciaron pruebas por rutas/permisos de caché Maven,
resueltos usando repositorio explícito y acceso autorizado.
Este resultado local corresponde al código anterior a la integración.

## Ejecución aislada de pruebas MySQL

Configurar DB_URL=jdbc:mysql://localhost:3306/volleycoach_test, DB_USER y DB_PASSWORD
fuera de Git, con usuario exclusivo de test. Activar RUN_MYSQL_TESTS=true y ejecutar
el comando anterior. Los tests rechazan otra URL y comprueban catálogo activo.
Instalar esquema solo si no existe, usando una copia revisada de [01_esquema.sql](../base-datos/01_esquema.sql)
con destino volleycoach_test; nunca ejecutar la instalación sobre tablas existentes.

PersistenciaMySqlTest crea datos únicos y elimina solo sus propias filas.
MaterialMySqlTest usa nombres UUID y una conexión prestada durante una transacción;
cada test revierte sus cambios con rollback y cierra la conexión real al terminar.
No crea tablas ni elimina filas ajenas. Prueba orden, existente/inexistente, null,
mayúsculas, tildes, espacios y variante almacenada. Lista vacía y errores SQL
se prueban unitariamente, sin exigir vaciar datos existentes.

El wrapper del backend integrado es la ruta principal de validación.
[validar-ad.ps1](../backend/validar-ad.ps1) es una herramienta histórica que
trabaja sobre una copia temporal.

## Carga de materiales en MySQL

Guille y Josele aprobaron el 08/12/2026 los cinco valores exactos `balon`,
`cono`, `red`, `aro` y `peto`. El valor JSON es `"balon"`. La etiqueta
visual puede ser «Balón».

El [script de carga](../base-datos/02_catalogo_materiales.sql) está preparado
para el esquema existente y queda fuera de las pruebas aisladas. La
[instalación completa](../base-datos/03_instalacion_volleycoach.sql) es una
alternativa desde cero. La carga y su verificación en la base de destino
siguen pendientes.

Antes de ejecutar `02`, comprobar `SELECT DATABASE()`, revisar `nombre` y
`HEX(nombre)` y revisar las referencias en `ejercicio_material`. Resolver
expresamente cualquier variante de mayúsculas, tildes o espacios. El script
inserta únicamente valores que falten según la collation de la columna.
Después de cargar, verificar los cinco nombres exactos y sus referencias.
