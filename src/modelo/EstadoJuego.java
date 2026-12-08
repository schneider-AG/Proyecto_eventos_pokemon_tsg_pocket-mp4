package modelo;

import java.util.List;

/** Snapshot de solo lectura del estado de una partida para las vistas. */
public final class EstadoJuego {
    public enum Accion { BAJAR_BASICO, EVOLUCIONAR, UNIR_ENERGIA, USAR_ENTRENADOR, RETIRAR, ATACAR, TERMINAR_TURNO }
    public enum TipoCarta { POKEMON_BASICO, EVOLUCION, ENTRENADOR, OTRA }

    public static final class AtaqueVista {
        private final String nombre;
        private final int costoEnergia;
        private final TipoEnergia tipoEnergia;
        private final int danio;
        public AtaqueVista(Ataque a) { nombre=a.getNombre(); costoEnergia=a.getCostoEnergia(); tipoEnergia=a.getTipoDeEnergia(); danio=a.getDanioBase(); }
        public String getNombre(){return nombre;} public int getCostoEnergia(){return costoEnergia;}
        public TipoEnergia getTipoEnergia(){return tipoEnergia;} public int getDanio(){return danio;}
    }

    public static final class PokemonVista {
        private final String nombre, rutaImagen;
        private final int psActual, psMaximos, costoRetirada;
        private final TipoEnergia tipo;
        private final List<TipoEnergia> energias;
        private final List<AtaqueVista> ataques;
        private final String estadoAlterado;
        public PokemonVista(Pokemon p) {
            nombre=p.getNombre(); rutaImagen=p.getRutaImagen(); psActual=p.getPsActual(); psMaximos=p.getPsMaximo(); tipo=p.getTipo();
            costoRetirada=p.getCostoRetirada(); energias=List.copyOf(p.getEnergias());
            ataques=p.getAtaques().stream().map(AtaqueVista::new).toList(); estadoAlterado="Ninguno";
        }
        public String getNombre(){return nombre;} public int getPsActual(){return psActual;} public int getPsMaximos(){return psMaximos;}
        public String getRutaImagen(){return rutaImagen;}
        public TipoEnergia getTipo(){return tipo;} public int getCostoRetirada(){return costoRetirada;}
        public List<TipoEnergia> getEnergias(){return energias;} public List<AtaqueVista> getAtaques(){return ataques;}
        public String getEstadoAlterado(){return estadoAlterado;}
    }

    /** Información mínima de una carta para dibujarla sin exponer la entidad original. */
    public static final class CartaVista {
        private final int indiceMano;
        private final String nombre, rutaImagen, descripcion;
        private final TipoCarta tipo;
        private final boolean requiereObjetivo;
        public CartaVista(Carta carta, int indiceMano) {
            this.indiceMano=indiceMano; nombre=carta.getNombre(); rutaImagen=carta.getRutaImagen();
            if (carta instanceof PokemonEvolucion) tipo=TipoCarta.EVOLUCION;
            else if (carta instanceof Pokemon p && p.esPokemonBasico()) tipo=TipoCarta.POKEMON_BASICO;
            else if (carta instanceof Entrenador e) tipo=TipoCarta.ENTRENADOR;
            else tipo=TipoCarta.OTRA;
            descripcion=carta instanceof Entrenador e ? e.getDescripcion() : "";
            requiereObjetivo=carta instanceof Entrenador e && e.requiereObjetivoTablero();
        }
        public int getIndiceMano(){return indiceMano;} public String getNombre(){return nombre;}
        public String getRutaImagen(){return rutaImagen;} public String getDescripcion(){return descripcion;}
        public TipoCarta getTipo(){return tipo;} public boolean requiereObjetivo(){return requiereObjetivo;}
    }

    public static final class JugadorVista {
        private final String nombre;
        private final int puntos, puntosMeta, cartasEnMazo;
        private final List<CartaVista> mano;
        private final PokemonVista activo;
        private final List<PokemonVista> banca;
        private final TipoEnergia energiaDisponible;
        private final int costoRetiradaActual;
        public JugadorVista(Jugador j) {
            nombre=j.getNombre(); puntos=j.getPuntosPremio(); puntosMeta=Jugador.PUNTOS_PARA_GANAR;
            cartasEnMazo=j.getMazo().getCantidadCartas();
            mano=java.util.stream.IntStream.range(0, j.getMano().size())
                .mapToObj(i -> new CartaVista(j.getMano().get(i), i)).toList();
            Pokemon p=j.getCampo().getPokemonActivo(); activo=p==null?null:new PokemonVista(p);
            banca=j.getCampo().getBanco().stream().map(PokemonVista::new).toList();
            energiaDisponible=j.getEnergiaDisponible(); costoRetiradaActual=j.getCostoRetirada();
        }
        public String getNombre(){return nombre;} public int getPuntos(){return puntos;}
        public int getPuntosMeta(){return puntosMeta;} public int getCartasEnMazo(){return cartasEnMazo;}
        public List<CartaVista> getMano(){return mano;} public PokemonVista getActivo(){return activo;} public List<PokemonVista> getBanca(){return banca;}
        public TipoEnergia getEnergiaDisponible(){return energiaDisponible;}
        public int getCostoRetiradaActual(){return costoRetiradaActual;}
    }

    private final int numeroTurno;
    private final String jugadorActivo, ultimoEvento, ganador;
    private final boolean energiaUsada, entrenadorUsado, yaAtaco, juegoTerminado;
    private final JugadorVista jugador, oponente;
    private final List<Accion> accionesDisponibles;

    public EstadoJuego(int numeroTurno, String jugadorActivo, boolean energiaUsada, boolean entrenadorUsado,
            boolean yaAtaco, JugadorVista jugador, JugadorVista oponente, List<Accion> accionesDisponibles,
            String ultimoEvento, boolean juegoTerminado, String ganador) {
        this.numeroTurno=numeroTurno; this.jugadorActivo=jugadorActivo; this.energiaUsada=energiaUsada;
        this.entrenadorUsado=entrenadorUsado; this.yaAtaco=yaAtaco; this.jugador=jugador; this.oponente=oponente;
        this.accionesDisponibles=List.copyOf(accionesDisponibles); this.ultimoEvento=ultimoEvento;
        this.juegoTerminado=juegoTerminado; this.ganador=ganador;
    }
    public int getNumeroTurno(){return numeroTurno;} public String getJugadorActivo(){return jugadorActivo;}
    public boolean isEnergiaUsada(){return energiaUsada;} public boolean isEntrenadorUsado(){return entrenadorUsado;}
    public boolean isYaAtaco(){return yaAtaco;} public JugadorVista getJugador(){return jugador;} public JugadorVista getOponente(){return oponente;}
    public List<Accion> getAccionesDisponibles(){return accionesDisponibles;} public String getUltimoEvento(){return ultimoEvento;}
    public boolean isJuegoTerminado(){return juegoTerminado;} public String getGanador(){return ganador;}
}
