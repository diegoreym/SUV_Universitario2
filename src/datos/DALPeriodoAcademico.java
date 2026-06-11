package datos;

import entidades.PeriodoAcademico;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class DALPeriodoAcademico {
    private static RandomAccessFile flujo;
    private final static int TAMREG = 15;
    private static int numRegistros;
    private final static String N_ARCHIVO = "PeriodoAcademico.dat";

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

    public static String setPeriodoAcademico (int posicion, PeriodoAcademico periodoAcademico){ //posicion es el número de registro
        String mensaje = "";
        String errorApertura = abrirArchivo();
        if (errorApertura != null){
            return errorApertura;
        }
        try{

            flujo.seek(posicion*TAMREG);
            //Padding
            writeString(flujo,periodoAcademico.getCodigo(),6); // el tamaño siempre es 6 chars → 6 bytes
            flujo.writeInt(periodoAcademico.getAnio()); // 4 bytes
            flujo.writeInt(periodoAcademico.getSemestre()); // 4 bytes
            flujo.writeBoolean(periodoAcademico.getEstado()); // 1 byte

            mensaje = "Período Académico guardado correctamente";

        } catch (IOException ex) {
            mensaje = "Error físico al registrar el período académico (E/S) : " + ex.getMessage();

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

    public static PeriodoAcademico getPeriodoAcademico (int pos){
        PeriodoAcademico periodoAcad = null;
        try{
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return null;
            }
            flujo.seek(pos*TAMREG);
            
            String codigo = readString(flujo, 6);
            int anio = flujo.readInt();
            int semestre = flujo.readInt();
            boolean estado = flujo.readBoolean();
            
            periodoAcad = new PeriodoAcademico (codigo, anio, semestre);
            periodoAcad.setEstado(estado);
            
        } catch (IOException ex ) {
            System.out.println("Error físico al conseguir el período (E/S): " + ex.getMessage());
        } finally {
            // Cerramos el flujo
            try{
                if (flujo != null)
                    flujo.close();
            } catch(IOException ex){
               System.out.println("Advertencia interna: No se pudo cerrar el flujo: " + ex.getMessage()) ;
            }
        }
        return periodoAcad;
    }
    
    public static String escribirPeriodoAcademico (PeriodoAcademico periodoAcademico) {
        // Empleamos el método getNumRegistros que nos ayudará a optimizar el proceso obteniendo de él la posición final
        int posicionNueva = getNumRegistros();
        // Si devuelve -1, es porque hubo algún error al abrir/leer el archivo
        if (posicionNueva == -1) {
            return "Error al intentar leer el archivo para calcular la posición del nuevo período académico.";
        }

        // Delegamos toda la lógica de escritura al método que ya tenemos construido
        // posicionNueva equivale exactamente al final del archivo.

        String mensaje = setPeriodoAcademico(posicionNueva, periodoAcademico);

        // Retornamos el resultado
        return mensaje;
    }

    public static ArrayList<PeriodoAcademico> getContenido(){
        ArrayList<PeriodoAcademico> lista = new ArrayList<>();

        try {
            String errorApertura = abrirArchivo(); // Abrimos el archivo para actualizar el numero de registros
            if (errorApertura != null) {
                System.out.println(errorApertura);
                return lista;
            }
            for (int i = 0; i < numRegistros; i++) {
                flujo.seek(i*TAMREG);

                String codigo = readString(flujo, 6);
                int anio = flujo.readInt();
                int semestre = flujo.readInt();
                boolean estado = flujo.readBoolean();

                PeriodoAcademico periodoAcademico= new PeriodoAcademico (codigo,anio,semestre);
                periodoAcademico.setEstado(estado);
                lista.add(periodoAcademico);
            }
        } catch (IOException ex) {
            System.out.println("Error físico al conseguir los períodos académicos (E/S): " + ex.getMessage());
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

    public static String actualizarPeriodo(int posicion, PeriodoAcademico periodo) {
        String mensaje;
        try {
            String errorApertura = abrirArchivo();
            if (errorApertura != null) {
                return errorApertura;
            }
            // Nos posicionamos en el registro existente
            flujo.seek(posicion * TAMREG);
            // Sobrescribimos todos los datos en el orden estricto
            writeString(flujo, periodo.getCodigo(),6);
            flujo.writeInt(periodo.getAnio());
            flujo.writeInt(periodo.getSemestre());
            flujo.writeBoolean(periodo.getEstado());

            mensaje = "Período Académico actualizado correctamente.";

        } catch (IOException ex) {
            mensaje = "Error físico al actualizar el periodo (E/S): " + ex.getMessage();
        } finally {
            try {
                if (flujo != null)
                    flujo.close();
            } catch (IOException ex) {
                System.out.println("Advertencia: No se pudo cerrar el flujo: " + ex.getMessage());
            }
        }
        return mensaje;
    }

    public static String eliminarPeriodo(int posicion) {
        try {
            // Primero, obtenemos al periodo completo de esa posición
            PeriodoAcademico periodoAEliminar = getPeriodoAcademico(posicion);
            
            if (periodoAEliminar == null) {
                return "Error: No se pudo leer el período para eliminarlo.";
            }
            
            // Reutilizamos el método de actualizar para sobrescribir el registro completo
            periodoAEliminar.setEstado(false);
            return actualizarPeriodo(posicion, periodoAEliminar);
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

                flujo.seek(i * TAMREG); // Sumamos +10 que es el tamaño fijo de bytes que ocupa Dni
                String codigoLeido = readString(flujo, 6);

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

        // Si el bucle termina y nunca entró al 'if', significa que el Período Académico no existe.
        return -1;
    }
    
}
