/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;
import entidades.*;
import javax.swing.*;
import java.util.*;
import java.io.*;
/**
 *
 *
 */
public class DALEstudiante {
    private static RandomAccessFile flujo;
    private final static int TAMREG = 149;
    private static int numRegistros;
    private final static String N_ARCHIVO = "Estudiante.dat";
    
    private static String abrirArchivo(){
        try {
            flujo = new RandomAccessFile(N_ARCHIVO,"rw");
            numRegistros = (int)Math.ceil((double)flujo.length()/(double)TAMREG); //Math.ceil me sirve para redondear hacia arriba
        } catch (IOException ex) {
            return "Problema al crear el flujo "  + ex.getMessage();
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
    
    public static String setEstudiante (int posicion, Estudiante estudiante){ //posicion es el número de registro
        String mensaje = "";
        String errorApertura = abrirArchivo();
        if (errorApertura != null){
            return errorApertura;
        }
        try{

            flujo.seek(posicion*TAMREG);
            //Padding
            writeString(flujo, estudiante.getDni(),8); // el tamaño siempre es 8 chars → 8 bytes
            writeString(flujo, estudiante.getCodigo(),10); // el tamaño siempre es 10 chars → 10 bytes
            writeString(flujo, estudiante.getNombre(),30); // el tamaño siempre es 30 chars → 30 bytes
            writeString(flujo, estudiante.getApellido(),30); // el tamaño siempre es 30 chars → 30 bytes
            writeString(flujo, estudiante.getDireccion(),70); // el tamaño siempre es 70 chars → 70 bytes
            flujo.writeBoolean(estudiante.getEstado()); // 1 byte
            mensaje = "Estudiante guardado correctamente";

        } catch (IOException ex){
            mensaje = "Error físico al registrar el estudiante (E/S) : " + ex.getMessage();
           
        } finally {
            try{
                if (flujo != null)
                    flujo.close();
            } catch(IOException ex){
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return mensaje;
    }
    
    public static Estudiante getEstudiante (int pos){
        Estudiante estudiante = null;
        try{
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }
            flujo.seek(pos*TAMREG);
            
            String dni = readString(flujo, 8);
            String codigo = readString(flujo, 10);
            String nombre = readString(flujo, 30);
            String apellido = readString(flujo, 30);
            String direccion = readString(flujo, 70);
            boolean estado = flujo.readBoolean();
            
            estudiante = new Estudiante (dni, nombre, apellido, direccion, codigo);
            estudiante.setEstado(estado);
            
        } catch (IOException ex ) {
            System.out.println("Error físico al conseguir el estudiante (E/S): " + ex.getMessage());
        } finally {
            // Cerramos el flujo
            try{
                if (flujo != null)
                    flujo.close();
            } catch(IOException ex){
               System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage()) ;
            }
        }
        return estudiante;
    }
    
    public static String escribirEstudiante (Estudiante estudiante) {
        // Empleamos el método getNumRegistros que nos ayudará a optimizar el proceso obteniendo de él la posición final
        int posicionNueva = getNumRegistros();
        // Si devuelve -1, es porque hubo algún error al abrir/leer el archivo
        if (posicionNueva == -1) {
            return "Error al intentar leer el archivo para calcular la posición del nuevo estudiante.";
        }

        // Delegamos toda la lógica de escritura al método que ya tenemos construido
        // posicionNueva equivale exactamente al final del archivo.

        String mensaje = setEstudiante(posicionNueva, estudiante);

        // Retornamos el resultado
        return mensaje;
    }
    
    public static ArrayList <Estudiante> getContenido(){
        ArrayList <Estudiante> lista = new ArrayList<>();
        
        try{
            String errorApertura = abrirArchivo();// Abrimos el archivo para actualizar el numero de registros
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return lista;
            }
            for (int i = 0; i < numRegistros; i++){
                flujo.seek(i*TAMREG);
                
                String dni = readString(flujo, 8);
                String codigo = readString(flujo, 10);
                String nombre = readString(flujo, 30);
                String apellido = readString(flujo, 30);
                String direccion = readString(flujo, 70);
                boolean estado = flujo.readBoolean();
                
                Estudiante estudiante = new Estudiante (dni, nombre, apellido, direccion, codigo);
                estudiante.setEstado(estado);
                lista.add(estudiante); 
            } 
        }
         catch(IOException ex) {
            System.out.println("Error físico al conseguir los estudiantes (E/S): " + ex.getMessage());
        } finally{
            try{
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
               System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage()) ;
            }
        }
        return lista;
    }

    public static String actualizarEstudiante(int posicion, Estudiante estuModificada) {
        String mensaje;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                return errorApertura;
            }

            // Nos posicionamos en el registro existente
            flujo.seek(posicion * TAMREG);

            // Sobrescribimos todos los datos en el orden estricto
            writeString(flujo, estuModificada.getDni(),8);
            writeString(flujo, estuModificada.getCodigo(),10);
            writeString(flujo, estuModificada.getNombre(),30);
            writeString(flujo, estuModificada.getApellido(),30);
            writeString(flujo, estuModificada.getDireccion(),70);
            flujo.writeBoolean(estuModificada.getEstado());
            mensaje = "Estudiante actualizado correctamente.";

        } catch (IOException ex) {
            return "Error físico al actualizar el estudiante (E/S): " + ex.getMessage();
        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                // Si el cierre falla, solo lo imprimimos por consola para el desarrollador.
                // No interrumpimos el mensaje principal que se enviará al usuario.
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return mensaje;
    }

    public static String eliminarEstudiante(int posicion) {
        try {
            // Primero, obtenemos al estudiante completo de esa posición
            Estudiante estuAEliminar = getEstudiante(posicion);

            if (estuAEliminar == null) {
                return "Error: No se pudo leer el estudiante para eliminarlo.";
            }

            // Cambiamos su estado a inactivo (false)
            estuAEliminar.setEstado(false);

            // Reutilizamos el método de actualizar para sobrescribir el registro completo
            return actualizarEstudiante(posicion, estuAEliminar);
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
    
    public static int buscarPosicion (String codigo){
        try {
            // Validamos y abrimos el archivo, actualizando numRegistros
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return -1; // Retornamos -1 si hay error de apertura
            }

            // Recorremos los registros
            for (int i = 0; i < numRegistros; i++) {

                flujo.seek(i * TAMREG + 8); // Sumamos +8 que es el tamaño fijo de bytes que ocupa Dni
                String codigoLeido = readString(flujo,10);

                // Comparamos. Si es igual, encontramos la posición y cortamos la búsqueda
                if (codigoLeido.equals(codigo)) {
                    return i;
                }
                // Si no es igual, el bucle 'for' avanza a la siguiente iteración (i+1),
                // el seek() recalculará el salto y pasará al siguiente registro, así sucesivamente.
            }

        } catch (IOException ex) {
            System.out.println("Error físico al buscar posición: " + ex.getMessage());
        } finally {
            // Cerramos el flujo
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }

        // Si el bucle termina y nunca entró al 'if', significa que el Estudiante no existe.
        return -1;
    }
}
