package logica;

import entidades.Asignatura;
import datos.DALAsignatura;
import excepciones.DatosNoValidosException;
import java.util.*;

/**
 *
 *
 */
public class BLLAsignatura {

    public static void insertarAsignatura(Asignatura asig) throws DatosNoValidosException {

        // Validacion de formato
        if (asig.getCodigo() == null || !asig.getCodigo().trim().matches("^\\d{4}$")) {
            throw new DatosNoValidosException("El código de la asignatura debe tener exactamente 4 dígitos numéricos.");
        }

        if (asig.getNombre() == null || asig.getNombre().trim().length() < 3 || asig.getNombre().trim().length() >= 98) {
            throw new DatosNoValidosException("El nombre de la asignatura es muy corto, muy largo o inválido.");
        }

        if (asig.getCiclo() <= 0 || asig.getCiclo() > 14) {
            throw new DatosNoValidosException("El ciclo de la asignatura está fuera del rango permitido o es inválido.");
        }

        if (asig.getVacantes() < 10 || asig.getVacantes() > 60) {
            throw new DatosNoValidosException("El número de vacantes no es el suficiente o sobrepasa el límite permitido.");
        }
        
        if (asig.getCreditos() < 1 || asig.getCreditos() > 5){
            throw new DatosNoValidosException("El número de créditos debe estar entre 1 y 5");
        }

        // Validamos si ya existe la asignatura para evitar la duplicidad
        Asignatura existente = buscarAsignatura(asig.getCodigo());
        if (existente != null) {
            throw new DatosNoValidosException("Ya existe una asignatura registrada con el código: " + asig.getCodigo());
        }

        // Escribimos la Asignatura
        String respuestaDAL = DALAsignatura.escribirAsignatura(asig);

        if (!respuestaDAL.equals("Asignatura guardada correctamente")) {
            throw new DatosNoValidosException("Error en disco: " + respuestaDAL);
        }
    }

    public static Asignatura buscarAsignatura (String codigo) throws DatosNoValidosException{
        // Validación y existencia del código
        if (codigo == null || !codigo.trim().matches("^\\d{4}$")) {
            throw new DatosNoValidosException("El código de la asignatura debe tener exactamente 4 dígitos numéricos.");
        }

        // Buscamos la asignatura por su posición
        int posicion = DALAsignatura.buscarPosicion(codigo);
        if (posicion == -1){
            return null;
        }
        
        Asignatura encontrada = DALAsignatura.getAsignatura(posicion);
    
        // Validamos si hubo un error físico de lectura en el DAL
        if (encontrada == null) {
            throw new DatosNoValidosException("No se encontró la asignatura en la posición indicada debido a un error de lectura en el disco.");
        }

        // Retornamos el objeto exitosamente
        return encontrada;
    }

    public static void actualizarAsignatura(Asignatura asig) throws DatosNoValidosException {
        // Validación de formato
        if (asig.getCodigo() == null || !asig.getCodigo().trim().matches("^\\d{4}$")) {
            throw new DatosNoValidosException("El código de la asignatura debe tener exactamente 4 dígitos numéricos.");
        }

        if (asig.getNombre() == null || asig.getNombre().trim().length() < 3 || asig.getNombre().trim().length() >= 98) {
            throw new DatosNoValidosException("El nombre de la asignatura es muy corto o excede el límite permitido.");
        }

        if (asig.getCiclo() <= 0 || asig.getCiclo() > 14) {
            throw new DatosNoValidosException("El ciclo de la asignatura está fuera del rango permitido.");
        }

        if (asig.getVacantes() < 10 || asig.getVacantes() > 60) {
            throw new DatosNoValidosException("El número de vacantes está fuera del rango permitido o es inválido.");
        }
        
        if (asig.getCreditos() < 1 || asig.getCreditos() > 5){
            throw new DatosNoValidosException("El número de créditos debe estar entre 1 y 5");
        }

        // Validación de existencia
        int posicion = DALAsignatura.buscarPosicion(asig.getCodigo());
        if (posicion == -1) {
            throw new DatosNoValidosException("Error: La asignatura con código " + asig.getCodigo() + " no existe en el sistema.");
        }
        
        String respuestaDAL = DALAsignatura.actualizarAsignatura(posicion, asig);
        
        if (!respuestaDAL.equals("Asignatura actualizada correctamente.")) {
            throw new DatosNoValidosException("Error en disco al intentar actualizar: " + respuestaDAL);
        }
    }
    
    public static void eliminarAsignatura(String codigo) throws DatosNoValidosException {
        // Validación de formato
        if (codigo == null || !codigo.trim().matches("^\\d{4}$")) {
            throw new DatosNoValidosException("El código de asignatura debe tener exactamente 4 dígitos numéricos.");
        }

        // Validación de existencia
        int posicion = DALAsignatura.buscarPosicion(codigo);
        if (posicion == -1) {
            throw new DatosNoValidosException("Error: No se encontró ninguna asignatura con el código " + codigo + " para eliminar.");
        }

        String respuestaDAL = DALAsignatura.eliminarAsignatura(posicion);

        // Verificamos que el DAL haya hecho su trabajo
        if (!respuestaDAL.equals("Asignatura actualizada correctamente.")) {
            throw new DatosNoValidosException("Error en disco al intentar eliminar: " + respuestaDAL);
        }
    }
    
    public static ArrayList<Asignatura> listarAsignaturas(boolean soloActivas) throws DatosNoValidosException {
        // Pedimos todos los registros
        ArrayList<Asignatura> lista = DALAsignatura.getContenido();
        
        // Validamos si hay asignaturas en la lista
        if (lista.isEmpty()) {
            throw new DatosNoValidosException("No hay asignaturas registradas en el sistema.");
        }
        
        // Creamos una nueva lista vacía para guardar el resultado filtrado
        ArrayList<Asignatura> listaFiltrada = new ArrayList<>();
        
        // Filtramos según lo que el usuario pidió (true = activas, false = inactivas)
        for (Asignatura asig : lista) {
            if (asig.getEstado() == soloActivas) {
                listaFiltrada.add(asig);
            }
        }

        // Retornamos la lista
        return listaFiltrada;
    }
}
