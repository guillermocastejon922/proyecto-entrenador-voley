# Entrega de Acceso a Datos

11/12/2026. La base de `guille-ia` (`2660dbf`) se integró en `ivan` en
`c77209c`. El trabajo de AD reutiliza los beans, el DTO de ejercicios,
`ArchivoException` y la interfaz de entrenamientos de Guille.

## Java y firmas para Guille

| Archivos bajo `backend/src/main/java/com/volleycoach` | Contrato |
| --- | --- |
| `modelo/dao/EjercicioArchivoDAO.java`, `EjercicioArchivoDAOImpl.java` | `ArchivoEjerciciosDTO leer(InputStream entrada)`, `byte[] escribir(ArchivoEjerciciosDTO archivo)` |
| `modelo/dao/EntrenamientoArchivoDAO.java`, `EntrenamientoArchivoDAOImpl.java`, `dto/ArchivoEntrenamientoDTO.java` | `ArchivoEntrenamientoDTO leer(InputStream entrada)`, `byte[] escribir(ArchivoEntrenamientoDTO archivo)` |
| `modelo/dao/JsonIntercambio.java` | Representación privada de intercambio y configuración local de Jackson 3. |
| `modelo/dao/EjercicioDAO.java`, `EjercicioDAOImpl.java` | `int guardarLote(int entrenadorId, ArrayList<Ejercicio> ejercicios)`. Una transacción, con relaciones y claves nuevas. |
| `modelo/dao/EntrenamientoDAOImpl.java` | Constructor con `ConexionBD`. Interfaz existente con `listarPorEntrenador(int)`, `buscarPorId(int,int)`, `guardar(int,Entrenamiento)`, `actualizar(int,Entrenamiento)` y `eliminar(int,int)`. |

Los DAO de archivo dejan abierto el flujo ajeno y propagan errores técnicos
con `ArchivoException`. El DAO JDBC de sesiones filtra por propietario,
reconstruye copias ordenadas y sustituye las copias al editar conservando
el ID de sesión. El resultado de alta tiene sus claves tras el commit y
el objeto de entrada permanece disponible para crear otra copia.

## SQL y ejemplos

- En `volleycoach` existente, Iván ejecuta
  [04_entrenamientos_relacional.sql](../base-datos/04_entrenamientos_relacional.sql)
  tras verificar las claves y collations referenciadas y la ausencia de
  las cuatro tablas. Si falta el catálogo, revisar y aplicar primero
  [02_catalogo_materiales.sql](../base-datos/02_catalogo_materiales.sql).
  El [README](../base-datos/README.md#actualización-de-una-base-existente)
  recoge selección, orden, comandos y consultas de comprobación.
- [03_instalacion_volleycoach.sql](../base-datos/03_instalacion_volleycoach.sql)
  instala el esquema completo para una base nueva. El
  [modelo de datos](modelo-datos.md) documenta las cuatro tablas, claves y
  relaciones. La actualización del FigJam externo queda pendiente.
- Queda pendiente recibir, validar y trasladar las filas reales de Josele.
  El [procedimiento](traslado-sesiones-josele.md) incluye inventario, exportación,
  mapa de propietarios, propuesta transaccional con IDs de destino fijos y
  consultas de verificación. El cambio de su entorno requiere comprobar los
  ejemplos migrados con Josele.

## Verificación

Desde `backend`, con Java Corretto 21.0.13 y `RUN_MYSQL_TESTS=true`,
`.\mvnw.cmd clean test` con repositorio Maven local explícito. Se usó un
usuario exclusivo en `volleycoach_test`, instalando una copia de `03` con
destino de prueba en una instancia MySQL 8.0.46 temporal.

| Batería | Total | Correctas | Fallidas | Errores | Omitidas |
| --- | ---: | ---: | ---: | ---: | ---: |
| Backend completo (29 informes Surefire) | 187 | 187 | 0 | 0 | 0 |
| ArchivosJsonDAOTest | 6 | 6 | 0 | 0 | 0 |
| EntrenamientoDAOTest | 2 | 2 | 0 | 0 | 0 |
| PersistenciaMySqlTest | 14 | 14 | 0 | 0 | 0 |
| MaterialMySqlTest | 8 | 8 | 0 | 0 | 0 |

Las últimas cuatro filas forman parte del total. Se comprobó también la ruta
incremental desde `01` y `02` en la instancia temporal. El DDL añadió cuatro
tablas, con tres claves foráneas `CASCADE` y tres `RESTRICT`, y conservó
la tabla provisional con una fila sintética. Las bases de trabajo quedaron
fuera de estas ejecuciones.

## Integración pendiente de PSP

- Registrar `EntrenamientoDAOImpl`, los dos DAO de archivo y
  `EntrenamientoService` en Spring. Activar `EntrenamientoController`
  y conectar importación y exportación con los servicios y la seguridad.
- Validar y guardar ejercicios mediante `guardarLote`. El
  [contrato de ejercicios](contrato-archivos.md) permite 1–100 al importar
  y 0–100 al exportar. Probar 100/101 ejercicios y archivos de
  1.048.576/1.048.577 bytes. Bloquear la descarga completa si supera
  el número de ejercicios o el tamaño permitido.
- Iván confirmó el [JSON v1 de una sesión](contrato-archivo-entrenamiento.md)
  por archivo, UTF-8, fecha ISO y 1–20 copias. Probar 20/21 ejercicios
  y 1.048.576/1.048.577 bytes. El límite es 1 MiB en ambas direcciones.
  Omitir IDs, propietario y duración calculada solo en el archivo.
  Tras validar, llamar a `EntrenamientoDAO.guardar` con el entrenador
  autenticado. Cada importación crea claves nuevas, incluso
  cuando el contenido ya se importó.
