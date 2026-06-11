package excepciones;

public class DatosNoValidosException extends Exception{
    public DatosNoValidosException() {
        super("Los datos ingresados no son válidos.");
    }

    public DatosNoValidosException(String mensaje) {
        super(mensaje);
    }
}
