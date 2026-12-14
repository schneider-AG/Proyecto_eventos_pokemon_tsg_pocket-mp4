package modelo.excepciones;

public class ArchivoCorruptoException extends PersistenciaException {

    public ArchivoCorruptoException(String mensaje) {
        super(mensaje);
    }
}