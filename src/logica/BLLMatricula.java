package logica;

import datos.*;
import entidades.*;
import excepciones.DatosNoValidosException;
import java.util.*;

import java.util.ArrayList;

public class BLLMatricula {

    public static void ingresarMatricula(String codigoEstudiante, String codigoPeriodo, ArrayList<String> codigosAsignaturas, String tipoMatricula) throws DatosNoValidosException {
        
        // ─── 1. VALIDAR Y OBTENER ESTUDIANTE ───
        Estudiante estudiante = BLLEstudiante.buscarEstudiante(codigoEstudiante);
        if (estudiante == null) {
            throw new DatosNoValidosException("No existe el estudiante con código: " + codigoEstudiante);
        }
        if (!estudiante.getEstado()) {
            throw new DatosNoValidosException("El estudiante está inactivo y no puede matricularse.");
        }

        // ─── 2. VALIDAR PERIODO ACTIVO ───
        PeriodoAcademico periodo = BLLPeriodoAcademico.buscarPeriodoAcademico(codigoPeriodo);
        if (periodo == null) {
            throw new DatosNoValidosException("No existe el periodo académico con código: " + codigoPeriodo);
        }
        if (!periodo.getEstado()) {
            throw new DatosNoValidosException("El periodo académico no está activo.");
        }
        
        // --- 3. VALIDAR TIPO DE MATRICULA ---
        tipoMatricula = tipoMatricula.trim().toUpperCase();
        if (tipoMatricula == null || (!tipoMatricula.equals("REGULAR") && !tipoMatricula.equals("EXCEPCIONAL"))) {
            throw new DatosNoValidosException( "El tipo de matrícula debe ser REGULAR o EXCEPCIONAL.");
        }

        // ─── 4. OBTENER DETALLES YA MATRICULADOS EN ESTE PERIODO ───
        // Necesitamos saber qué asignaturas ya tiene el estudiante en este periodo para poder validar duplicidad
        ArrayList<String> asignaturasYaMatriculadas = new ArrayList<>();
    
        ArrayList<Matricula> matriculasPrevias = DALMatricula.getMatriculasPorEstudiante(codigoEstudiante);
    
        for (Matricula m : matriculasPrevias) {
            if (m.getCodigoPeriodoAcad().equals(codigoPeriodo)) {
                ArrayList<DetalleMatricula> detalles = DALDetalleMatricula.getDetallesPorMatricula(m.getCodigoMatricula());
                for (DetalleMatricula d : detalles) {
                    asignaturasYaMatriculadas.add(d.getCodigoCurso().trim());
                }
            }
        }

        // ─── 5. VALIDAR CADA ASIGNATURA ───
        for (String codigoAsig : codigosAsignaturas) {

            // 5.1 Existencia de la asignatura
            Asignatura asig = BLLAsignatura.buscarAsignatura(codigoAsig);
            if (asig == null) {
                throw new DatosNoValidosException("No existe la asignatura con código: " + codigoAsig);
            }
            if (!asig.getEstado()) {
                throw new DatosNoValidosException("La asignatura " + asig.getNombre() + " está inactiva.");
            }

            // 5.2 Disponibilidad de vacantes
            if (asig.getVacantes() <= 0) {
                throw new DatosNoValidosException("La asignatura " + asig.getNombre() + " no tiene vacantes disponibles.");
            }

            // 5.3 Duplicidad en el mismo periodo
            if (asignaturasYaMatriculadas.contains(codigoAsig)) {
                throw new DatosNoValidosException("El estudiante ya está matriculado en la asignatura " + asig.getNombre() + " en este periodo.");
            }

            // 5.4 Validar número máximo de matrículas en la asignatura (máx 4)
            int vecesMatriculado = 0;
            for (Matricula m : matriculasPrevias) {
                ArrayList<DetalleMatricula> detalles = DALDetalleMatricula.getDetallesPorMatricula(m.getCodigoMatricula());
                for (DetalleMatricula d : detalles) {
                    if (d.getCodigoCurso().trim().equals(codigoAsig)) {
                        vecesMatriculado++;
                    }
                }
            }

            if (vecesMatriculado >= 4) { // Si excede 4 el estudiante pasa a inactivo
                estudiante.setEstado(false);
                DALEstudiante.actualizarEstudiante(DALEstudiante.buscarPosicion(codigoEstudiante), estudiante);
                throw new DatosNoValidosException("El estudiante ha excedido el número máximo de matrículas " + "en la asignatura " + asig.getNombre() 
                                                    + ". El estudiante ha sido marcado como inactivo.");
            }
        }
        
        // ─── 6. VALIDAR EL TOTAL DE CREDITOS CON EL TIPO DE MATRICULA ───
        int totalCreditos = 0;
        for (String codigoAsig : codigosAsignaturas) {
            Asignatura asig = BLLAsignatura.buscarAsignatura(codigoAsig);
            totalCreditos += asig.getCreditos();
        }
        
        int limiteCreditos = tipoMatricula.trim().equalsIgnoreCase("REGULAR") ? 22 : 27;

        if (totalCreditos > limiteCreditos) {
            throw new DatosNoValidosException("El total de créditos (" + totalCreditos + ") excede el límite " +
                "para matrícula " + tipoMatricula + " (" + limiteCreditos + " créditos).");
        }
        
        // ─── 7. REGISTRAR LA MATRÍCULA CABECERA ───
        String codigoMatricula = generarCodigoMatricula();
    
        Matricula nuevaMatricula = new Matricula(codigoMatricula, new GregorianCalendar(), // fecha actual automática
                                    codigoEstudiante,codigoPeriodo, tipoMatricula);
        nuevaMatricula.setTipoMatricula(tipoMatricula);
        nuevaMatricula.setEstado(true);
        String respuesta = DALMatricula.escribirMatricula(nuevaMatricula);
        
        if (!respuesta.equals("Matrícula guardada correctamente.")) {
            throw new DatosNoValidosException("Error al guardar la matrícula: " + respuesta);
        }

        // ─── 8. REGISTRAR CADA DETALLE Y ACTUALIZAR VACANTES ───
        for (String codigoAsig : codigosAsignaturas) {
        
            // Obtenemos cuántas veces se ha matriculado antes en esta asignatura
            int vecesMatriculado = 0;
            for (Matricula m : matriculasPrevias) {
                ArrayList<DetalleMatricula> detalles = DALDetalleMatricula.getDetallesPorMatricula(m.getCodigoMatricula());
                for (DetalleMatricula d : detalles) {
                    if (d.getCodigoCurso().trim().equals(codigoAsig)) {
                        vecesMatriculado++;
                    }
                }
            }

            // Registramos el detalle
            DetalleMatricula detalle = new DetalleMatricula(codigoMatricula,codigoAsig,
                vecesMatriculado + 1  // numMatricula = veces previas + 1
            );
            detalle.setEstado(true);
        
            String respuestaDetalle = DALDetalleMatricula.escribirDetalleMatricula(detalle);
            if (!respuestaDetalle.equals("Detalle Matrícula guardado correctamente.")) {
                throw new DatosNoValidosException(
                    "Error al guardar el detalle de matrícula: " + respuestaDetalle);
            }

            // Actualizamos vacantes de la asignatura (restamos 1)
            Asignatura asig = BLLAsignatura.buscarAsignatura(codigoAsig);
            asig.setVacantes(asig.getVacantes() - 1);
            int posAsig = DALAsignatura.buscarPosicion(codigoAsig);
            DALAsignatura.actualizarAsignatura(posAsig, asig);
        }
    }

    public static ArrayList<String[]> consultarMatriculasPorEstudiante(String codEstudiante) throws DatosNoValidosException {
    
        // Verificamos que el estudiante existe
        Estudiante estudiante = BLLEstudiante.buscarEstudiante(codEstudiante);
        if (estudiante == null) {
            throw new DatosNoValidosException("No existe el estudiante con código: " + codEstudiante);
        }
    
        // Obtenemos todas las matrículas cabecera del estudiante
        ArrayList<Matricula> matriculas = DALMatricula.getMatriculasPorEstudiante(codEstudiante);
    
        if (matriculas.isEmpty()) {
            throw new DatosNoValidosException("El estudiante no tiene matrículas registradas.");
        }
    
        ArrayList<String[]> resultado = new ArrayList<>();
    
        for (Matricula m : matriculas) {
            // Obtenemos el periodo de esta matrícula
            PeriodoAcademico periodo = BLLPeriodoAcademico.buscarPeriodoAcademico(m.getCodigoPeriodoAcad());
            
            // Obtenemos los detalles (asignaturas) de esta matrícula
            ArrayList<DetalleMatricula> detalles = DALDetalleMatricula.getDetallesPorMatricula(m.getCodigoMatricula());
            
            // Primer bucle: solo calcular el total
            int totalCreditos = 0;
            for (DetalleMatricula d : detalles) {
                Asignatura asig = BLLAsignatura.buscarAsignatura(d.getCodigoCurso());
                if (asig != null) {
                    totalCreditos += asig.getCreditos();
                }
            }

            // Segundo bucle: construir el resultado con el total ya calculado
            for (DetalleMatricula d : detalles) {
                Asignatura asig = BLLAsignatura.buscarAsignatura(d.getCodigoCurso());
                if (asig != null) {
                    resultado.add(new String[]{
                        periodo.getAnio() + "-" + periodo.getSemestre(),
                        asig.getNombre(),
                        String.valueOf(asig.getCreditos()),
                        String.valueOf(totalCreditos)
                    });
                }
            }
        }
        
        return resultado;
    }
    
    public static ArrayList<Estudiante> consultarEstudiantesPorAsignaturaYPeriodo(String codigoAsignatura, String codigoPeriodo)
        throws DatosNoValidosException {
    
        // Verificamos existencia de asignatura y período académico
        Asignatura asig = BLLAsignatura.buscarAsignatura(codigoAsignatura);
        if (asig == null) {
            throw new DatosNoValidosException("No existe la asignatura con código: " + codigoAsignatura);
        }
    
        PeriodoAcademico periodo = BLLPeriodoAcademico.buscarPeriodoAcademico(codigoPeriodo);
        if (periodo == null) {
            throw new DatosNoValidosException("No existe el período académico con código: " + codigoPeriodo);
        }
    
        // Matrículas del periodo
        ArrayList<Matricula> matriculasPeriodo = DALMatricula.getMatriculasPorPeriodo(codigoPeriodo);
    
        ArrayList<Estudiante> resultado = new ArrayList<>();
    
        for (Matricula m : matriculasPeriodo) {
            // Buscamos si esta matrícula incluye la asignatura pedida
            ArrayList<DetalleMatricula> detalles = DALDetalleMatricula.getDetallesPorMatricula(m.getCodigoMatricula());
        
            for (DetalleMatricula d : detalles) {
                if (d.getCodigoCurso().trim().equals(codigoAsignatura)) {
                    // Este estudiante sí está matriculado en esa asignatura
                    Estudiante est = BLLEstudiante.buscarEstudiante(m.getCodigoEstudiante());
                    if (est != null) {
                        resultado.add(est);
                    }
                    break; // Ya encontramos la asignatura en esta matrícula
                }
            }
        } 
    
        if (resultado.isEmpty()) {
            throw new DatosNoValidosException(
                "No hay estudiantes matriculados en esa asignatura para el periodo indicado.");
        }
    
        return resultado;
    }
    
    private static String generarCodigoMatricula() {
        int numRegistros = DALMatricula.getNumRegistros();
        // Genera códigos tipo "000001", "000002", etc.
        // Está basado en el formato de la orden de pago al matricularse.
        return String.format("%06d", numRegistros + 1);
    }
}
