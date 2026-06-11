package logica;

import entidades.Estudiante;
import datos.DALEstudiante;
import excepciones.DatosNoValidosException;
import java.util.*;

public class BLLEstudiante {

    public static void ingresarEstudiante(Estudiante estu) throws DatosNoValidosException {

        // Validacion de formato
        if (estu.getDni() == null || !estu.getDni().trim().matches("^\\d{8}$")) {
            throw new DatosNoValidosException("El DNI del estudiante debe tener exactamente 8 dígitos numéricos.");
        }

        if (estu.getCodigo() == null || !estu.getCodigo().trim().matches("^\\d{10}$")) {
            throw new DatosNoValidosException("El código del estudiante debe tener exactamente 10 dígitos numéricos.");
        }

        if (estu.getNombre() == null || estu.getNombre().trim().length() < 3 || estu.getNombre().trim().length() >= 30) {
            throw new DatosNoValidosException("El nombre del estudiante es muy corto, muy largo o inválido.");
        }

        if (estu.getApellido() == null || estu.getApellido().trim().length() < 3 || estu.getApellido().trim().length() >= 30) {
            throw new DatosNoValidosException("El apellido del estudiante es muy corto, muy largo o inválido.");
        }

        if (estu.getDireccion() == null || estu.getDireccion().trim().length() < 3 || estu.getDireccion().trim().length() >= 70) {
            throw new DatosNoValidosException("La dirección del estudiante es muy corto, muy largo o inválido.");
        }

        // Validamos si ya existe el estudiante para evitar la duplicidad
        Estudiante existente = buscarEstudiante(estu.getCodigo());
        if (existente != null) {
            throw new DatosNoValidosException("Ya existe un estudiante registrado con el código: " + estu.getCodigo());
        }

        // Escribimos el Estudiante
        String respuestaDAL = DALEstudiante.escribirEstudiante(estu);

        if (!respuestaDAL.equals("Estudiante guardado correctamente")) {
            throw new DatosNoValidosException("Error en disco: " + respuestaDAL);
        }
    }

    public static Estudiante buscarEstudiante (String codigo) throws DatosNoValidosException{
        // Validación y existencia del código
        if (codigo == null || !codigo.trim().matches("^\\d{10}$")) {
            throw new DatosNoValidosException("El código del estudiante debe tener exactamente 10 dígitos numéricos.");
        }

        // Buscamos al estudiante por su posición
        int posicion = DALEstudiante.buscarPosicion(codigo);
        if (posicion == -1){
            return null;
        }

        Estudiante encontrado = DALEstudiante.getEstudiante(posicion);

        // Validamos si hubo un error físico de lectura en el DAL
        if (encontrado == null) {
            throw new DatosNoValidosException("No se encontró la asignatura en la posición indicada debido a un error de lectura en el disco.");
        }

        // Retornamos el objeto exitosamente
        return encontrado;
    }

    public static void actualizarEstudiante(Estudiante estu) throws DatosNoValidosException {
        // Validación de formato
        if (estu.getDni() == null || !estu.getDni().trim().matches("^\\d{8}$")) {
            throw new DatosNoValidosException("El DNI del estudiante debe tener exactamente 8 dígitos numéricos.");
        }

        if (estu.getCodigo() == null || !estu.getCodigo().trim().matches("^\\d{10}$")) {
            throw new DatosNoValidosException("El código del estudiante debe tener exactamente 10 dígitos numéricos.");
        }

        if (estu.getNombre() == null || estu.getNombre().trim().length() < 3 || estu.getNombre().trim().length() >= 30) {
            throw new DatosNoValidosException("El nombre del estudiante es muy corto, muy largo o inválido.");
        }

        if (estu.getApellido() == null || estu.getApellido().trim().length() < 3 || estu.getApellido().trim().length() >= 30) {
            throw new DatosNoValidosException("El apellido del estudiante es muy corto, muy largo o inválido.");
        }

        if (estu.getDireccion() == null || estu.getDireccion().trim().length() < 3 || estu.getDireccion().trim().length() >= 70) {
            throw new DatosNoValidosException("La dirección del estudiante es muy corto, muy largo o inválido.");
        }

        // Validación de existencia
        int posicion = DALEstudiante.buscarPosicion(estu.getCodigo());
        if (posicion == -1) {
            throw new DatosNoValidosException("Error: El estudiante con código " + estu.getCodigo() + " no existe en el sistema.");
        }

        String respuestaDAL = DALEstudiante.actualizarEstudiante(posicion, estu);

        if (!respuestaDAL.equals("Estudiante actualizado correctamente.")) {
            throw new DatosNoValidosException("Error en disco al intentar actualizar: " + respuestaDAL);
        }
    }

    public static void eliminarEstudiante(String codigo) throws DatosNoValidosException {
        // Validación de formato
        if (codigo == null || !codigo.trim().matches("^\\d{10}$")) {
            throw new DatosNoValidosException("El código de estudiante debe tener exactamente 10 dígitos numéricos.");
        }

        // Validación de existencia
        int posicion = DALEstudiante.buscarPosicion(codigo);
        if (posicion == -1) {
            throw new DatosNoValidosException("Error: No se encontró ningún estudiante con el código " + codigo + " para inhabilitar.");
        }

        String respuestaDAL = DALEstudiante.eliminarEstudiante(posicion);

        // Verificamos que el DAL haya hecho su trabajo
        if (!respuestaDAL.equals("Estudiante actualizado correctamente.")) {
            throw new DatosNoValidosException("Error en disco al intentar eliminar: " + respuestaDAL);
        }
    }

    public static ArrayList<Estudiante> listarEstudiantes(boolean soloActivas) throws DatosNoValidosException {
        // Pedimos todos los registros
        ArrayList<Estudiante> lista = DALEstudiante.getContenido();

        // Validamos si hay estudiantes en la lista
        if (lista.isEmpty()) {
            throw new DatosNoValidosException("No hay estudiantes registrados en el sistema.");
        }

        // Creamos una nueva lista vacía para guardar el resultado filtrado
        ArrayList<Estudiante> listaFiltrada = new ArrayList<>();

        // Filtramos según lo que el usuario pidió (true = activas, false = inactivas)
        for (Estudiante estu : lista) {
            if (estu.getEstado() == soloActivas) {
                listaFiltrada.add(estu);
            }
        }

        // Retornamos la lista
        return listaFiltrada;
    }
}
