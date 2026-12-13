package modelo.excepciones;

/** Indica que la partida se creó con datos inválidos o inconsistentes. */
public class EstadoJuegoInvalidoException extends Exception {
    public EstadoJuegoInvalidoException(String mensaje) { super(mensaje); }
}
