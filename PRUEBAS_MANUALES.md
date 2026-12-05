# Registro de pruebas funcionales – BD_RRHH

**Preparación:** conectar SQL Server, aplicar sql/01 y contar con un usuario Administrador. Marcar REAL después de ejecutar cada prueba con capturas; **no se declara ninguna ejecutada aquí**.

| Nº | Módulo | Acción | Resultado esperado | Real / Evidencia |
|---|---|---|---|---|
| 01 | Inicio | Abrir aplicación sin iniciar sesión | Aparece login; menú no accesible | Pendiente |
| 02 | Login | Clave incorrecta | Rechaza entrada | Pendiente |
| 03 | Login | Usuario Administrador correcto | Abre MDI | Pendiente |
| 04 | Login | Usuario Empleado correcto | Abre MDI sin permiso de entrenar | Pendiente |
| 05 | Seguridad | Empleado intenta entrenar KNN | Botón deshabilitado y servicio deniega | Pendiente |
| 06 | Seguridad | Gerente RRHH entrena | Entrena si hay suficientes datos | Pendiente |
| 07 | Seguridad | Administrador crea usuario vinculado con IdEmpleado | Se inserta registro válido | Pendiente |
| 08 | Seguridad | Crear usuario para IdEmpleado inexistente | SQL rechaza por llave foránea | Pendiente |
| 09 | CV | Elegir fecha inicio laboral desde calendario | Campo fecha yyyy-MM-dd | Pendiente |
| 10 | CV | Elegir fecha fin laboral | Se muestra selección | Pendiente |
| 11 | CV | Elegir fecha inicio académica | Se muestra selección | Pendiente |
| 12 | CV | Elegir fecha fin académica | Se muestra selección | Pendiente |
| 13 | CV | Fin anterior a inicio | Validación bloquea registro | Pendiente |
| 14 | CV | Fecha fin vacía | Se permite cuando corresponda | Pendiente |
| 15 | CV | Guardar y volver a abrir CV | Fechas persisten desde SQL | Pendiente |
| 16 | Empleado | Elegir nacimiento por calendario | Fecha válida yyyy-MM-dd | Pendiente |
| 17 | Empleado | Elegir nacimiento futuro | Se muestra validación | Pendiente |
| 18 | Empleado | Seleccionar JPG menor a 2 MB | Vista previa correcta | Pendiente |
| 19 | Empleado | Guardar empleado nuevo con foto | Se crea empleado y foto en SQL | Pendiente |
| 20 | Empleado | Seleccionar empleado guardado | Se recupera foto | Pendiente |
| 21 | Empleado | Reemplazar foto y grabar | Muestra la foto nueva tras recargar | Pendiente |
| 22 | Empleado | Modificar datos sin cambiar foto | Conserva foto anterior | Pendiente |
| 23 | Empleado | Quitar foto y grabar | Foto NULL en SQL | Pendiente |
| 24 | Empleado | Archivo falso / más de 2 MB | Rechaza carga | Pendiente |
| 25 | Empleado | Guardar sin alterar resto de campos | Datos y relaciones preservados | Pendiente |
| 26 | KNN | Entrenar sin suficientes datos | Error informativo; no crea modelo | Pendiente |
| 27 | KNN | Entrenar con 4+ contratos de 2+ roles | Crea modelo_knn.csv y muestra exactitud LOOCV | Pendiente |
| 28 | KNN | Consultar habilidades=2 meses=12 previos=1 | Muestra categoría y votos | Pendiente |
| 29 | KNN | Consultar con número negativo | Validación rechaza | Pendiente |
| 30 | KNN | Reiniciar aplicación y consultar | Carga modelo guardado | Pendiente |
| 31 | Reportes | Cargo simple / filtros | Registros correctos | Pendiente |
| 32 | Reportes | Género simple / filtros | Registros correctos | Pendiente |
| 33 | Reportes | Etnia y Habilidad simple / filtros | Registros correctos | Pendiente |
| 34 | CRUD | Área / Empresa / Institución | Crear, editar, buscar y eliminar según reglas | Pendiente |
| 35 | CRUD | Empleado / Contrato / CV | CRUD y reglas de integridad | Pendiente |
| 36 | Documentación | Ejecutar prueba automática por BAT | PRUEBAS SUPERADAS: 17 | Pendiente |

## Evidencias recomendadas

- Capturas de pantallas antes/después, datos SQL de prueba sin información personal, y errores controlados.
- Registrar fecha de ejecución, responsable, resultado OK/ERROR y corrección aplicada.
- No incluir contraseñas ni fotos reales de empleados en evidencias compartidas.
