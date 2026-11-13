# Persistencia JDBC: primera implementación

## Actualización del 13/11/2026

Se ha integrado la capa de persistencia JDBC con el backend de VolleyCoach.

### Cambios realizados

- Corrección de los paquetes e imports de las clases DAO.
- Incorporación del conector MySQL al pom.xml.
- Validación del esquema SQL con MySQL Server 8.0.46.
- Creación de la base de datos independiente volleycoach_test.
- Configuración de un usuario exclusivo para las pruebas mediante variables de entorno.
- Revisión de las implementaciones DAO.

### Resultado de las pruebas

- Total: 66 pruebas.
- Superadas: 66.
- Fallos: 0.
- Errores: 0.
- Omitidas: 0.

Las siete pruebas de persistencia contra MySQL real se han ejecutado correctamente.

### Próximos pasos

- Definir e insertar el catálogo oficial de materiales.
- Conectar los DAO con los servicios de Spring Boot.
- Integrar la autenticación con la persistencia de entrenadores.
- Conectar el CRUD de ejercicios con MySQL.
- Desarrollar las tablas y operaciones de equipos, categorías y sesiones.

Estado: 12/11/2026, rama `ivan`. Las firmas propuestas de `CODEX_AD.md` se han implementado como base de trabajo; siguen pendientes de revisión con Guille. No se han fusionado ramas ni conectado los servicios HTTP.

## Clases

En `backend/src/main/java/com/volleycoach/modelo/`:

- `beans/Entrenador`: ID, nombre, email y hash recibido del servicio. Bean interno: no devolverlo a React ni registrar su hash.
- `dao/ConexionBD`: configuración externa y conexión nueva por operación. Los constructores no acceden a MySQL.
- `dao/EntrenadorDAO` y `EntrenadorDAOImpl`: alta y búsqueda por ID/email. El DAO conserva el hash y el email tal como los recibe.
- `dao/EjercicioDAO` y `EjercicioDAOImpl`: crear, listar, buscar, actualizar y eliminar por propietario; reutilizan `Ejercicio` y `MaterialEjercicio` de Guille.
- `dao/AccesoDatosException` y `EmailDuplicadoException`: conservan la causa SQL. El servicio debe traducirlas al contrato HTTP sin exponer detalles internos.

Las consultas usan `PreparedStatement`. Guardar y actualizar incluyen fila, objetivos y materiales en una misma transacción. Los IDs se asignan después del commit; un fallo revierte la operación. Si falla también el rollback, se conserva como excepción suprimida en la causa original.

La actualización bloquea la fila por ID y propietario con `FOR UPDATE`, por lo que devolverá `true` aunque los datos sean idénticos. Las lecturas de ejercicios y relaciones usan una misma instantánea `REPEATABLE_READ`. El borrado aprovecha `ON DELETE CASCADE` y conserva los catálogos.

Sin resultados: lista vacía, búsqueda `null`, actualización/borrado `false`. Un fallo SQL lanza una excepción. Objetivos y materiales se reconstruyen ordenados por código/nombre; su orden de entrada no se almacena en el esquema.

El DAO rechaza listas nulas, elementos nulos y objetivos vacíos antes de escribir. Las validaciones del contrato y del catálogo corresponden al servicio; las restricciones SQL siguen siendo la última protección. No se crean materiales automáticamente ni se normalizan nombres.

## Configuración e integración pendientes

`ivan` todavía no contiene el backend Java de Guille. Estas clases ocupan sus paquetes previstos y dependen de sus beans existentes; no hay un segundo proyecto Spring Boot ni copias permanentes de esos beans.

Cuando el equipo integre el backend mediante `guille -> main -> ivan`, habrá que incorporar **una sola vez** esta dependencia al `backend/pom.xml`, cuya versión gestiona el parent:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

Variables del proceso Java: `DB_URL`, `DB_USER`, `DB_PASSWORD`. Ejemplo de URL local: `jdbc:mysql://localhost:3306/volleycoach`. No se incluyen credenciales ni valores por defecto. Configurar las variables también en la ejecución de IntelliJ si se arranca desde el IDE. La configuración se lee al construir `ConexionBD`.

El servicio podrá recibir un `EntrenadorDAOImpl`/`EjercicioDAOImpl` por constructor, creado en la configuración Spring del equipo. Estas clases no se registran automáticamente como componentes. El servicio obtiene `entrenadorId` de la sesión autenticada y lo pasa al DAO. El DAO no autentica, no genera BCrypt ni interpreta respuestas HTTP.

## Validar antes de la integración

Requisitos: Java 21 en `JAVA_HOME`, Git, `tar` y Maven. Desde la raíz:

```powershell
.\backend\validar-ad.ps1
# Si Maven no está en PATH:
.\backend\validar-ad.ps1 -ComandoMaven 'C:\ruta\a\maven\bin\mvn.cmd'
```

El script exporta la referencia `origin/guille` a una carpeta única bajo `backend/target/`, copia las clases y tests de AD y añade el driver al POM **temporal**. Ejecuta `mvn test` sin cambiar ramas ni el POM del equipo. Se puede elegir una referencia con `-ReferenciaBackend`; se imprime el commit utilizado y se conservan los informes en la carpeta temporal ignorada por Git. No ejecuta `git fetch` ni instala el esquema.

Si Windows impide ejecutar archivos `.ps1`, se puede lanzar únicamente este script en otro proceso sin cambiar la política permanente:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\backend\validar-ad.ps1 -ComandoMaven 'C:\ruta\a\maven\bin\mvn.cmd'
```

Tras la integración bastará con `cd backend` y `.\mvnw.cmd test`.

## Pruebas reales MySQL

`PersistenciaMySqlTest` está desactivada salvo que `RUN_MYSQL_TESTS=true`. Exige que la URL apunte exactamente a `/volleycoach_test` y comprueba el catálogo activo en cada conexión antes de preparar datos. Conviene usar un usuario exclusivo con permisos solo sobre esa base.

Primero instala el contenido de `base-datos/01_esquema.sql` en un esquema nuevo de pruebas, cambiando todas las referencias de `volleycoach` por `volleycoach_test` en una copia. No ejecutes el script inicial sobre tablas existentes: no es una migración. Los tests no crean ni borran tablas.

Configura `DB_URL=jdbc:mysql://localhost:3306/volleycoach_test`, `DB_USER` y `DB_PASSWORD` fuera del repositorio. Después:

```powershell
$env:RUN_MYSQL_TESTS = 'true'
.\backend\validar-ad.ps1
# Tras integrar el backend: .\mvnw.cmd test desde backend.
```

Cada prueba crea dos cuentas y un material con identificadores únicos; elimina únicamente sus filas al terminar. Ese material no define el catálogo oficial. Los hashes son ficticios. Se comprueban claves generadas, email duplicado, reconstrucción, material vacío, máximo nullable, actualización idéntica y modificada, aislamiento de cuentas, rollback de alta/actualización y borrado de relaciones sin borrar catálogos. Una nueva instancia DAO verifica la lectura desde conexiones nuevas; aún no se ha probado un reinicio completo de la aplicación.

## Validación realizada

- Backend de `origin/guille`, commit `d4a2b81`, sin cambios de AD: **20 tests correctos**.
- Mismo backend más las clases y pruebas AD: **27 tests correctos y 7 MySQL omitidos**, sin fallos. Compilación con Java 21.0.13 y Maven 3.10.0; Spring Boot 4.1.2 conservado.
- El wrapper no pudo arrancar en este entorno (`Cannot start maven from wrapper`). Se usó directamente Maven instalado, indicando el repositorio local. La primera ejecución offline falló por dependencias ausentes; la ejecución con descarga terminó correctamente.
- MySQL está en marcha, pero faltan las variables de acceso y la confirmación del esquema `volleycoach_test`: **no se han ejecutado las pruebas contra MySQL** ni modificado bases de datos.
- Pendientes: revisión de firmas, integración del backend y dependencia runtime en el POM real, catálogo oficial de materiales, pruebas MySQL y conexión de servicios/autenticación/React.
