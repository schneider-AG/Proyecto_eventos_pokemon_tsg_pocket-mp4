package modelo;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.excepciones.MazoInvalidoException;

public class Mazo {

    public static final int TAMANO = 20;
    public static final int MAX_COPIAS = 2;
    public static final int MIN_BASICOS = 6;
    public static final int MANO_INICIAL = 5;
    public static final int MIN_TIPOS_ENERGIA = 1;
    public static final int MAX_TIPOS_ENERGIA = 3;

    private List<Carta> composicion;
    // ArrayDeque funciona como pila: robar y devolver cartas a la cima es O(1).
    private Deque<Carta> cartas;
    private List<TipoEnergia> tiposEnergia = new ArrayList<>();
    private String nombre = "Mazo personalizado";

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) this.nombre = nombre.trim();
    }

    public List<Carta> getComposicion(){ 
        return new ArrayList<>(composicion);
    }

    public Mazo(List<Carta> cartas, List<TipoEnergia> tiposDeEnergias) throws MazoInvalidoException {
        if (cartas == null || !cumpleReglas(cartas)) {
            throw new MazoInvalidoException("Mazo inválido: debe tener " + TAMANO
                + " cartas, maximo " + MAX_COPIAS + " copias por carta y minimo "
                + MIN_BASICOS + " Pokemon basicos.");
        }
        this.composicion = new ArrayList<>(cartas);
        this.cartas = new ArrayDeque<>(cartas);

        if (!tiposEnergiaValido(tiposDeEnergias)) {
        this.tiposEnergia = tiposPorDefecto(cartas);
        } else{
            this.tiposEnergia = new ArrayList<>(tiposDeEnergias);
        }
    }

    public boolean esValido() {
        return cumpleReglas(this.composicion);
    }

    private static boolean cumpleReglas(List<Carta> lista) {
        if (lista.size() != TAMANO) {
            return false;
        }
        // El mapa cuenta copias por nombre en O(1), sin recorrer conteos previos.
        Map<String, Integer> copias = new HashMap<>();
        int basicos = 0;
        for (Carta c : lista) {
            if (c == null) {
                return false;
            }
            int cantidad = copias.getOrDefault(c.getNombre(), 0) + 1;
            if (cantidad > MAX_COPIAS) {
                return false;
            }
            copias.put(c.getNombre(), cantidad);
            if (c.esPokemonBasico()) {
                basicos++;
            }
        }
        return basicos >= MIN_BASICOS;
    }

    public void barajar() {
        List<Carta> paraBarajar = new ArrayList<>(this.cartas);
        Collections.shuffle(paraBarajar);
        this.cartas.clear();
        this.cartas.addAll(paraBarajar);
    }

    
    public List<Carta> robarManoInicial() {
        if (this.cartas.size() != TAMANO) {
            return new ArrayList<>();
        }
        List<Carta> mano = new ArrayList<>();
        do {
            this.cartas.addAll(mano);
            mano.clear();
            barajar();
            for (int i = 0; i < MANO_INICIAL; i++) {
                mano.add(robar());
            }
        } while (!tieneBasico(mano));
        return mano;
    }

    private boolean tieneBasico(List<Carta> mano) {
        for (Carta c : mano) {
            if (c.esPokemonBasico()) {
                return true;
            }
        }
        return false;
    }

    public Carta robar() {
        if (this.cartas.isEmpty()) {
            return null;
        }
        return this.cartas.removeLast();
    }

    public int getCantidadCartas() {
        return this.cartas.size();
    }

    public List<Carta> getCartas() {
        return new ArrayList<>(cartas);
    }

    /** Extrae el primer Pokémon básico encontrado, como necesita la Poké Ball. */
    public Carta extraerPokemonBasico() {
        var iterador = cartas.iterator();
        while (iterador.hasNext()) {
            Carta carta = iterador.next();
            if (carta.esPokemonBasico()) {
                iterador.remove();
                return carta;
            }
        }
        return null;
    }

    private static boolean tiposEnergiaValido(List<TipoEnergia> tipos){
        if(tipos == null){
            return false;
        }
        if(tipos.size() < MIN_TIPOS_ENERGIA
        || tipos.size() > MAX_TIPOS_ENERGIA){
            return false;
        }
        for( TipoEnergia tipo : tipos){
            if (tipo == null || tipo == TipoEnergia.INCOLORO){
                return false;
            }
        }
        return true;
    }

    public List<TipoEnergia> getTiposEnergia(){
        return new ArrayList<>(this.tiposEnergia);
    }

    private static List<TipoEnergia> tiposPorDefecto(List<Carta> cartas){
        List<TipoEnergia> tipos = new ArrayList<>();
        for (Carta carta : cartas){
            if(tipos.size() < MAX_TIPOS_ENERGIA && carta instanceof Pokemon){
                Pokemon pokemonCarta = (Pokemon)carta;
                TipoEnergia tipo = pokemonCarta.getTipo();
                if(tipo != null && tipo != TipoEnergia.INCOLORO && !tipos.contains(tipo)){
                    tipos.add(tipo);
                }
            }
        }
        if (tipos.isEmpty()) {
        tipos.add(TipoEnergia.FUEGO);
        }
        return tipos;
    }

    public static Mazo restaurar(List<Carta> composicion, List<Carta> restantes, List<TipoEnergia> tipos)
        throws MazoInvalidoException {
        Mazo m = new Mazo(composicion, tipos);   // valida reglas
        m.cartas.clear();
        m.cartas.addAll(restantes);              // en el orden guardado, la cima queda al final
        return m;
    }
}
