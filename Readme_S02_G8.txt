Aplicación: Sistema de Matrícula Universitaria 
Lenguaje: Java (NetBeans)  

---------------------------------------------------------------------------------  
1. DESCRIPCIÓN GENERAL  
--------------------------------------------------------------------------------- 
Esta aplicación es un sistema de escritorio desarrollado en Java que simula un proceso de matrícula universitaria.

El sistema permite:
- Registrar estudiantes, asignaturas y periodos académicos.
- Procesar matrículas universitarias.
- Consultar información y listar registros almacenados en los archivos.
- Eliminar o inhabilitar registros por código.

La información se guarda en archivos binarios (Estudiante.dat, Asignatura.dat, PeriodoAcademico.dat, Matricula.dat y DetalleMatricula.dat). Para ello, utiliza flujos de acceso directo (RandomAccessFile) con codificación de bytes exacta (ISO-8859-1) y registros de longitud fija.

---------------------------------------------------------------------------------  
2. ESTRUCTURA DEL PROYECTO 
--------------------------------------------------------------------------------- 
El proyecto está organizado en paquetes:

- entidades: clases Persona, Estudiante, Asignatura, PeriodoAcademico, Matricula y DetalleMatricula. Cada uno con sus atributos y métodos.

- datos: clases DALEstudiante, DALAsignatura, DALPeriodoAcademico, DALMatricula y DALDetalleMatricula (para el manejo de los archivos binarios de acceso aleatorio utilizando arreglos de bytes, codificación ISO-8859-1 y registros de longitud fija).

	Algunas de las funciones principales:
	+ abrirArchivo(): inicializa el flujo de lectura y escritura del archivo.
	+ writeString() / readString(): lee y escribe cadenas limitando la cantidad de bytes.
	+ setAsignatura() / setEstudiante(): escribe o sobrescribe un registro en una posición específica.
	+ getAsignatura() / getEstudiante(): recupera un registro específico dada su posición.
	+ escribirAsignatura() / escribirEstudiante(): calcula la posición final y añade un nuevo registro.
	+ getContenido(): recupera todos los registros almacenados en el archivo.
	+ actualizarAsignatura() / actualizarEstudiante(): modifica un registro existente dada su posición.
	+ eliminarAsignatura() / eliminarEstudiante(): cambia el estado del registro a inactivo.
	+ buscarPosicion(): localiza el número de registro en el archivo según su código.

- logica: clases BLLEstudiante, BLLAsignatura, BLLPeriodoAcademico y BLLMatricula (implementación de las validaciones).

	Algunas de las funciones principales:
	+ insertarAsignatura() / ingresarEstudiante(): valida formatos, longitudes y duplicados antes de guardar.
	+ buscarEstudiante() / buscarPeriodoAcademico(): verifica la existencia y longitud de un código.
	+ actualizarAsignatura() / actualizarEstudiante(): valida los campos modificados antes de actualizar en disco.
	+ eliminarAsignatura() / eliminarEstudiante(): gestiona la inhabilitación lógica del registro.
	+ listarAsignaturas() / listarEstudiantes(): filtra y retorna colecciones de registros activos o inactivos.
	+ ingresarMatricula(): procesa la inscripción de asignaturas validando vacantes, créditos máximos y repeticiones.

- excepciones: clase DatosNoValidosException (se encarga de capturar y lanzar los errores controlados de formato o reglas de negocio de la capa lógica).

- presentacion: interfaces gráficas (formularios del sistema desarrollados con componentes Swing).

	Incluye los formularios principales:

	- Ventana Principal (FrmPrincipal):
		+ Muestra el menú general del sistema mediante un contenedor de pantallas internas.
		+ Contiene botones para abrir los distintos apartados de registro, matrícula, consultas y modificaciones.

	- Registro de Entidades (IfrmEstudiantes, IfrmAsignatura, IfrmPerAc):
		+ Permiten ingresar los datos de alumnos, asignaturas y periodos académicos.
		+ Botón "Registrar": envía los campos ingresados.
		+ Botón "Salir": cierra el formulario.

	- Matrícula (IfrmMatricula):
		+ Permite registrar la inscripción de un alumno seleccionando asignaturas y el tipo de matrícula.
		+ Botón "Registrar": procesa las inscripciones aplicando los límites de créditos y vacantes.
		+ Botón "Salir": cierra la ventana.

	- Modificar Registro (IfrmModRegistro, IfrmActualizarEst, IfrmActualizarAs, IfrmInhabilitarEst, IfrmInhabilitarAs):
		+ Permiten realizar búsquedas por código para actualizar datos o inhabilitar registros.
		+ Botón "Confirmar": aplica los cambios en el archivo.
		+ Botón "Salir": cierra la ventana.

	- Consultar Información (IfrmCoInformacion, IfrmEstActivos, IfrmEstInactivos, IfrmAsActivos, IfrmAsInactivos, IfrmLisPerAcademico, IfrmListarEstudiante):
		+ Muestran tablas con los listados completos de registros filtrados por su estado activo o inactivo.
		+ Botón "Buscar": realiza la consulta según los criterios seleccionados.
		+ Botón "Salir": cierra la ventana.

---------------------------------------------------------------------------------  
3. FUNCIONAMIENTO 
--------------------------------------------------------------------------------- 
- Registro: comprueba los formatos y la duplicidad en la capa lógica. Luego guarda los datos utilizando lectura y escritura de bytes, estructurando los archivos .dat con las siguientes longitudes exactas por registro:
	+ Estudiante.dat: 149 bytes.
	+ Asignatura.dat: 115 bytes.
	+ PeriodoAcademico.dat: 15 bytes.
	+ DetalleMatricula.dat: 15 bytes.
	+ Matricula.dat: 42 bytes.

- Matrícula: verifica que el alumno y el periodo estén activos, controla las vacantes, el límite de créditos y de repeticiones por asignatura.

- Consultas: lee el contenido de los archivos binarios para filtrar y mostrar la información guardada dentro de las tablas de la interfaz.

- Modificación y eliminación: localiza la posición del registro por su código para actualizar sus campos o cambiar su estado sin borrarlo del archivo.  






































