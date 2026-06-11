package logica;

import entidades.PeriodoAcademico;
import datos.DALPeriodoAcademico;
import excepciones.DatosNoValidosException;

public class BLLPeriodoAcademico {
    
    public static void ingresarPeriodoAcademico(PeriodoAcademico periodoAcad) throws DatosNoValidosException {

        // Validacion de formato
        if (periodoAcad.getAnio() < 1831 || periodoAcad.getAnio() > 2026) {
            throw new DatosNoValidosException("El año del período debe estar entre 1831 y 2026.");
        }
        
        if (periodoAcad.getSemestre() < 0 || periodoAcad.getSemestre() > 2) {
            throw new DatosNoValidosException("El semestre del período debe ser 0 (Nivelación), 1 o 2.");
        }
        
        // Creamos el código del período en base al año y el semestre (AAAA-S)
        periodoAcad.setCodigo();
        
        // Validamos si ya existe el estudiante para evitar la duplicidad
        PeriodoAcademico existente = buscarPeriodoAcademico(periodoAcad.getCodigo());
        if (existente != null) {
            throw new DatosNoValidosException("Ya existe un período académico registrado con el código: " + periodoAcad.getCodigo());
        }

        // Escribimos el Estudiante
        String respuestaDAL = DALPeriodoAcademico.escribirPeriodoAcademico(periodoAcad);

        if (!respuestaDAL.equals("Período Académico guardado correctamente")) {
            throw new DatosNoValidosException("Error en disco: " + respuestaDAL);
        }
    }

    public static PeriodoAcademico buscarPeriodoAcademico(String codigo) throws DatosNoValidosException{
        // Validación y existencia del código
        if (codigo == null || !codigo.trim().matches("^\\d{4}-[012]$")) {
            throw new DatosNoValidosException( "El código del periodo debe tener el formato AAAA-S (ejemplo: 2026-1).");
        }
        
        String[] partes = codigo.trim().split("-");
        int anio = Integer.parseInt(partes[0]);
        if (anio < 1831 || anio > 2026) {
            throw new DatosNoValidosException("El año del período debe estar entre 1831 y 2026.");
        }

        // Buscamos al período académico por su posición
        int posicion = DALPeriodoAcademico.buscarPosicion(codigo);
        if (posicion == -1){
            return null;
        }

        PeriodoAcademico encontrado = DALPeriodoAcademico.getPeriodoAcademico(posicion);

        // Validamos si hubo un error físico de lectura en el DAL
        if (encontrado == null) {
            throw new DatosNoValidosException("No se encontró la período en la posición indicada debido a un error de lectura en el disco.");
        }

        // Retornamos el objeto exitosamente
        return encontrado;
    }
    
    public static void actualizarPeriodo(PeriodoAcademico periodo) throws DatosNoValidosException {
        // Validación de formato
        if (periodo.getCodigo() == null || !periodo.getCodigo().trim().matches("^\\d{4}-[012]$")) {
            throw new DatosNoValidosException("El código del periodo debe tener el formato AAAA-S (ejemplo: 2026-1).");
        }
        
        String[] partes = periodo.getCodigo().trim().split("-");
        int anio = Integer.parseInt(partes[0]);
        if (anio < 1831 || anio > 2026) {
            throw new DatosNoValidosException("El año del período debe estar entre 1831 y 2026.");
        }

        // Validación de existencia
        int posicion = DALPeriodoAcademico.buscarPosicion(periodo.getCodigo());
        if (posicion == -1) {
            throw new DatosNoValidosException("No existe el período académico con código: " + periodo.getCodigo());
        }

        String respuesta = DALPeriodoAcademico.actualizarPeriodo(posicion, periodo);
        if (!respuesta.equals("Período Académico actualizado correctamente.")) {
            throw new DatosNoValidosException("Error en disco al actualizar: " + respuesta);
        }
    }

    public static void eliminarPeriodo(String codigo) throws DatosNoValidosException {

        if (codigo == null || !codigo.trim().matches("^\\d{4}-[012]$")) {
            throw new DatosNoValidosException("El código del periodo debe tener el formato AAAA-S.");
        }
        
        String[] partes = codigo.trim().split("-");
        int anio = Integer.parseInt(partes[0]);
        if (anio < 1831 || anio > 2026) {
            throw new DatosNoValidosException("El año del período debe estar entre 1831 y 2026.");
        }
        
        int posicion = DALPeriodoAcademico.buscarPosicion(codigo);
        if (posicion == -1) {
            throw new DatosNoValidosException("No existe el período académico con código: " + codigo);
        }

        String respuesta = DALPeriodoAcademico.eliminarPeriodo(posicion);
        if (!respuesta.equals("Período Académico actualizado correctamente.")) {
            throw new DatosNoValidosException("Error en disco al eliminar: " + respuesta);
        }
    }

}

