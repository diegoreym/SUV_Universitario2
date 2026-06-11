/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;
import java.io.*;
import java.util.*;
import entidades.*;

/**
 *
 *
 */
public class DALMatricula {
    private static RandomAccessFile flujo;
    private final static int TAMREG = 42;
    private static int numRegistros;
    private final static String N_ARCHIVO = "Matricula.dat";

    public static String abrirArchivo() {
        try {
            flujo = new RandomAccessFile(N_ARCHIVO, "rw");
            numRegistros = (int) Math.ceil((double) flujo.length() / (double) TAMREG);
        } catch (IOException ex) {
            return "Problema al crear el flujo " + ex.getMessage();
        }
        // Retornamos null si no hubo ningún error
        return null;
    }
    
    private static void writeString(RandomAccessFile raf, String s, int longFija) throws IOException {
        byte[] bytes = new byte[longFija];
        byte[] src = s.getBytes("ISO-8859-1"); // 1 byte por carácter siempre
        int len = Math.min(src.length, longFija);
        System.arraycopy(src, 0, bytes, 0, len);
        raf.write(bytes);
    }

    private static String readString(RandomAccessFile raf, int longFija) throws IOException {
        byte[] bytes = new byte[longFija];
        raf.readFully(bytes);
        return new String(bytes, "ISO-8859-1").trim();
    }

    public static String setMatricula(int posicion, Matricula matricula) { //posicion es el número de registro
        String mensaje = "";
        String errorApertura = abrirArchivo();
        if (errorApertura != null) {
            return errorApertura;
        }
        try {

            flujo.seek(posicion * TAMREG);
            //Padding
            writeString(flujo, matricula.getCodigoMatricula(), 6); // el tamaño siempre es 6 chars → 6 bytes
            flujo.writeLong(matricula.getFecha().getTimeInMillis()); // Convierte la fecha y hora en único entero largo → 8 bytes
            writeString(flujo, matricula.getCodigoEstudiante(),10); // el tamaño siempre es 10 chars → 10 bytes
            writeString(flujo, matricula.getCodigoPeriodoAcad(),6); // el tamaño siempre es 6 chars → 6 bytes
            writeString(flujo, matricula.getTipoMatricula().toUpperCase(),11); // el tamaño siempre es 11 chars → 11 bytes
            flujo.writeBoolean(matricula.getEstado()); // 1 byte

            mensaje = "Matrícula guardada correctamente.";

        } catch (IOException ex) {
            mensaje = "Error físico al registrar la matrícula (E/S) : " + ex.getMessage();

        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return mensaje;
    }
    
    public static Matricula getMatricula(int pos) {
        Matricula matricula = null;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }

            flujo.seek(pos * TAMREG);

            String codigo = readString(flujo, 6);
            long fechaMillis = flujo.readLong();
            String codEstudiante = readString(flujo, 10);
            String codPeriodo = readString(flujo, 6);
            String tipoMatricula = readString(flujo, 11);
            boolean estado = flujo.readBoolean();

            GregorianCalendar fecha = new GregorianCalendar();
            fecha.setTimeInMillis(fechaMillis);

            matricula = new Matricula(codigo, fecha, codEstudiante, codPeriodo, tipoMatricula);
            matricula.setEstado(estado);

        } catch (IOException ex) {
            System.out.println("Error físico al leer la matrícula (E/S): "
                    + ex.getMessage());
        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return matricula;
    }
    
    public static ArrayList<Matricula> getMatriculasPorEstudiante (String codEstudiante){
        ArrayList<Matricula> lista = new ArrayList<>();
        
        try{
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }
            
            for (int i = 0; i < numRegistros; i++){
            
                flujo.seek(i*TAMREG);
            
                // Leemos todos los campos en el orden estricto de escritura
                String codigoMatricula = readString(flujo, 6);
                long fechaMillis = flujo.readLong();
                String codigoEstudiante = readString(flujo, 10);
                String codigoPeriodoAcad = readString(flujo, 6);
                String tipoMatricula = readString(flujo, 11);
                boolean estado = flujo.readBoolean();
            
            // Filtramos solo las matriculas del estudiante pedido
                if (codigoEstudiante.equals(codEstudiante)) {
                    GregorianCalendar fecha = new GregorianCalendar();
                    fecha.setTimeInMillis(fechaMillis);
                
                    Matricula m = new Matricula(codigoMatricula, fecha, codigoEstudiante, codigoPeriodoAcad, tipoMatricula);
                    m.setEstado(estado);
                    lista.add(m);
                }
            }
        } catch (IOException ex ) {
            System.out.println("Error físico al conseguir las matrículas por estudiante(E/S): " + ex.getMessage());
        } finally {
            // Cerramos el flujo
            try{
                if (flujo != null)
                    flujo.close();
            } catch(IOException ex){
               System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage()) ;
            }
        }
        return lista;
    }

    public static ArrayList<Matricula> getMatriculasPorPeriodo (String codPeriodo){
        ArrayList<Matricula> lista = new ArrayList<>();
        
        try{
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }
            
            for (int i = 0; i < numRegistros; i++){
            
                flujo.seek(i*TAMREG);
            
                // Leemos todos los campos en el orden estricto de escritura
                String codigoMatricula = readString(flujo, 6);
                long fechaMillis = flujo.readLong();
                String codigoEstudiante = readString(flujo, 10);
                String codigoPeriodoAcad = readString(flujo, 6);
                String tipoMatricula = readString(flujo, 11);
                boolean estado = flujo.readBoolean();
            
            // Filtramos solo las matriculas del periodo pedido
                if (codigoPeriodoAcad.equals(codPeriodo)) {
                    GregorianCalendar fecha = new GregorianCalendar();
                    fecha.setTimeInMillis(fechaMillis);
                
                    Matricula m = new Matricula(codigoMatricula, fecha, codigoEstudiante, codigoPeriodoAcad, tipoMatricula);
                    m.setEstado(estado);
                    lista.add(m);
                }
            }
        } catch (IOException ex ) {
            System.out.println("Error físico al conseguir las matrículas por periodo (E/S): " + ex.getMessage());
        } finally {
            // Cerramos el flujo
            try{
                if (flujo != null)
                    flujo.close();
            } catch(IOException ex){
               System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage()) ;
            }
        }
        return lista;
    }
    
    public static String escribirMatricula(Matricula matricula) {
        // Empleamos el método getNumRegistros que nos ayudará a optimizar el proceso obteniendo de él la posición final
        int posicionNueva = getNumRegistros();
        // Si devuelve -1, es porque hubo algún error al abrir/leer el archivo
        if (posicionNueva == -1) {
            return "Error al intentar leer el archivo para calcular la posición de la nueva matrícula.";
        }

        // Delegamos toda la lógica de escritura al método que ya tenemos construido
        // posicionNueva equivale exactamente al final del archivo.

        String mensaje = setMatricula(posicionNueva, matricula);

        // Retornamos el resultado
        return mensaje;
    }

    public static ArrayList<Matricula> getContenido(){
        ArrayList<Matricula> lista = new ArrayList<>();

        try {
            String errorApertura = abrirArchivo(); // Abrimos el archivo para actualizar el numero de registros
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return lista;
            }
            for (int i = 0; i < numRegistros; i++) {
                flujo.seek(i*TAMREG);

                String codigoMatricula = readString(flujo, 6);
                long ms = flujo.readLong(); //lemos los milisegundos (long)
                GregorianCalendar fecha = new GregorianCalendar();
                fecha.setTimeInMillis(ms); //reconstruimos la fecha
                String codigoEstudiante = readString(flujo, 10);
                String codigoPeriodoAcad = readString(flujo, 6);
                String tipoMatricula = readString(flujo, 11);
                boolean estado = flujo.readBoolean();

                Matricula matricula = new Matricula(codigoMatricula,fecha,codigoEstudiante,codigoPeriodoAcad, tipoMatricula);
                matricula.setEstado(estado);
                lista.add(matricula);
            }
        } catch (IOException ex) {
            System.out.println("Error físico al conseguir las matrículas (E/S): " + ex.getMessage());
        }   finally {
            try {
                if (flujo != null)
                    flujo.close();
            }  catch (IOException ex) {
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage()) ;
            }
        }
        return lista;
    }
    
    public static String actualizarMatricula(int posicion, Matricula matricula) {
        String mensaje;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                return errorApertura;
            }

            flujo.seek(posicion * TAMREG);

            writeString(flujo, matricula.getCodigoMatricula(), 6);
            flujo.writeLong(matricula.getFecha().getTimeInMillis());
            writeString(flujo, matricula.getCodigoEstudiante(),10);
            writeString(flujo, matricula.getCodigoPeriodoAcad(),6);
            writeString(flujo, matricula.getTipoMatricula().toUpperCase(),11);
            flujo.writeBoolean(matricula.getEstado());

            mensaje = "Matrícula actualizada correctamente.";

        } catch (IOException ex) {
            mensaje = "Error físico al actualizar la matrícula (E/S): " + ex.getMessage();
        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return mensaje;
    }

    public static String eliminarMatricula(int posicion) {
        try {
            // Primero, obtenemos la matrícula completa de esa posición
            Matricula matriculaAEliminar = getMatricula(posicion);
            
            if (matriculaAEliminar == null) {
                return "Error: No se pudo leer la matrícula para eliminarla.";
            }
            // Cambiamos su estado a inactivo (false)
            matriculaAEliminar.setEstado(false);
            
            // Reutilizamos el método de actualizar para sobrescribir el registro completo
            return actualizarMatricula(posicion, matriculaAEliminar);
        } catch (Exception ex) {
            return "Error inesperado al eliminar: " + ex.getMessage();
        }
    }

    public static int getNumRegistros() {
        int numeroRegistros = -1;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura == null) {
                // Si no hubo error al abrir, capturamos el número de registros
                numeroRegistros = numRegistros;
            } else {
                System.out.println(errorApertura);
            }
        } catch (Exception ex) {
            System.out.println("Error físico de E/S:" + ex.getMessage());
        } finally {
            try {
                if (flujo != null) {
                    flujo.close();
                }
            } catch (IOException ex) {
                System.out.println("Advertencia: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return numeroRegistros;
    }
}
