package datos;

import entidades.DetalleMatricula;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class DALDetalleMatricula {
    private static RandomAccessFile flujo;
    private final static int TAMREG = 15;
    private static int numRegistros;
    private final static String N_ARCHIVO = "DetalleMatricula.dat";

    public static String abrirArchivo(){
        try{
            flujo = new RandomAccessFile(N_ARCHIVO,"rw");
            numRegistros = (int)Math.ceil((double)flujo.length()/(double)TAMREG);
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
    
    public static String setDetalleMatricula (int posicion, DetalleMatricula detalleMatricula){ //posicion es el número de registro
        String mensaje = "";
        String errorApertura = abrirArchivo();
        if (errorApertura != null){
            return errorApertura;
        }
        try{

            flujo.seek(posicion*TAMREG);
            //Padding
            writeString(flujo, detalleMatricula.getCodigoMatricula(), 6); // el tamaño siempre es 6 chars → 6 bytes
            writeString(flujo, detalleMatricula.getCodigoCurso(), 4); // el tamaño siempre es 4 chars → 4 bytes
            flujo.writeInt(detalleMatricula.getNumMatricula()); // 4 bytes
            flujo.writeBoolean(detalleMatricula.getEstado()); // 1 byte

            mensaje = "Detalle Matrícula guardado correctamente.";

        } catch (IOException ex){
            mensaje = "Error físico al registrar el detalle matrícula (E/S) : " + ex.getMessage();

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
    
    public static DetalleMatricula getDetalle(int pos) {
        DetalleMatricula detalle = null;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }

            flujo.seek(pos * TAMREG);

            String codMatricula = flujo.readUTF().trim();
            String codCurso = flujo.readUTF().trim();
            int numMatricula = flujo.readInt();
            boolean estado = flujo.readBoolean();

            detalle = new DetalleMatricula(codMatricula, codCurso, numMatricula);
            detalle.setEstado(estado);

        } catch (IOException ex) {
            System.out.println("Error físico al leer el detalle matrícula (E/S): " + ex.getMessage());
        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return detalle;
    }
    
    public static ArrayList<DetalleMatricula> getDetallesPorMatricula (String codMatricula){
        ArrayList<DetalleMatricula> lista = new ArrayList<>();
        
        try{
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }
            
            for (int i = 0; i < numRegistros; i++){
            
                flujo.seek(i*TAMREG);
            
                // Leemos todos los campos en el orden estricto de escritura
                String codigoMatricula = readString(flujo,6);
                String codigoCurso = readString(flujo, 4);
                int numMatricula = flujo.readInt();                
                boolean estado = flujo.readBoolean();
            
                // Filtramos solo las matriculas del estudiante pedido
                if (codigoMatricula.equals(codMatricula)) {
                    DetalleMatricula d = new DetalleMatricula(codigoMatricula, codigoCurso, numMatricula);
                    d.setEstado(estado);
                    lista.add(d);
                }
            }
        } catch (IOException ex ) {
            System.out.println("Error físico al conseguir los detalles (E/S): " + ex.getMessage());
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

    public static String escribirDetalleMatricula (DetalleMatricula detalleMatricula) {
        // Empleamos el método getNumRegistros que nos ayudará a optimizar el proceso obteniendo de él la posición final
        int posicionNueva = getNumRegistros();
        // Si devuelve -1, es porque hubo algún error al abrir/leer el archivo
        if (posicionNueva == -1) {
            return "Error al intentar leer el archivo para calcular la posición del nuevo detalle matrícula.";
        }

        // Delegamos toda la lógica de escritura al método que ya tenemos construido
        // posicionNueva equivale exactamente al final del archivo.

        String mensaje = setDetalleMatricula(posicionNueva, detalleMatricula);

        // Retornamos el resultado
        return mensaje;
    }

    public static ArrayList<DetalleMatricula> getContenido(){
        ArrayList<DetalleMatricula> lista = new ArrayList<>();

        try {
            String errorApertura = abrirArchivo(); // Abrimos el archivo para actualizar el numero de registros
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return lista;
            }
            for (int i = 0; i < numRegistros; i++) {
                flujo.seek(i*TAMREG);

                String codigoMatricula = readString(flujo,6);
                String codigoCurso = readString(flujo, 4);
                int numMatricula = flujo.readInt();
                boolean estado = flujo.readBoolean();

                DetalleMatricula detalleMatricula = new DetalleMatricula(codigoMatricula,codigoCurso, numMatricula);
                detalleMatricula.setEstado(estado);
                lista.add(detalleMatricula);
            }
        } catch (IOException ex) {
            System.out.println("Error físico al conseguir los detalles matrículas (E/S): " + ex.getMessage());
        }   finally {
            try {
                if (flujo != null)
                    flujo.close();
            }  catch (IOException ex) {
                System.out.print("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return lista;
    }

    public static String actualizarDetalle(int posicion, DetalleMatricula detalle) {
        String mensaje;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                return errorApertura;
            }
            
            flujo.seek(posicion * TAMREG);

            writeString(flujo, detalle.getCodigoMatricula(), 6);
            writeString(flujo, detalle.getCodigoCurso(), 4);
            flujo.writeInt(detalle.getNumMatricula());
            flujo.writeBoolean(detalle.getEstado());

            mensaje = "Detalle Matrícula actualizado correctamente.";

        } catch (IOException ex) {
            mensaje = "Error físico al actualizar el detalle matrícula (E/S): " + ex.getMessage();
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

    public static String eliminarDetalle(int posicion) {
        try {
            // Primero, obtenemos el detalle matrícula completo de esa posición
            DetalleMatricula detalleAEliminar = getDetalle(posicion);
            
            if (detalleAEliminar == null) {
                return "Error: No se pudo leer el detalle para eliminarlo.";
            }
            
            // Cambiamos su estado a inactivo (false)
            detalleAEliminar.setEstado(false);
            
            // Reutilizamos el método de actualizar para sobrescribir el registro completo
            return actualizarDetalle(posicion, detalleAEliminar);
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
