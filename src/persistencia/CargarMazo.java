package persistencia;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

import modelo.excepciones.PersistenciaException;

public class CargarMazo {

    private String path = "src/persistencia/datosMazo.txt";

    public List<String> leerMazo() throws PersistenciaException {
        List<String> nombres = new ArrayList<>();
        
        try (RandomAccessFile archivo = new RandomAccessFile(path, "r")) {
            String linea;
            while ((linea = archivo.readLine()) != null) {
                String nombreLimpio = new String(linea.getBytes()
                ).trim();
                
                if (!nombreLimpio.isEmpty()) {
                    nombres.add(nombreLimpio);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el mazo: " + e.getMessage());
        }
        
        return nombres;
    }
}
