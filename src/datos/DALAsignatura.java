/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;
import entidades.*;
import java.util.*;
import java.io.*;
/**
 *
 *
 */
public class DALAsignatura {
    private static RandomAccessFile flujo;
    private final static int TAMREG = 115;
    private static int numRegistros;
    private final static String N_ARCHIVO = "Asignatura.dat";
    
    public static String abrirArchivo(){
        try{
            flujo = new RandomAccessFile(N_ARCHIVO,"rw"); // read and write
            numRegistros = (int)Math.ceil((double)flujo.length()/(double)TAMREG); //Math.ceil me sirve para redondear hacia arriba
        } catch (IOException ex){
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
    
    public static String setAsignatura (int posicion, Asignatura asignatura){ //posicion es el número de registro
        String mensaje = "";
        String errorApertura = abrirArchivo();
        if (errorApertura != null){
            return errorApertura;
        }
        try{

            flujo.seek(posicion*TAMREG);
                
            writeString(flujo, asignatura.getCodigo(), 4); // el tamaño siempre es 4 chars → 4 bytes
            writeString(flujo, asignatura.getNombre(), 98); // el tamaño siempre es 98 chars → 98 bytes
            flujo.writeInt(asignatura.getCiclo()); // 4 bytes
            flujo.writeInt(asignatura.getVacantes()); // 4 bytes
            flujo.writeInt(asignatura.getCreditos()); // 4 bytes
            flujo.writeBoolean(asignatura.getEstado()); // 1 byte
            mensaje = "Asignatura guardada correctamente";

        } catch (IOException ex){
            mensaje = "Error físico al registrar la asignatura (E/S) : " + ex.getMessage();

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

    public static Asignatura getAsignatura(int pos){
        Asignatura asignatura = null;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }
            flujo.seek(pos * TAMREG);

            String codigo = readString(flujo, 4);
            String nombre = readString(flujo, 98);
            int ciclo = flujo.readInt();
            int vacantes = flujo.readInt();
            int creditos = flujo.readInt();
            boolean estado = flujo.readBoolean();

            asignatura = new Asignatura(codigo, nombre, ciclo, vacantes,creditos);
            asignatura.setEstado(estado);

        } catch (IOException ex){
            System.out.println("Error físico al conseguir la asignatura (E/S): " +ex.getMessage());
        } finally {
            // Cerramos el flujo
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return asignatura;
    }

    public static String escribirAsignatura (Asignatura asignatura) {
        // Empleamos el método getNumRegistros que nos ayudará a optimizar el proceso obteniendo de él la posición final
        int posicionNueva = getNumRegistros();    
        // Si devuelve -1, es porque hubo algún error al abrir/leer el archivo
        if (posicionNueva == -1) {
            return "Error al intentar leer el archivo para calcular la posición de la nueva asignatura.";
        }

        // Delegamos toda la lógica de escritura al método que ya tenemos construido
        // posicionNueva equivale exactamente al final del archivo.
        
        String mensaje = setAsignatura(posicionNueva, asignatura);
    
        // Retornamos el resultado
        return mensaje;
    }

    public static ArrayList<Asignatura> getContenido(){
        ArrayList<Asignatura> lista = new ArrayList<>();
        
        try {
            String errorApertura = abrirArchivo(); // Abrimos el archivo para actualizar el numero de registros
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return lista;
            }
            for (int i = 0; i < numRegistros; i++) {
                flujo.seek(i * TAMREG);
                
                String codigo = readString(flujo, 4);
                String nombre = readString(flujo, 98);
                int ciclo = flujo.readInt();
                int vacantes = flujo.readInt();
                int creditos = flujo.readInt();
                boolean estado = flujo.readBoolean();
                
                Asignatura asignatura = new Asignatura(codigo,nombre,ciclo,vacantes,creditos);
                asignatura.setEstado(estado);
                lista.add(asignatura);
            }
        } catch (IOException ex) {
            System.out.println("Error físico al conseguir las asignaturas (E/S): " + ex.getMessage());
        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            }  catch (IOException ex) {
                System.out.print("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return lista;
    }

    public static String actualizarAsignatura(int posicion, Asignatura asigModificada) {
        String mensaje;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                return errorApertura;
            }

            // Nos posicionamos en el registro existente
            flujo.seek(posicion * TAMREG);

            // Sobrescribimos todos los datos en el orden estricto
            writeString(flujo, asigModificada.getCodigo(), 4);
            writeString(flujo, asigModificada.getNombre(), 98);
            flujo.writeInt(asigModificada.getCiclo());
            flujo.writeInt(asigModificada.getVacantes());
            flujo.writeInt(asigModificada.getCreditos());
            flujo.writeBoolean(asigModificada.getEstado());
            mensaje = "Asignatura actualizada correctamente.";

        } catch (IOException ex) {
            return "Error físico al actualizar la asignatura (E/S): " + ex.getMessage();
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

    public static String eliminarAsignatura(int posicion) {
        try {
            // Primero, obtenemos la asignatura completa de esa posición
            Asignatura asigAEliminar = getAsignatura(posicion);
        
            if (asigAEliminar == null) {
                return "Error: No se pudo leer la asignatura para eliminarla.";
            }

            // Cambiamos su estado a inactivo (false)
            asigAEliminar.setEstado(false);

            // Reutilizamos el método de actualizar para sobrescribir el registro completo
            return actualizarAsignatura(posicion, asigAEliminar);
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

                flujo.seek(i * TAMREG);
                String codigoLeido = readString(flujo,4); // Solo leemos el primer atributo, el código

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

        // Si el bucle termina y nunca entró al 'if', significa que la Asignatura no existe.
        return -1;
    }
}
