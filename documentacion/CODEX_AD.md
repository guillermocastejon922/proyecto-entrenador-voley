# Acceso a Datos en VolleyCoach

Actualizado el 11/12/2026. Al iniciar una tarea de Acceso a Datos, leer este
archivo y consultar las referencias necesarias.

## Estado actual

- `ivan` incorpora `origin/integracion-06-12` en `9b8b1e5` mediante
  fast-forward, sin conflictos.
- El backend, driver MySQL, ConexionBD, EntrenadorDAO/Impl, EjercicioDAO/Impl
  y excepciones ya existen; no duplicarlos.
- MaterialDAO ya existía y se ha reutilizado sin cambiar sus firmas:
  ArrayList<String> listar(); boolean existe(String nombre);
- MaterialDAOImpl usa ConexionBD por constructor, PreparedStatement y
  try-with-resources. listar ordena según MySQL por nombre y devuelve lista
  vacía sin filas. existe compara ambos operandos con CAST AS BINARY:
  igualdad exacta de mayúsculas, tildes y espacios, incluidos los finales,
  independiente de la collation. Null devuelve false sin conectar.
  Sin inserciones ni normalizaciones. Error SQL -> AccesoDatosException
  conservando la causa. El catálogo conserva la clave por nombre y no tiene bean Material.
- `MaterialDAOImpl` cuenta con 8 pruebas unitarias y 8 pruebas MySQL.
  Las MySQL insertan nombres únicos dentro de una transacción revertida:
  no borran datos ajenos ni exigen vaciar el catálogo existente.
  Lista vacía y errores SQL se comprueban con mocks.
- La integración registra `MaterialDAOImpl` como bean `MaterialDAO` en
  `PersistenciaConfig`, registra `MaterialService` con `@Service` y activa
  `MaterialController` con `@RestController` para `GET /api/materiales`.
  La corrección de CORS establece `http://localhost:5173` como origen
  predeterminado del frontend.
- Guille y Josele aprobaron el 08/12/2026 los cinco valores exactos del
  catálogo: `balon`, `cono`, `red`, `aro` y `peto`. Son los valores del
  contrato JSON. Las etiquetas visuales pueden llevar tilde.
- Están preparados el [SQL de carga](../base-datos/02_catalogo_materiales.sql)
  para un esquema existente y la
  [instalación completa](../base-datos/03_instalacion_volleycoach.sql) para una
  base nueva. El usuario cargó el catálogo en su base `volleycoach` el
  08/12/2026. Los [resultados de la captura](persistencia-jdbc.md#carga-de-materiales-en-mysql)
  acreditan los cinco nombres y sus bytes en esa base.

## Reparto vigente y límites

- **Iván (AD)** mantiene SQL, los DAO JSON de ejercicios y sesiones, el guardado
  JDBC atómico de ejercicios por lote, la persistencia relacional de sesiones,
  las pruebas y la documentación de Acceso a Datos.
- **Guille (PSP)** mantiene servicios, validación de negocio, integración y registro
  en Spring, controladores, seguridad y coordinación de importaciones y descargas.
  PDF para imprimir, TXT adjunto y envío de correo corresponden a PSP.
- **Josele** mantiene React y su conexión con la API. Su rama conecta la biblioteca
  y consulta los materiales de la API. Su DAO de sesiones en una columna JSON
  es provisional y sigue en `origin/josele`, fuera de `ivan`.
- El fetch confirmó `origin/ivan` en `4177999`, `origin/guille-ia` en `2660dbf`
  y `origin/josele` en `3133d5f`. La base de Guille se integró en `ivan` con
  el merge `c77209c` e incorpora la comprobación de catálogo en `EjercicioService`
  para crear y editar. El controlador de entrenamientos y su servicio esperan
  registro y activación por Guille.
- Iván confirmó las cuatro tablas relacionales y el JSON UTF-8 v1 de una sesión
  por archivo. MySQL conserva propietario e IDs. Los archivos omiten los IDs
  y el propietario. Cada importación validada crea una sesión nueva con copias.
  Límite acordado de 1 MiB (1.048.576 bytes) por archivo. Su aplicación
  al conectar las importaciones y descargas corresponde a Guille.

## Entrega de archivos y entrenamientos del 11/12/2026

- Implementados `EjercicioArchivoDAOImpl` y `EntrenamientoArchivoDAOImpl` con
  Jackson 3, JSON UTF-8 y representaciones de intercambio sin identificadores.
- `EjercicioDAO.guardarLote` inserta filas nuevas con relaciones en una sola
  transacción. `EntrenamientoDAOImpl` completa el CRUD JDBC por propietario
  con copias ordenadas y relaciones independientes de la biblioteca.
- Preparadas la instalación completa y la actualización incremental, ambas
  comprobadas en MySQL 8.0.46 temporal. La actualización conservó la tabla
  provisional y su fila sintética. Iván ejecutará el DDL de trabajo.
- Batería completa con Java Corretto 21.0.13 y `RUN_MYSQL_TESTS=true` sobre
  `volleycoach_test`. Surefire registró **187 correctas de 187**, 0 fallidas,
  0 errores y 0 omitidas. Incluye la reversión de lotes y sesiones y la
  reimportación con propietario y claves independientes.
- Firmas, SQL y pasos de integración en la [nota de entrega](entrega-ad-archivos-entrenamientos.md).

## Batería completa ejecutada el 08/12/2026

En `ivan`, sobre el commit `705c159d48a19af89ddd08e0f712013f1001d54e`,
ejecutamos `clean test` con Java Corretto 21.0.13 y
`RUN_MYSQL_TESTS=true`. Los 20 informes de Surefire registraron **121 pruebas
totales, 121 correctas, 0 fallidas, 0 errores y 0 omitidas**.
`MaterialMySqlTest` pasó 8 de 8 y `PersistenciaMySqlTest` pasó 7 de 7 en
`volleycoach_test`, en una instancia MySQL 8.0.46 temporal y aislada.
El comando y la preparación del esquema están en
[Persistencia JDBC](persistencia-jdbc.md#batería-completa-ejecutada-el-08122026).
El flujo completo de React queda fuera del alcance de esta ejecución.

## Pruebas comunicadas por Guille con la integración del 06/12/2026

Guille comunica **121 pruebas correctas, ninguna fallida ni omitida**, y
comprobaciones de autenticación, CRUD de ejercicios y materiales con Postman y
MySQL. Son resultados comunicados por Guille para aquella integración.

## Historial de pruebas locales del 17/11/2026

Comando desde `backend` con Java Corretto 21.0.13.

~~~powershell
$env:JAVA_HOME = 'C:\Users\Lenovo\.jdks\corretto-21.0.13'
$env:MAVEN_USER_HOME = 'C:\Users\Lenovo\.m2'
$env:MAVEN_ARGS = '--no-transfer-progress'
.\mvnw.cmd '-Dmaven.repo.local=C:\Users\Lenovo\.m2\repository' clean test
~~~

BUILD SUCCESS (47,022 s): **121 contabilizadas: 106 correctas, 0 fallidas,
0 errores y 15 omitidas**. Informes: backend/target/surefire-reports.
Log local ignorado: backend/maven-material-test.log.

- MaterialDAOTest: 8 correctas. Lista vacía, conservación del orden y nombres,
  null, existente/inexistente, parámetro sin normalización, cierre de recursos,
  errores de conexión, consulta y lectura parcial con causa conservada.
- MaterialMySqlTest: 8 omitidas (orden, existente, inexistente, null, mayúsculas,
  tildes, espacios y variante almacenada con tilde, mayúscula y espacio final).
- PersistenciaMySqlTest: 7 omitidas (cuentas/email duplicado, reconstrucción,
  actualización, aislamiento de propietario, rollback en alta/actualización y borrado).
- Motivo: RUN_MYSQL_TESTS no activado y DB_URL, DB_USER y DB_PASSWORD ausentes
  en el entorno. No se ha conectado a la base de trabajo.
- Dos intentos iniciales se detuvieron antes de las pruebas: repositorio por
  defecto C:\.m2\repository y permisos sobre los bloqueos de la caché del usuario.
  Resuelto con repositorio explícito y acceso autorizado para ejecutar Maven.

## Próximo paso y decisiones pendientes

1. Iván aplica `04_entrenamientos_relacional.sql` sobre su esquema existente
   tras las comprobaciones del [README de MySQL](../base-datos/README.md).
2. Guille registra los DAO y el servicio, activa el controlador de
   entrenamientos y conecta validaciones, persistencia y límites de archivo.
3. Josele aporta la exportación y confirma el mapa de propietarios y los
   ejemplos antes de cambiar su entorno. Las filas reales y el FigJam
   externo quedan pendientes.

## Contratos que se conservan

EntrenadorDAO: buscarPorEmail(String), buscarPorId(int), guardar(Entrenador).
EjercicioDAO: listarPorEntrenador(int), buscarPorId(int,int), guardar(int,Ejercicio),
actualizar(int,Ejercicio), eliminar(int,int), guardarLote(int,ArrayList<Ejercicio>).
El servicio obtiene entrenadorId del usuario autenticado.
Hash solo backend; normalización del email en servicios, nunca en DAO.
Ejercicio y MaterialEjercicio ya existen; material es nombre+cantidad,
objetivos es lista de códigos y jugadoresMaximos es Integer nullable.
Errores SQL no se ocultan como ausencia. Actualización idéntica devuelve true;
IDs tras commit; conservar transacciones y filtro por propietario.
El catálogo contiene `balon`, `cono`, `red`, `aro` y `peto`. La persistencia
de ejercicios y sesiones reutiliza esas claves.

## Referencias

- [Siguiente bloque de AD](siguiente-bloque-ad.md)
- [Persistencia JDBC](persistencia-jdbc.md)
- [Scripts MySQL y rutas de instalación](../base-datos/README.md)
- [Contrato de autenticación](contrato-autenticacion.md)
- [Contrato de ejercicios](contrato-ejercicios.md)
- [Contrato JSON de una sesión](contrato-archivo-entrenamiento.md)
- [Diagrama E/R y modelo relacional](modelo-datos.md)
