# PROYECTO FINAL DAII – Actualización de calendarios, fotografía, usuarios, KNN y pruebas

**Origen:** ZIP `DA_Proyecto_Final(1).zip` compartido por el grupo. Se preservaron los paquetes originales y los reportes previamente integrados.

## Importante antes de ejecutar

1. **Respaldo:** usa una copia del proyecto; no reemplaces el ZIP que compartió tu grupo.
2. **SQL Server:** abre SSMS en la base de datos **BD_RRHH**. Ejecuta primero `sql/01_foto_empleado.sql` y luego `sql/02_usuarios.sql`. Ambos scripts crean estructuras sin borrar registros existentes.
3. **Conexión:** se eliminó del archivo Java la contraseña SQL que estaba escrita en el proyecto original. Al iniciar se solicitará en una ventana la **contraseña de SQL Server**; solo se conserva en memoria mientras dure la ejecución. El usuario predeterminado de la conexión es `sa` y la ruta es `localhost:1433`, tal como venía en el proyecto. Si tu compañero usa otro SQL Server, puede configurar `RRHH_DB_USER`, `RRHH_DB_URL` y `RRHH_DB_PASSWORD` como variables de entorno, o propiedades `-DRRHH_DB_...` de JVM. Nunca enviar contraseñas en WhatsApp ni adjuntarlas al ZIP.
4. **Primer administrador:** confirma que existe un empleado en `dbo.Empleado` y anota su `IdEmpleado`. En NetBeans abre `UTIL/CrearAdminInicial.java` y usa `Run File` **una sola vez** para crear el primer usuario con contraseña de mínimo 12 caracteres. No se creó una contraseña por defecto. Después ejecuta el proyecto normalmente (F6): se abre `LoginDialogo` antes del menú. Si ya existe algún usuario, el alta inicial se bloquea.
5. **Usuarios secundarios:** el administrador puede ir a `KNN (académico) → Administrar usuarios`, registrar usuarios con `IdEmpleado` existente y perfil `ADMIN`, `GERENTE_RRHH` o `CONSULTA`.
6. **KNN:** ejecuta la aplicación con ADMIN o GERENTE_RRHH y abre `KNN (académico) → Entrenar / Consultar predicción`. Entrena **solo si hay al menos 4 contratos y 2 roles distintos**. Se crea `modelo_knn.csv` en el directorio de ejecución. Luego los usuarios CONSULTA pueden consultar predicciones pero no entrenar. Para probar en otra PC, deben entrenar allí o copiar con autorización el archivo del modelo generado (no contiene nombres ni IDs de empleados).

## Qué se cambió

### Punto 1 – Calendarios (terminado en código)

- `FrmCv.java`: botones de calendario en `txtIniLab`, `txtFinLab`, `txtIniAcad`, `txtFinAcad`.
- `FrmEmpleado.java`: selector en `txtFechNac`, con validación de fecha real/no futura.
- `UTIL/SelectorFecha.java`: reutiliza `UTIL/Calendario.java`, que ya existía en el proyecto. Retorna `yyyy-MM-dd`. Se conservan intactos los `.form` del diseñador de NetBeans: los nuevos botones se añaden al abrir la ventana durante la ejecución, por lo que **no aparecen en Design; sí al ejecutar**.

### Punto 2 – Foto (terminado en código; requiere script SQL)

- `sql/01_foto_empleado.sql` agrega `Empleado.Foto VARBINARY(MAX)` si no existe.
- `FrmEmpleado.java`: botones **Seleccionar foto** y **Quitar foto**, vista previa; admite JPG/PNG (hasta 2 MB).
- `EmpleadoDAO.guardarEmpleadoConFoto`: crea/actualiza empleado y foto dentro de **una transacción SQL** con PreparedStatement. Al seleccionar un registro en la tabla, recupera la foto guardada. Si no se selecciona otra foto, al actualizar se conserva la existente. La foto se borra solo si se pulsa **Quitar foto** y después **Grabar**.

### Punto 3 – Login/roles (versión integrada opcional para coordinar con el compañero)

- `sql/02_usuarios.sql`, `DAO/UsuarioDAO.java`, `UTIL/SeguridadClaves.java`, `UTIL/Sesion.java`, `UI/LoginDialogo.java`, `UI/FrmUsuarios.java`, `UTIL/CrearAdminInicial.java`.
- Login antes de abrir `MDI`; vinculación obligatoria con Empleado; hashes PBKDF2-SHA256 con sal (no contraseñas en texto plano); perfiles separados.
- No unir automáticamente esta modificación con la rama de tu compañero si él ya programó el punto 3: revisar ambos cambios y escoger una única implementación de login, sin duplicar tablas.

### Punto 5 – KNN (implementación educativa autónoma)

- `UTIL/ModeloKnn.java`: distancia euclidiana normalizada por rango, vecinos K más cercanos, votación y desempate determinista.
- `DAO/KnnDAO.java`: carga muestras **de contratos ya existentes**: total de habilidades del empleado (tabla `HabilEmpleado`), meses del contrato, número de contratos anteriores; etiqueta = `IdRol` de Contrato. No utiliza etnia, género, fecha de nacimiento, nombre o fotografía.
- `UTIL/ServicioKnn.java`: entrena, selecciona K impar entre 1 y 7 con validación dejando uno fuera (LOOCV), persiste y carga el modelo. Protege el entrenamiento con permisos también en el servicio, no solamente en el botón.
- `UI/FrmKnn.java`: pantalla de entrenamiento, métrica LOOCV y consulta para perfil hipotético; accesible desde menú `KNN (académico)`.
- **Alcance importante:** el ZIP del grupo no define la pregunta predictiva ni la rúbrica de KNN. Se implementó **predicción académica de categoría de rol** como interpretación razonable, no una predicción verificada contra el enunciado del profesor. El modelo es demostrativo y **no debe usarse para contratar, descartar, evaluar o promover personas**.

### Punto 4 – Pruebas

- `test/PruebasFuncionales.java` contiene **12 comprobaciones automáticas sin servidor** de hashing, roles, KNN, persistencia y fechas.
- `PRUEBAS_MANUALES.md` contiene las pruebas end-to-end que el grupo debe ejecutar con SQL Server real y capturas.
- Windows, tras `Clean and Build`: doble clic `EJECUTAR_PRUEBAS.bat` en la raíz, o desde terminal `javac -cp "build\\classes" -d "build\\test-classes" "test\\PruebasFuncionales.java"` y `java -cp "build\\classes;build\\test-classes" PruebasFuncionales`.

## Qué se comprobó al entregar este ZIP

- `ant clean jar`: **BUILD SUCCESSFUL** (compilación contra las bibliotecas del proyecto, Java fuente 8).
- Pruebas automáticas: **12/12 superadas**.
- No se pudo ejecutar la aplicación contra tu SQL Server ni probar los calendarios y las fotos desde una PC con NetBeans/Windows porque esa base de datos no está disponible en este entorno. Requiere ejecutar los scripts y realizar las pruebas de `PRUEBAS_MANUALES.md` antes de dar por validada la entrega final.

## Archivos de NetBeans preservados

`src`, `nbproject`, `build.xml`, `.form`, `drv`, `jdbc` y los reportes existentes. No elimines `*.form` ni cambies manualmente las secciones generadas de los formularios.
