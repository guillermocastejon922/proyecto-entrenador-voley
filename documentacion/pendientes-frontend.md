# VolleyCoach · Pendientes del frontend

Seguimiento de la rama `josele` actualizado el 9 de diciembre de 2026. Entrega del proyecto el 16 de diciembre.

## Biblioteca de ejercicios

- [x] Conectar alta, consulta, edición, duplicado y borrado con la API. Cargar el selector y el filtro desde el catálogo real de materiales.
- [x] Verificar persistencia al recargar, aislamiento entre cuentas y compilación de producción. [Registro de pruebas del 9 de diciembre](avance-frontend-2026-12-09.md).
- [ ] Completar dos pruebas manuales: provocar un fallo de guardado y comprobar que se conservan los campos. Hacer doble clic en Guardar y comprobar en Red que sale una sola petición.

## Trabajo que ya podemos empezar

1. **Ejercicio con IA**
   - [ ] Pedir indicaciones, llamar a `POST /api/ia/ejercicios` y abrir la propuesta en el formulario de ejercicio existente.
   - [ ] Probar edición y guardado, persistencia al recargar y cancelación sin crear una tarjeta. Mostrar carga y errores, evitar envíos dobles y mantener disponible la creación manual.
2. **Entrenamiento con IA**
   - [ ] Conectar `POST /api/ia/entrenamientos`. Elegir fecha, editar, quitar, sustituir, añadir desde biblioteca y reordenar ejercicios. Recalcular la duración total.
   - [ ] Verificar que cambiar la sesión conserva los originales de biblioteca y que un ejercicio generado solo se añade a la biblioteca mediante una acción explícita.
3. **Envío por correo**
   - [ ] Añadir la acción a la pantalla de entrenamiento. Confirmar el destinatario y enviar la fecha y el contenido actual a `POST /api/correo/entrenamientos`, tanto para sesiones manuales como generadas.
   - [ ] Mostrar aceptación, errores y límite de intentos. Evitar envíos dobles y comprobar que compartir una sesión conserva su estado de guardado.

Para probar estos tres flujos, usar el backend de `guille-ia` con sesión y CSRF. Groq y Brevo se configuran en Spring Boot. Consultar los [contratos de Guillermo](https://github.com/guillermocastejon922/proyecto-entrenador-voley/tree/guille-ia/documentacion).

## Trabajo con dependencias del backend

- [ ] **CRUD de entrenamientos.** Coordinar con Guille e Iván los endpoints y la persistencia. Conectar crear, listar, consultar, editar y borrar. Verificar los resultados al recargar y conservar el borrador si falla el guardado.
- [ ] **Archivos JSON.** En cuanto Guille e Iván pasen el contrato definitivo, conectar importación con confirmación, errores y actualización de la biblioteca. Probar un archivo válido, uno inválido y la exportación seguida de reimportación.

## Cierre para la entrega

- [ ] Revisar móvil, teclado, carga, errores y confirmaciones. Compilar y repetir los flujos desde React contra el backend integrado.
- [ ] Subir cada bloque probado a `josele` y dejar constancia de qué se comprobó para la revisión con el equipo.
- [ ] Con el equipo, validar la rama de integración y el arranque limpio. Preparar evidencias de la demo, nuestra parte de la documentación y la defensa, incluida la diapositiva sobre el uso de agentes de IA.
