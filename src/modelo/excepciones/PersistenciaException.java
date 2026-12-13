package modelo.excepciones;

/** Base para errores al guardar, leer o interpretar partidas en archivos. */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje) { super(mensaje); }
}
