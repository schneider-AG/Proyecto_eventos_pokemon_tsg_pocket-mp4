package persistencia;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.MotorJuego;
import modelo.Pokemon;
import modelo.TipoEnergia;
import modelo.Carta;
import modelo.Jugador;
import modelo.excepciones.EstadoJuegoInvalidoException;
import modelo.excepciones.MazoInvalidoException;
import modelo.excepciones.PersistenciaException;

public class PersistenciaPartida {

    private static final String RUTA = "src/persistencia/datosPartida.txt";


    public void guardar(MotorJuego juego) throws PersistenciaException {
        List<String> lineas = new ArrayList<>();

        lineas.add("PARTIDA_V1");
        lineas.add("turno=" + juego.getTurno());

        agregarJugador(lineas, "JUGADOR1", juego.getJugador1());
        agregarJugador(lineas, "JUGADOR2", juego.getJugador2());

        escribir(lineas);   // aquí se manejan las IOException
    }

    private void agregarJugador(List<String> texto, String seccion, Jugador j) {
        texto.add("[" + seccion + "]");
        texto.add("nombre=" + j.getNombre());
        texto.add("premios=" + j.getPuntosPremio());
        texto.add("turnosJugados=" + j.getTurnosJugados());
        texto.add("turnoGlobal=" + j.getTurnoGlobal());

        // banderas del turno: una línea clave=valor cada una
        // zona de energía: tipos posibles y energía actual (o NINGUNA)
        // mano: nombres separados por coma
        // mazo composición: nombre,cantidad (usa un TreeMap para contar)
        // mazo restante: nombres en orden de getCartas()
        // activo: línea de Pokémon, o VACIO
        // banca: una línea de Pokémon por cada uno

        texto.add("yaAtaco=" + j.yaAtacoEsteTurno());
        texto.add("puedeAtacar=" + j.isPuedeAtacarEsteTurno());
        texto.add("energiaUsada=" + j.isEnergiaUsadaEsteTurno());
        texto.add("soporteUsado=" + j.isSoporteUsadoEsteTurno());
        texto.add("turboVelocidadUsado=" + j.isTurboVelocidadUsadoEsteTurno());
        texto.add("yaRetiro=" + j.isYaRetiroEsteTurno());

        if(j.getEnergiaDisponible() != null){
            texto.add("energiaActual=" + j.getEnergiaDisponible().name());
        } else{
            texto.add("energiaActual=NINGUNO");
        }
        
        List<String> tipos = new ArrayList<>();
        for (TipoEnergia t : j.getZonaEnergia().getTiposPosibles()) {
            tipos.add(t.name());
        }
        texto.add("tiposPosibles=" + String.join(",", tipos));

        List<String> categorias = new ArrayList<>();
        for (TipoEnergia t : j.getMazo().getTiposEnergia()) {
            categorias.add(t.name());
        }
        texto.add("tiposEnergiaMazo=" + String.join(",", categorias));

        List<String> nombres = new ArrayList<>();
        for (Carta c : j.getMano()) {
            nombres.add(c.getNombre());
        }
        texto.add("mano=" + String.join(",", nombres));

        Map<String, Integer> conteo = new HashMap<>();
        for (Carta c : j.getMazo().getComposicion()){
            conteo.put(c.getNombre(), conteo.getOrDefault(c.getNombre(), 0) + 1);
        }
        List<String> partes = new ArrayList<>();
        for (Map.Entry<String, Integer> e : conteo.entrySet()) {
            partes.add(e.getKey() + "," + e.getValue());
        }
        texto.add("mazoComposicion=" + String.join(";", partes));

        List<String> restantes = new ArrayList<>();
        for (Carta c : j.getMazo().getCartas()) {
            restantes.add(c.getNombre());
        }
        texto.add("mazoRestante=" + String.join(",", restantes));

        Pokemon activo = j.getCampo().getPokemonActivo();
        if(activo != null){
            texto.add("activo="+ serializarPokemon(activo));
        } else{
            texto.add("activo=" + "VACIO");
        }

        List<Pokemon> banca = j.getCampo().getBanco();
        texto.add("bancaCantidad=" + banca.size());
        for (Pokemon p : banca) {
            texto.add("banca=" + serializarPokemon(p));
        }
    }

    private String serializarPokemon(Pokemon p) {
        List<String> energias = new ArrayList<>();
    for (TipoEnergia e : p.getEnergias()) {
        energias.add(e.name());
    }
        return p.getNombre() + ";" + p.getPsActual() + ";"
            + String.join(",", energias) + ";"
            + p.getTurnoEntrada() + ";" + p.getTurnoUltimaEvolucion();
    }

    private void escribir(List<String> lineas) throws PersistenciaException {
        try {
            RandomAccessFile archivo = new RandomAccessFile(RUTA,"rw");
            archivo.setLength(0);
            for(String linea : lineas){
                archivo.seek(archivo.length());
                archivo.writeBytes(linea + "\n");
            }
            archivo.close();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar la partida: " + e.getMessage());
        }
    }
}