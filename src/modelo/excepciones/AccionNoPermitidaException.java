package modelo.excepciones;

/** Representa una jugada que no puede realizarse en el estado actual del turno. */
public class AccionNoPermitidaException extends Exception {
    public AccionNoPermitidaException(String mensaje) { super(mensaje); }
}
