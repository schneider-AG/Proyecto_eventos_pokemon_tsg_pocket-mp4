package modelo.excepciones;

import java.io.IOException;

public class ArchivoNoEncontradoException extends IOException {

    public ArchivoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}