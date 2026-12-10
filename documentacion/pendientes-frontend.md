# VolleyCoach · Pendientes del frontend

Seguimiento de la rama `josele` actualizado el 10 de diciembre de 2026. Entrega del proyecto el 16 de diciembre.

## Biblioteca de ejercicios

- [x] Conectar alta, consulta, edición, duplicado y borrado con la API. Cargar el selector y el filtro desde el catálogo real de materiales.
- [x] Verificar persistencia al recargar, aislamiento entre cuentas y compilación de producción. [Registro de pruebas del 9 de diciembre](avance-frontend-2026-12-09.md).
- [ ] Completar dos pruebas manuales: provocar un fallo de guardado y comprobar que se conservan los campos. Hacer doble clic en Guardar y comprobar en Red que sale una sola petición.

## Trabajo que ya podemos empezar

1. **Ejercicio con IA**
   - [ ] Pedir indicaciones, llamar a `POST /api/ia/ejercicios` y abrir la propuesta en el formulario de ejercicio existente.
   - [ ] Probar edición y guardado, persistencia al recargar y cancelación sin crear una tarjeta. Mostrar carga y errores, evitar envíos dobles y mantener disponible la creación manual.
   - [ ] En ambos formularios de IA, mostrar el mensaje de `429 LIMITE_IA` y evitar reintentos automáticos. Generar ejercicios y entrenamientos comparte una cuota de 10 peticiones por entrenador y hora y 50 globales por hora.
2. **Entrenamiento con IA**
   - [ ] Conectar `POST /api/ia/entrenamientos`. Elegir fecha, editar, quitar, sustituir, añadir desde biblioteca y reordenar ejercicios. Recalcular la duración total.
   - [ ] Verificar que cambiar la sesión conserva los originales de biblioteca y que un ejercicio generado solo se añade a la biblioteca mediante una acción explícita.
3. **Envío por correo**
   - [ ] Añadir la acción a la pantalla de entrenamiento. Confirmar el destinatario y enviar la fecha y el contenido actual a `POST /api/correo/entrenamientos`, tanto para sesiones manuales como generadas.
   - [ ] Mostrar aceptación, errores y el aviso de límite (`429`, 5 intentos por entrenador y hora y 100 globales por hora). Evitar envíos dobles y comprobar que compartir una sesión conserva su estado de guardado.

Para probar estos tres flujos, usar el backend de `guille-ia` con sesión y CSRF. Seguir la [guía de arranque en Windows](https://github.com/guillermocastejon922/proyecto-entrenador-voley/blob/guille-ia/backend/arranque.md). Groq y Brevo se configuran en Spring Boot. Consultar los [contratos de Guillermo](https://github.com/guillermocastejon922/proyecto-entrenador-voley/tree/guille-ia/documentacion).

## Trabajo con dependencias del backend

### CRUD de entrenamientos

- [ ] Preparar el formulario según el [contrato propuesto](https://github.com/guillermocastejon922/proyecto-entrenador-voley/blob/guille-ia/documentacion/contrato-entrenamientos.md). Mantener copias independientes al duplicar sesiones o añadir ejercicios. Al guardar, validar fecha y entre 1 y 20 ejercicios, conservar su orden y retirar UUID temporales, identificadores de ejercicios y `ejercicioOrigenId`.
- [ ] Cuando estén los endpoints REST y la persistencia JDBC, conectar alta, listado, detalle, edición y borrado. Comprobar el duplicado, la persistencia al recargar y la conservación del borrador si falla el guardado.

### Importación y exportación de ejercicios

- [ ] Preparar los botones y la confirmación según el [contrato provisional](https://github.com/guillermocastejon922/proyecto-entrenador-voley/blob/guille-ia/documentacion/contrato-archivos.md). La exportación descarga un JSON. La importación envía el archivo en el campo `archivo` de un formulario multipart. Se admite la versión 1, con 1–100 ejercicios y un máximo de 1 MB.
- [ ] Cuando estén los controladores y la persistencia transaccional, probar exportación y reimportación, mostrar el número importado y refrescar la biblioteca. Probar también un lote con un ejercicio inválido y comprobar que la biblioteca conserva su contenido anterior.

## Cierre para la entrega

- [ ] Revisar móvil, teclado, carga, errores y confirmaciones. Compilar y repetir los flujos desde React contra el backend integrado.
- [ ] Subir cada bloque probado a `josele` y dejar constancia de qué se comprobó para la revisión con el equipo.
- [ ] Con el equipo, validar la rama de integración y el arranque limpio. Preparar evidencias de la demo, nuestra parte de la documentación y la defensa, incluida la diapositiva sobre el uso de agentes de IA.
