# Persistencia JDBC: estado actual
Actualizado el 13/11/2026. Revisión estática: ivan da07d37, main a5ebb7b, guille b0deb1a. No se han ejecutado pruebas en esta revisión documental.

## Implementado e integrado en el repositorio
El backend Java, sus beans, la capa DAO y mysql-connector-j runtime ya existen en main e ivan. No hay que crear otro Spring Boot, duplicar beans ni añadir otra vez el driver.
Clases bajo backend/src/main/java/com/volleycoach/modelo/:
- beans/Entrenador: Integer id; String nombre, email, passwordHash. Uso interno, sin exponer hash a React.
- dao/ConexionBD: variables DB_URL, DB_USER y DB_PASSWORD; conexión nueva por operación, sin acceso a MySQL en constructores.
- dao/EntrenadorDAO y EntrenadorDAOImpl: alta, búsqueda por ID/email; conservan email y hash recibidos.
- dao/EjercicioDAO y EjercicioDAOImpl: crear, listar, buscar, actualizar y eliminar por propietario.
- dao/AccesoDatosException y EmailDuplicadoException: errores con causa SQL; PSP los traduce a HTTP.

PreparedStatement y recursos cerrados. Guardar/actualizar incluyen ejercicio, objetivos y materiales en una transacción. ID asignado tras commit; rollback conserva la causa original y añade fallos de rollback como suprimidos.
Actualizar bloquea por ID y propietario con FOR UPDATE; datos idénticos devuelven true. Lecturas usan una instantánea REPEATABLE_READ. DELETE conserva catálogos y elimina relaciones por CASCADE.
Sin resultados: colección vacía, búsqueda null, actualización/borrado false. Fallo SQL: excepción. Las listas se recuperan ordenadas por código/nombre; su orden original no se almacena. El DAO rechaza listas/elementos null y objetivos vacíos. No crea ni normaliza materiales automáticamente.

## Integración de aplicación: revisión anterior y actualización de Guille
Tener DAO en el mismo backend no significa tener el flujo HTTP conectado.
En la revisión anterior de ivan, SecurityConfig usaba InMemoryUserDetailsManager, AuthController expone csrf/me y EjercicioController solo POST /api/ejercicios/prueba. Faltan registro real, autenticación contra EntrenadorDAO y CRUD HTTP contra EjercicioDAO.
Guille coordina beans Spring, servicios, seguridad, BCrypt y errores HTTP; AD proporciona persistencia y pruebas. Las implementaciones DAO no son componentes automáticos: acordar su registro/inyección con PSP. No aceptar entrenadorId del JSON: el servicio obtiene la identidad de la sesión.

## Firmas existentes
```java
// EntrenadorDAO
Entrenador buscarPorEmail(String email);
Entrenador buscarPorId(int id);
Entrenador guardar(Entrenador entrenador);

// EjercicioDAO
ArrayList<Ejercicio> listarPorEntrenador(int entrenadorId);
Ejercicio buscarPorId(int entrenadorId, int ejercicioId);
Ejercicio guardar(int entrenadorId, Ejercicio ejercicio);
boolean actualizar(int entrenadorId, Ejercicio ejercicio);
boolean eliminar(int entrenadorId, int ejercicioId);
```
Ya están implementadas; no son clases por crear. Guille confirma ahora AuthService.java y PersistenciaConfig.java creados y EntrenadorDAO registrado en Spring. Él conecta registro, login, seguridad y CRUD. Email: normalización en servicios con trim().toLowerCase(Locale.ROOT) en registro y login; el DAO no normaliza. No modificar AuthService, SecurityConfig, AuthController, EjercicioService ni PersistenciaConfig sin coordinación previa. Esta actualización recoge su comunicación, no una nueva comprobación de código o ejecución de pruebas.

## Ejecuciones documentadas: no mezclar resultados
| Fuente / contexto | Resultado reportado | Interpretación |
| --- | --- | --- |
| Histórico 11-12/11, guille d4a2b81 | 20 correctas; con AD, 27 correctas y 7 MySQL omitidas | Validación antigua en copia temporal. |
| Actualización de este documento del 13/11 | 66 correctas, 0 omitidas, incluidas 7 MySQL; MySQL Server 8.0.46 y volleycoach_test | Resultado reportado por el equipo; no se adjuntó log en esta revisión. |
| CODEX_AD en ivan da07d37, ejecución directa del 13/11 | ./mvnw.cmd clean test: 66 contabilizadas, 59 correctas y 7 MySQL omitidas; 0 fallos/errores | En ESTA ejecución no se activó RUN_MYSQL_TESTS. No invalida una ejecución anterior con MySQL. |
| contrato-autenticacion.md en guille b0deb1a, 13/11 | 71 correctas, incluidas 7 MySQL | Otra referencia/ejecución; no asumir 71 para cualquier checkout. |

No hemos reejecutado esos comandos aquí ni comprobado sus informes locales. Una omisión actual no significa que MySQL nunca se haya probado. Ninguno de estos resultados acredita por sí solo el flujo completo React -> HTTP -> MySQL ni un reinicio completo de la aplicación.

## Ejecutar pruebas en el backend integrado
Java 21 y wrapper del proyecto, desde backend:
```powershell
.\mvnw.cmd clean test
```
El cambio de ivan documenta una corrección del wrapper Windows: comprobar Target antes de indexar Target[0] cuando .m2 no informa esa propiedad. La ejecución directa registrada usó Java 21.0.13 y variables de proceso, sin modificar permanentemente Java; el log local backend/maven-clean-test.log está ignorado.
backend/validar-ad.ps1 exporta origin/guille a una copia temporal y superpone AD; es una herramienta histórica de compatibilidad, NO el camino principal para verificar el backend ya integrado. Puede probar una revisión diferente del checkout.

### MySQL real, activación explícita
PersistenciaMySqlTest exige RUN_MYSQL_TESTS=true y URL que apunte a /volleycoach_test; comprueba el catálogo activo en cada conexión. Usar usuario exclusivo con permisos solo sobre test.
Instalar el esquema solo si no existe, a partir de una copia de 01_esquema.sql cambiando todas las referencias volleycoach por volleycoach_test. No ejecutar la instalación inicial sobre tablas existentes, ni añadir DROP para resolver errores.
Configurar DB_URL=jdbc:mysql://localhost:3306/volleycoach_test, DB_USER y DB_PASSWORD fuera de Git, también en IntelliJ si se ejecuta desde allí.
```powershell
# Desde backend, con las variables DB_* ya configuradas para test:
$env:RUN_MYSQL_TESTS = 'true'
.\mvnw.cmd test
```
No usar volleycoach para las pruebas de limpieza. Cada test crea datos únicos y elimina sus filas. Los hashes ficticios de pruebas DAO no sirven como cuentas demo para login. Nuevas instancias DAO prueban conexiones nuevas; el reinicio completo y la integración con sesión deben comprobarse aparte.

## Siguiente bloque de AD confirmado por Guille
No se necesitan tablas nuevas: material y ejercicio_material ya existen y conservan su estructura y JSON nombre + cantidad.
1. Implementar MaterialDAO y MaterialDAOImpl con ArrayList<String> listar() y boolean existe(String nombre); comparación exacta de mayúsculas, tildes y espacios, independiente de la equivalencia de MySQL. Sin bean Material.
2. Añadir pruebas aisladas de persistencia. No esperar la lista definitiva para implementar.
3. Preparar SQL sin ejecutar la carga compartida: balon, cono, red, aro y peto están aceptados como valores iniciales canónicos, pero Guille/Josele deben confirmar la lista definitiva y posibles ampliaciones.
4. Guille registra el DAO en Spring, crea GET /api/materiales y valida desde EjercicioService. React consume la API; MySQL es la fuente de verdad.
5. Trabajar en ivan y comunicar resultados antes de otro Pull Request.
Consultar siguiente-bloque-ad.md y CODEX_AD.md. Guille reporta 71 pruebas correctas, incluidas 7 MySQL, y su rama sincronizada con main; no se han reejecutado aquí.
Equipos, categorías y sesiones quedan para un contrato posterior. Está aceptado que las sesiones conserven copias históricas de los ejercicios; no crear todavía sus tablas definitivas.
