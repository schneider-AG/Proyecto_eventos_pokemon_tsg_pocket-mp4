package persistencia;

import modelo.Carta;
import modelo.Mazo;
import modelo.excepciones.PersistenciaException;

import java.io.IOException;
import java.io.RandomAccessFile;

public class GuardarMazo {

    private String path = "src/persistencia/datosMazo.txt";

    public void guardarMazo(Mazo mazo) throws IOException, PersistenciaException {

        try {
            RandomAccessFile archivo = new RandomAccessFile(path,"rw");
            archivo.setLength(0);
            for(Carta carta : mazo.getCartas()){
                archivo.seek(archivo.length());
                archivo.writeBytes(carta.getNombre() + "\n");
            }
            archivo.close();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el mazo: " + e.getMessage());
        }
    }

    }