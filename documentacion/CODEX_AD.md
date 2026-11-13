# VolleyCoach: instrucciones actuales para Codex de Acceso a Datos
Actualización 13/11/2026. Sustituye las instrucciones históricas del 12/11; el historial permanece en Git. Lee este archivo una vez y después los archivos necesarios, sin cargar de nuevo todos los PDF.

## Estado verificado y alcance
Repo: https://github.com/guillermocastejon922/proyecto-entrenador-voley
Referencias revisadas antes de esta actualización: ivan da07d37; main a5ebb7b; guille b0deb1a; josele 88025ca. Haz fetch antes de decidir porque las ramas están avanzando.
main e ivan YA incluyen Spring Boot, seguridad, driver MySQL, Entrenador, ConexionBD, EntrenadorDAO/Impl, EjercicioDAO/Impl y excepciones. No crees otro proyecto ni repitas ese trabajo.
El controlador de ejercicios aún solo valida en /api/ejercicios/prueba; no guarda. En ivan la autenticación sigue con InMemoryUserDetailsManager y falta registro real conectado al DAO.
React ya utiliza material como array y máximo opcional; catálogo aún provisional. Hay biblioteca y entrenamientos de prueba. No afirmar integración completa.

Reparto: AD = esquema/JDBC/DAO/transacciones/pruebas/archivos; Guille = servicios, HTTP, seguridad, BCrypt; Josele = React. Trabaja en ivan, preserva cambios locales y explica en español con Java clásico. No JPA/Hibernate ni lambdas innecesarias. No modificar frontend, seguridad o contratos compartidos unilateralmente.

## Pruebas: hechos separados
- persistencia-jdbc.md reportó una ejecución con 66 correctas incluyendo 7 MySQL.
- La ejecución directa registrada en ivan da07d37 hizo 66 contabilizadas: 59 correctas, 7 MySQL omitidas, cero fallos/errores. RUN_MYSQL_TESTS no estaba activo.
- guille b0deb1a documenta otra ejecución con 71 correctas incluyendo 7 MySQL.
Son contextos distintos. Esta revisión no ejecutó tests; no atribuyas resultados a otro commit. La corrección del wrapper Windows Target[0] ya está documentada en ivan. El comando normal es ./mvnw.cmd test desde backend; validar-ad.ps1 usa una copia temporal y no es la ruta principal.
Ver persistencia-jdbc.md para detalle, configuración y pruebas MySQL aisladas.

## Primer encargo ejecutable
Implementa MaterialDAO y MaterialDAOImpl, lectura del catálogo existente, más pruebas. No necesita conocer aún la lista oficial de materiales ni tablas nuevas.
1. git status, rama, instrucciones locales y git fetch origin; conserva cambios y revisa diferencias antes de actualizar ivan. Lee documentacion/siguiente-bloque-ad.md.
2. Revisa base-datos/01_esquema.sql, ConexionBD, las excepciones DAO, los tests existentes y los contratos más recientes. Comprueba si alguien ya creó MaterialDAO; reutiliza en ese caso.
3. Usa el contrato propuesto abajo para una implementación local revisable; no lo presentes como acuerdo ya aprobado por Guille. Clase bajo com.volleycoach.modelo.dao, inyección por constructor de ConexionBD y patrón de errores existente.
```java
ArrayList<String> listar();
boolean existe(String nombre);
```
listar: SELECT nombre FROM material ORDER BY nombre; lista vacía si no hay datos.
existe: true solo si el nombre canónico exacto está almacenado; false si no existe, incluyendo null. Define y prueba esa política. No aplicar trim/minúsculas ni usar la collation para aceptar variantes silenciosamente. Una consulta parametrizada puede recuperar el candidato y confirmar con String.equals, evitando convertir balon/balón por accidente.
PreparedStatement, try-with-resources, sin conexiones globales. Fallo SQL -> AccesoDatosException con causa, nunca lista vacía/false. No insertar materiales desde el DAO de ejercicios.
4. Prueba listado vacío/ordenado, existencia exacta, variante de mayúsculas/tildes/espacios, null y error de conexión; prueba real aislada en volleycoach_test con datos propios y limpieza selectiva. No exigir al entorno una tabla vacía si contiene datos de otros tests; usa aislamiento o una prueba unitaria para ese caso.
5. Ejecuta los tests existentes con el wrapper; MySQL solo si la URL es volleycoach_test y las credenciales locales están disponibles. Reporta correctos, fallos y omitidos; no inventes resultados.
6. Actualiza documentación con archivos cambiados y comandos/resultados. No fusionar main ni tocar ramas ajenas. Prepara cambios pequeños para revisión.

## Antes de activar el catálogo compartido
Propuesta en documentacion/siguiente-bloque-ad.md. NO convertir la propuesta en catálogo oficial ni ejecutar INSERT en volleycoach sin confirmación de los nombres por el equipo.
Puede implementarse y probarse MaterialDAO con datos aislados mientras se espera. Acordar firmas y quién lo registra como bean Spring antes de integrar servicios.
Si se confirma la propuesta, crear base-datos/02_catalogo_materiales.sql a partir del bloque documentado, revisando antes nombres existentes y diferencias por collation. No borrar/renombrar referencias existentes automáticamente. Repetir instalación inicial no es una migración.

## Contratos existentes que debes conservar
Entrenador: Integer id; String nombre, email, passwordHash. Hash solo backend, recibido del servicio.
EntrenadorDAO: buscarPorEmail(String), buscarPorId(int), guardar(Entrenador).
EjercicioDAO: listarPorEntrenador(int), buscarPorId(int,int), guardar(int,Ejercicio), actualizar(int,Ejercicio), eliminar(int,int); el primer int es entrenadorId de sesión.
Ejercicio y MaterialEjercicio ya existen; material es ArrayList<MaterialEjercicio> con nombre y cantidad; objetivos es ArrayList<String>; jugadoresMaximos Integer nullable. No añadir propietario como entrada del formulario.
Lista vacía/null/false significan ausencia; fallos SQL lanzan excepción. Actualización idéntica es true. Guardar devuelve ID tras commit. Filtrar siempre por propietario y preservar transacciones.

SQL: seis tablas entrenador, ejercicio, objetivo, ejercicio_objetivo, material y ejercicio_material; cantidades positivas, máximo NULL o >= mínimo, claves compuestas y CASCADE solo en relaciones del ejercicio. Esquema completo en 01_esquema.sql. No se necesitan más tablas para este encargo.
Nombre/email: respetar límites del DTO actual (150/254); password_hash VARCHAR(255), nunca password en claro. El contrato de autenticación de Guille ya documenta mínimo 9 caracteres, mayúscula, minúscula, número y máximo 72 bytes UTF-8. PSP implementa esas reglas; AD no las duplica. No reintroducir mínimo 8 de documentación antigua.
En la fase siguiente: equipos, roles por equipo, jugadores y sesiones con copias históricas. Antes de escribir SQL, acordar atributos; el formulario provisional no es contrato definitivo. Solo entrenadores tienen cuenta; biblioteca personal; ausencia de un tipo de ejercicio en una sesión solo avisa.

Referencias: persistencia-jdbc.md, siguiente-bloque-ad.md, contrato-autenticacion.md, contrato-ejercicios.md y https://www.figma.com/board/kljJXXvpaMVTxje9hcNGfC
