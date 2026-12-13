package modelo.excepciones;

/** Se lanza cuando un mazo no cumple las reglas de composición. */
public class MazoInvalidoException extends Exception {
    public MazoInvalidoException(String mensaje) { super(mensaje); }
}
