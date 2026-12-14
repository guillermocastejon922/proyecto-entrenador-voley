# Persistencia JDBC: estado y ejecución

Actualizado el 11/12/2026. Instrucciones vigentes y reparto en [CODEX_AD.md](CODEX_AD.md).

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

La integración de `guille-ia` en `ivan` incorpora la comprobación exacta del
catálogo en `EjercicioService`. La conexión de la biblioteca de React con la
API está en `origin/josele`. Guille mantiene el registro Spring, los servicios,
los controladores y la seguridad.

`EjercicioDAO.guardarLote` inserta la biblioteca importada en una sola transacción
y publica las claves tras el commit. `EntrenamientoDAOImpl` guarda cabeceras,
copias ordenadas y relaciones en las cuatro tablas del
[modelo relacional](modelo-datos.md). Las escrituras de sesión comprueban el
propietario y la coincidencia exacta con los catálogos. Las lecturas de cabecera
y copias comparten una instantánea.


## Batería completa ejecutada el 08/12/2026

Commit probado en `ivan` `705c159d48a19af89ddd08e0f712013f1001d54e`.
Se ejecutó desde `backend` con Java Corretto 21.0.13 (build 21.0.13+10-LTS),
Apache Maven 3.10.0 mediante el wrapper y `RUN_MYSQL_TESTS=true`. Se indicó
el repositorio Maven local de Windows.

~~~powershell
.\mvnw.cmd '-Dmaven.repo.local=C:\Users\Lenovo\.m2\repository' clean test
~~~

Se preparó `volleycoach_test` en una instancia local temporal de MySQL
8.0.46, con una copia de [01_esquema.sql](../base-datos/01_esquema.sql)
adaptada al nombre de prueba. Un usuario temporal con permisos sobre ese
esquema se configuró mediante variables del proceso. Antes de ejecutar la
batería se verificaron la instancia, el catálogo activo, las seis tablas
InnoDB, los siete objetivos y las cinco claves foráneas. Al finalizar se
retiró la instancia temporal. La base de trabajo `volleycoach` quedó intacta.

`BUILD SUCCESS` en 1 min 8 s. Totales de los 20 XML de
`backend/target/surefire-reports`.

| Batería | Total | Correctas | Fallidas | Errores | Omitidas |
|---|---:|---:|---:|---:|---:|
| Backend completo | 121 | 121 | 0 | 0 | 0 |
| MaterialMySqlTest | 8 | 8 | 0 | 0 | 0 |
| PersistenciaMySqlTest | 7 | 7 | 0 | 0 | 0 |

Las dos filas MySQL forman parte del total. Se comprobó el listado y la
igualdad exacta de nombres, así como las relaciones, el aislamiento por
propietario y la reversión de operaciones JDBC. El flujo completo de React
queda fuera de esta batería.

## Pruebas comunicadas por Guille con la integración del 06/12/2026

Guille comunica **121 pruebas correctas, ninguna fallida ni omitida**, y
comprobaciones de autenticación, CRUD de ejercicios y materiales con Postman
y MySQL. Son resultados comunicados por Guille para aquella integración.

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
el wrapper con `clean test`. Los tests rechazan otra URL y comprueban catálogo activo.
Preparar el esquema de prueba según el [README de MySQL](../base-datos/README.md#pruebas-aisladas).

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

El usuario ejecutó la carga en su base `volleycoach` el 08/12/2026. La captura
aportada muestra estos resultados de `HEX(nombre)`.

| Nombre | `HEX(nombre)` |
|---|---|
| `aro` | `61726F` |
| `balon` | `62616C6F6E` |
| `cono` | `636F6E6F` |
| `peto` | `7065746F` |
| `red` | `726564` |

La verificación documentada procede de esa captura y se limita a la base del
usuario. El estado de la carga en las bases de Guille, Josele y
`volleycoach_test` queda sin verificar aquí.

El [script de carga](../base-datos/02_catalogo_materiales.sql) se reutiliza
sobre un esquema existente y queda fuera de las pruebas aisladas. La
[instalación completa](../base-datos/03_instalacion_volleycoach.sql) es una
alternativa desde cero. Las comprobaciones para cada destino están descritas
en el [README de MySQL](../base-datos/README.md).
