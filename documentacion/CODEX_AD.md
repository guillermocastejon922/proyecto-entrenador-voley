# VolleyCoach: traspaso a Codex local (Acceso a Datos)
Fecha: 12/11/2026. Lee este archivo una vez y después solo los archivos necesarios. No releas los PDF para cada tarea. Este texto orienta el trabajo; el código y los acuerdos posteriores prevalecen.

**Actualización local del 12/11/2026:** ya existe una primera implementación de las clases AD y pruebas en `ivan`. Consulta el estado al final y `documentacion/persistencia-jdbc.md`; las secciones históricas siguientes describen el estado previo.

## Objetivo y límites
Implementa persistencia MySQL con JDBC, PreparedStatement y DAO dentro del backend existente. No uses JPA/Hibernate ni crees otro Spring Boot. Explica los cambios en español, con Java clásico y sin lambdas innecesarias. El usuario trabaja en el esquema SQL; coordina nombres con él y conserva sus cambios locales.
Guille: servicios/controladores, seguridad, hash BCrypt y HTTP. Josele: React. Acceso a Datos: SQL, conexión, DAO, transacciones y pruebas; más adelante archivos/PDF. Entrega: 25/11/2026.
Primer hito: registro/login + crear/listar ejercicio desde React + persistir tras reinicio + aislamiento entre dos cuentas. No está terminado.

## Evidencia del repositorio al preparar este archivo
Repositorio: https://github.com/guillermocastejon922/proyecto-entrenador-voley
- main: c3d0a2ea9e05dd1d6203954ddd72560e5f2cfc5f; solo estructura y README, sin proyecto Java.
- ivan: 3046c0a5b0f89a6620a4034f734aa6c8ef536866, antes de añadir este MD. Incorpora base-datos/01_esquema.sql; todavía no tiene backend Java.
- guille: d4a2b8120ac1c908829ac662c4285d9d9bf1dfec. Java 21, Spring Boot 4.1.2 en pom.xml. Beans, validaciones, servicio, controlador temporal y tests.
- josele: 72c9c693c80c6a5d85d4a1843da6c8832d0c8bb6. React/Vite, pantalla de acceso y biblioteca temporal.
Revisión estática del remoto, NO ejecución de Maven, React ni MySQL. Los PDF reportan 20 tests verdes del 11/11; no se han reejecutado aquí. El usuario recibió el SQL, pero no confirmó su ejecución local.

## Antes de editar
1. Lee las instrucciones locales, git status, rama y remotos; haz git fetch origin. No pierdas trabajo sin commit.
2. Comprueba si main ya integra el backend. La vía del equipo es PR guille -> main, y actualizar ivan desde main. No publiques ni fusiones ramas ajenas por tu cuenta. Si sigue faltando la base, comunica esta dependencia; puedes inspeccionar origin/guille y preparar el diseño/contratos sin crear un backend duplicado. Si el equipo acuerda otra base, documenta cuál.
3. Con el backend disponible, lee pom.xml, documentacion/contrato-ejercicios.md, modelo/beans/Ejercicio.java, MaterialEjercicio.java, modelo/procesos/EjercicioService.java y controlador/EjercicioController.java; todos bajo backend/src/main/java/com/volleycoach/ salvo los dos primeros.
4. Lee base-datos/01_esquema.sql de ivan. En backend ejecuta .\mvnw.cmd test desde PowerShell (./mvnw test en Linux). Registra errores reales antes de tocar dependencias.

## Qué existe y qué debes respetar
Ejercicio: Integer id; String titulo, descripcion, tipo; ArrayList<String> objetivos; int duracionMinutos, jugadoresMinimos; Integer jugadoresMaximos; ArrayList<MaterialEjercicio> material.
MaterialEjercicio: String nombre; int cantidad. Reutiliza ambos beans. Ejercicio no tiene entrenadorId.
El servicio valida máximo >= mínimo y duplicados de objetivos/material (trim + minúsculas para comparar material). Todavía no valida pertenencia al catálogo de materiales.
POST /api/ejercicios/prueba valida y devuelve el objeto con 200; NO guarda ni autentica. POST /api/ejercicios con 201 es contrato previsto, no endpoint implementado.
No hay Spring Security, driver MySQL ni DAO en el pom/código revisado. No añadas autenticación al trabajo de AD ni identidades de entrenador fijas para simularla.
Errores HTTP existentes: {codigo, mensaje, errores}; PSP adapta las excepciones DAO a HTTP.

## SQL publicado y mapeo
Base: volleycoach, InnoDB, utf8mb4_unicode_ci. Script de instalación inicial, no migración idempotente; no ejecutarlo sobre tablas existentes ni añadir DROP para resolver errores. MySQL 8.0.16+ según la guía para CHECK.
- entrenador: id INT PK AUTO_INCREMENT; nombre VARCHAR(150), email VARCHAR(254) UNIQUE, password_hash VARCHAR(255), todos NOT NULL.
- ejercicio: id INT PK AUTO_INCREMENT; entrenador_id INT FK -> entrenador.id; titulo TEXT, descripcion TEXT, tipo VARCHAR(10) ascii_bin, duracion_minutos INT, jugadores_minimos INT NOT NULL; jugadores_maximos INT NULL.
- objetivo: codigo VARCHAR(32) ascii_bin PK.
- ejercicio_objetivo: PK compuesta (ejercicio_id, objetivo_codigo); ambas FK, NOT NULL.
- material: nombre VARCHAR(100) PK. Catálogo vacío; valores por acordar.
- ejercicio_material: PK compuesta (ejercicio_id, material_nombre); ambas FK; cantidad INT NOT NULL.
Borrar ejercicio elimina sus relaciones por CASCADE. Entrenador y catálogos referenciados: RESTRICT.
CHECK: tipo ANALITICO/SINTETICO/GLOBAL; duración y mínimo >=1; máximo NULL o >=mínimo; cantidad >=1.
Objetivos insertados: RECEPCION, SAQUE, DEFENSA, COLOCACION, ATAQUE, BLOQUEO, PREPARACION_FISICA.
Mapea camelCase Java a snake_case SQL. material es lista de objetos, nunca String. material=[] es válido; null no. Objetivos deben tener al menos un elemento. El servicio valida no blancos, listas y catálogo; las FK no garantizan una lista no vacía.
TEXT tiene límite físico; 120/5000 no son límites aprobados. Acordar tamaños/normalización de cuentas y materiales con PSP. La collation SQL no equivale exactamente a trim/lowercase Java: no inventar normalización, conservar nombres canónicos compartidos.

## Contratos DAO: propuesta pendiente de acuerdo con Guille
No hay interfaces DAO implementadas en las ramas revisadas. No presentar estas firmas como acuerdo cerrado. Si el repo ya trae unas nuevas, compáralas antes de crear otras.
Entrenador propuesto: Integer id; String nombre, email, passwordHash; constructor vacío y getters/setters. No devolver este bean con hash a React ni incluir hash en toString/logs.
```java
// EntrenadorDAO
Entrenador buscarPorEmail(String email);
Entrenador buscarPorId(int id);
Entrenador guardar(Entrenador entrenador);

// EjercicioDAO: dueño recibido desde sesión por el servicio
ArrayList<Ejercicio> listarPorEntrenador(int entrenadorId);
Ejercicio buscarPorId(int entrenadorId, int ejercicioId);
Ejercicio guardar(int entrenadorId, Ejercicio ejercicio);
boolean actualizar(int entrenadorId, Ejercicio ejercicio);
boolean eliminar(int entrenadorId, int ejercicioId);
```
Semántica propuesta: lista vacía sin resultados; null si no existe/no pertenece; guardar devuelve ID generado tras commit; false en actualizar/eliminar si no existe/no pertenece; actualizar datos idénticos devuelve true. Un error SQL real lanza excepción con causa, nunca se disfraza de resultado vacío.
Proponer AccesoDatosException y caso distinguible de email duplicado; PSP traduce este último a 409. Hash BCrypt: lo genera/comprueba Guille, el DAO solo almacena/recupera.

## Implementación por pasos
A. Cierra base de integración, firmas y bean de entrenador con Guille; documenta las decisiones. El catálogo definitivo puede esperar para probar ejercicios sin material.
B. Añade una sola dependencia mysql-connector-j (runtime, versión gestionada por parent si existe). DriverManager es la propuesta inicial: ConexionBD en modelo.dao, configuración DB_URL/DB_USER/DB_PASSWORD externa, una conexión por operación y ningún acceso automático a BD en constructores. Coordina el cambio de pom; no cambies versiones para ocultar errores del entorno.
C. Implementa EntrenadorDAO/Impl con parámetros, claves generadas y cierre de recursos; después EjercicioDAO/Impl. Usa paquetes com.volleycoach.modelo.dao y modelo.beans. Evita guardar conexiones globales.
D. Guardar/actualizar ejercicio: misma conexión y transacción para fila, objetivos y materiales; commit solo al completar; rollback ante fallo y preservar causa original si rollback falla. No añadir materiales al catálogo automáticamente.
E. Filtra por entrenador en buscar, listar, actualizar y eliminar. En actualizar, SELECT ... FOR UPDATE por id+dueño antes de reemplazar relaciones; no confundir cero filas cambiadas con inexistencia. Lee relaciones solo después de comprobar el dueño. Conserva null con getObject(..., Integer.class) y setNull(..., Types.INTEGER).
F. Prueba en volleycoach_test, activación explícita; no ejecutar pruebas destructivas sobre volleycoach. Crea datos ficticios y hashes válidos de prueba sin credenciales reales. Materiales de prueba aislados no constituyen catálogo oficial. Entrega documentación de ejecución y commits pequeños en rama propia; el PR a main es revisión del equipo.

## Pruebas necesarias y criterio de terminado
- Alta/búsqueda de cuentas y email duplicado; IDs generados.
- Guardar y reconstruir objetivos/material/cantidad; material vacío; máximo NULL.
- Actualización idéntica y modificada; borrado solo de relaciones, sin borrar catálogos.
- Cuenta B no puede leer, actualizar ni borrar ejercicio de A.
- Fallo de FK revierte TODA la operación; fallo de conexión produce error, no lista vacía.
- Datos sobreviven nueva conexión/reinicio; tests anteriores siguen pasando.
Reporta comandos y resultados; si falta MySQL o configuración, indica pruebas no ejecutadas. No declares integrado HTTP/React por pasar pruebas DAO.

## Avisos de integración que deben conocer los compañeros
Josele: FormularioEjercicio.jsx y ejerciciosPrueba.js aún usan material String; TarjetaEjercicio.jsx lo imprime directamente. Deben pasar a objetos nombre/cantidad y añadir máximo opcional. BibliotecaEjercicios usa useState con datos demo; no persiste. App.jsx solo monta Acceso sin callbacks de login/registro; autenticación no conectada. Sus callbacks usan correo/contrasena; el plan de API usa email/password, requiere adaptador/acuerdo. No cambiar frontend desde AD.
Guille: conectar DAO y propietario autenticado; implementar CRUD/seguridad y mapeo de errores. Validar catálogo antes de JDBC. Hay un hueco a revisar: @Valid no prohíbe elementos null dentro de material y el servicio los omite; coordinar @NotNull en elementos/pruebas.
No reabrir decisiones deportivas: solo entrenadores tienen cuenta; biblioteca personal; rol por equipo; sesiones guardan copia histórica; ausencia de tipos en una sesión solo avisa. Equipos, sesiones, pizarra, archivos/IA/correo van después del primer flujo, sin inventar atributos ahora.

## Referencias y actualización
- SQL: base-datos/01_esquema.sql, commit 3046c0a.
- Contrato vivo: documentacion/contrato-ejercicios.md en guille hasta integrarlo.
- Guías de contexto del 11/11 y IVAN.pdf del 12/11: fuentes históricas; no requieren adjuntarse si estos archivos bastan.
- E/R y relacional: https://www.figma.com/board/kljJXXvpaMVTxje9hcNGfC
Al terminar cada bloque, actualiza este archivo con hechos, archivos y pruebas; distingue implementado, probado y pendiente. Esta revisión solo añadió SQL y documentación, no implementó Java.

## Primera implementación local AD — 12/11/2026

Por petición del usuario se han creado las clases en los paquetes previstos del backend: `modelo.beans.Entrenador`; en `modelo.dao`, `ConexionBD`, `EntrenadorDAO/Impl`, `EjercicioDAO/Impl`, `AccesoDatosException` y `EmailDuplicadoException`. Se mantienen las firmas propuestas como base de trabajo pendiente de revisión con Guille; no se presentan como acuerdo del equipo.

Implementado: JDBC con parámetros, cierre de recursos, configuración externa, IDs tras commit, transacciones de fila/relaciones, rollback conservando causas, actualización con bloqueo y aislamiento por propietario. El bean de entrenador es interno y el hash lo aporta el servicio. Se conserva el SQL existente y no se modifica el frontend ni los servicios de Guille.

Dependencia de integración: tras `git fetch origin`, `main` sigue sin backend Java y `origin/guille` permanece en `d4a2b81`. No se han fusionado ramas ni duplicado beans/proyecto. Falta incorporar el backend por el flujo del equipo y añadir mysql-connector-j runtime al POM real. Mientras tanto `backend/validar-ad.ps1` permite compilar contra una exportación temporal del backend de Guille con el driver, sin cambiar ramas.

Pruebas: 20 tests originales correctos antes de añadir AD; con AD, 27 correctos y 7 MySQL omitidos, sin fallos, usando Java 21.0.13/Maven 3.10.0 en una copia temporal. No se han ejecutado pruebas MySQL: faltan configuración de acceso y confirmación de esquema test. No se ha modificado ninguna base de datos ni se declara terminado el flujo HTTP/React. Detalles, comandos y pendientes en `documentacion/persistencia-jdbc.md`.

## Ejecución del backend integrado — 13/11/2026

El checkout de `ivan` ya contiene `backend/pom.xml`, el wrapper, los beans, los DAO y las clases/tests de seguridad del equipo. El POM incluye mysql-connector-j runtime. La validación de este bloque se ha ejecutado directamente sobre `backend`, sin exportar otra rama.

Corregido `backend/mvnw.cmd`: la lectura de `Target[0]` fallaba si el directorio `.m2` no tenía una propiedad Target informada. Ahora se comprueba antes de indexar y se usa la ruta normal en ese caso.

Comando ejecutado desde `backend`: `./mvnw.cmd clean test`, con `JAVA_HOME=C:\Users\Lenovo\.jdks\corretto-21.0.13`, `MAVEN_USER_HOME=C:\Users\Lenovo\.m2` y `MAVEN_ARGS=--no-transfer-progress`, establecidos solo para el proceso. Resultado: BUILD SUCCESS, código 0; 66 tests contabilizados, 59 correctos, 0 fallos, 0 errores y 7 MySQL omitidos por no activar RUN_MYSQL_TESTS. Duración: 02:03 min. La salida completa se conserva localmente en `backend/maven-clean-test.log` (ignorado por Git). No se han modificado la configuración permanente de Java ni bases de datos; las pruebas MySQL siguen pendientes.
