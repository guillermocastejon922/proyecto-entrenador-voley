# VolleyCoach: instrucciones vigentes de Acceso a Datos

Actualizado el 17/11/2026. Sustituye instrucciones anteriores que contradigan el
último reparto de Guille y el encargo del usuario. El historial queda en Git.
Al iniciar una tarea AD, leer este archivo y después las referencias necesarias.

## Estado real: completado

- Rama ivan: estado inicial limpio. Fetch e incorporación de origin/ivan
  (876276d) y origin/guille (ac3a328) mediante fast-forward, sin conflictos
  ni pérdida de trabajo. No se ha fusionado main ni abierto un PR.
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
  conservando la causa. No hay bean Material ni tablas nuevas.
- Añadidas 8 pruebas unitarias y 8 pruebas MySQL para materiales.
  Las MySQL insertan nombres únicos dentro de una transacción revertida:
  no borran datos ajenos ni exigen vaciar el catálogo existente.
  Lista vacía y errores SQL se comprueban con mocks.
- Preparado base-datos/02_catalogo_materiales.sql como BORRADOR con balon,
  cono, red, aro y peto. No ejecutado; no se ha modificado ninguna BD.
- Creado AGENTS.md en la raíz (no existía), indicando leer este archivo.

## Reparto vigente y límites

AD (Iván): SQL, conexión, DAO, transacciones y pruebas de persistencia.
Guille: integración Spring, servicios, controladores, HTTP, seguridad y BCrypt.
Josele: React. Explicar en español, Java clásico, sin JPA/Hibernate.

No modificar PersistenciaConfig.java, servicios (AuthService, EjercicioService,
MaterialService), controladores (AuthController, EjercicioController,
MaterialController) ni seguridad (incluido SecurityConfig). No modificar frontend
ni duplicar la integración en otras clases. Solo se han recibido sus cambios
al incorporar origin/guille; no se han editado desde AD.
MaterialService y MaterialController ya existen; Guille completa el registro de
MaterialDAOImpl como MaterialDAO en PersistenciaConfig y valida la integración.
No añadir tablas ni bean Material para este bloque.

Trabajar en ivan, conservar cambios locales y hacer fetch antes de integrar.
Sin reset --hard ni elegir ramas enteras a ciegas ante conflictos.
Este encargo autoriza commit y push a ivan; no merge a main ni apertura de PR.

## Pruebas de esta ejecución

17/11/2026, Java Corretto 21.0.13, desde backend:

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

Las **101 pruebas comunicadas por Guille son de su ejecución**, no de esta.
No atribuir aquí resultados históricos de otros commits.
Pendientes: comparación sobre MySQL real y flujo React -> HTTP -> MySQL.

## Próximo paso y decisiones pendientes

1. Comunicar el commit de ivan y resultados a Guille; él integra el DAO en Spring
   y comprueba API y validación de materiales en servicios.
2. Con acceso a un esquema existente volleycoach_test, configurar externamente
   DB_URL=jdbc:mysql://localhost:3306/volleycoach_test, DB_USER y DB_PASSWORD,
   activar RUN_MYSQL_TESTS=true y ejecutar el mismo comando Maven.
   Los tests verifican URL y catálogo antes de escribir.
   No ejecutar 01_esquema.sql sobre tablas existentes ni usar volleycoach.
3. Guille/Josele deben confirmar la lista definitiva antes de cargar el catálogo
   compartido. Revisar SELECT DATABASE(), nombres y HEX(nombre); ante variantes,
   acordar su tratamiento junto con sus FK. No borrar ni renombrar automáticamente.
   El borrador evita duplicados por collation, pero no corrige variantes previas.
4. Equipos, categorías y sesiones requieren contrato posterior antes de SQL.
   Las sesiones conservarán copia histórica de ejercicios; no inventar atributos.

## Contratos que se conservan

EntrenadorDAO: buscarPorEmail(String), buscarPorId(int), guardar(Entrenador).
EjercicioDAO: listarPorEntrenador(int), buscarPorId(int,int), guardar(int,Ejercicio),
actualizar(int,Ejercicio), eliminar(int,int); entrenadorId procede de la sesión.
Hash solo backend; normalización del email en servicios, nunca en DAO.
Ejercicio y MaterialEjercicio ya existen; material es nombre+cantidad,
objetivos es lista de códigos y jugadoresMaximos es Integer nullable.
Errores SQL no se ocultan como ausencia. Actualización idéntica devuelve true;
IDs tras commit; conservar transacciones y filtro por propietario.
Esquema: entrenador, ejercicio, objetivo, ejercicio_objetivo, material y
ejercicio_material. No insertar materiales automáticamente desde ejercicios.

Referencias: siguiente-bloque-ad.md, persistencia-jdbc.md, 01_esquema.sql,
contrato-autenticacion.md y contrato-ejercicios.md.