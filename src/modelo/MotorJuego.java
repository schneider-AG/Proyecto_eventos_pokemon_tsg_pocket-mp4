
package modelo;
import java.util.ArrayList;
import java.util.List;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.EstadoJuegoInvalidoException;

public class MotorJuego {

    private Jugador jugador1;
    private Jugador jugador2;

    private int turno;


    private boolean partidaTerminada = false;
    private Jugador ganador = null;
    private CondicionVictoria condicionVictoria = null;
    private String ultimoEvento = "Partida iniciada";


    public MotorJuego(
        Jugador jugador1,
        Jugador jugador2
    ) throws EstadoJuegoInvalidoException {
        if (jugador1 == null || jugador2 == null || jugador1 == jugador2) {
            throw new EstadoJuegoInvalidoException("La partida requiere dos jugadores distintos y válidos.");
        }
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.turno = 1;
    }

public boolean iniciarPartida() {
    this.turno = 1;

    jugador1.robarManoInicial();
    jugador2.robarManoInicial();

    jugador1.iniciarTurno(false, this.turno);
    return true;
}


    public List<Carta> getBasicosEnMano(Jugador jugador) {

        List<Carta> mano = jugador.getMano();

        // Recolectar los Pokémon básicos de la mano
        List<Carta> basicos = new ArrayList<>();
        for (Carta carta : mano) {
            if (carta instanceof Pokemon && carta.esPokemonBasico()) {
                basicos.add(carta);
            }
        }

        return basicos;

    }


    public void ejecutarPartida() {

        while (!verificarGanador()) {

            ejecutarTurno(
                jugadorActual(),
                jugadorRival()
            );

            cambiarTurno();
        }

        anunciarGanador();
    }

    public String pasarTurno(){
        if (partidaTerminada) return "La partida ya termino.";
        if (jugadorActual().getCampo().getPokemonActivo() == null) {
            return "Debes promover o colocar un Pokémon Activo antes de pasar el turno.";
        }
        cambiarTurno();

        if (verificarGanador()) {
            return "FIN_PARTIDA";
        }

        prepararTurno();
        if (verificarGanador()) {
            return "FIN_PARTIDA";
        }
        return null;
    }

    public void prepararTurno() {
        Jugador actual = jugadorActual();
        actual.iniciarTurno();
        if (!actual.puedeRobar()) {
            registrarVictoria(jugadorRival(), CondicionVictoria.MAZO_VACIO);
            return;
        }
        if(actual.getTurnosJugados() > 1){
            actual.robarCarta();
        }
        actual.generarEnergiaTurno(this.turno);
        ultimoEvento = "Turno de " + actual.getNombre() + " iniciado";
    }

    public boolean esPrimerTurno(){
        return turno <=2 ;
    }


private void ejecutarTurno(
    Jugador jugadorActual,
    Jugador rival
){

    jugadorActual.iniciarTurno();

    jugadorActual.robarCarta();

    jugadorActual.generarEnergiaTurno(this.turno);

}


    public String adjuntarEnergia(Pokemon objetivo){
        if(partidaTerminada){
            return "La partida ya termino.";
        }
        if (!esPokemonPropio(jugadorActual(), objetivo)) {
            ultimoEvento = "Solo puedes unir energía a uno de tus Pokémon.";
            return ultimoEvento;
        }
        String error = jugadorActual().adjuntarEnergia(objetivo);
        ultimoEvento = error == null ? "Energía unida" : error;
        return error;
    }

public String jugarEntrenador(Entrenador entrenador, Pokemon objetivo) {
    if (partidaTerminada) return "La partida ya termino.";
    String error = jugadorActual().jugarEntrenador(entrenador, objetivo);
    ultimoEvento = error == null ? "Entrenador usado: " + entrenador.getNombre() : error;
    return error;
}
    public boolean colocarPokemonEnBanca(Carta carta){
        if (partidaTerminada || !puedeBajarBasico(carta)) return false;
        if (carta instanceof Pokemon &&
            carta.esPokemonBasico()) {
                return jugadorActual().colocarPokemonEnJuego(carta);
                }
        return false;
        }

    public boolean retirarActivo(Pokemon nuevoActivo){
        if (!puedeRetirar(nuevoActivo)) return false;
        boolean ok = jugadorActual().retirarPokemonActivo(nuevoActivo);
        if (ok) ultimoEvento = "Pokémon activo retirado";
        return ok;
    }

    /** Promueve un Pokémon de banca identificado por su posición visible en el snapshot. */
    public boolean promoverDeBanca(int indiceBanca) {
        if (partidaTerminada || indiceBanca < 0) return false;
        List<Pokemon> banca = jugadorActual().getCampo().getBanco();
        if (indiceBanca >= banca.size()) return false;
        boolean promovido = jugadorActual().promoverDeBanca(banca.get(indiceBanca));
        if (promovido) ultimoEvento = "Pokémon promovido desde la banca";
        return promovido;
    }

    public boolean debeReemplazarActivo() {
        return jugadorActual().getCampo().getPokemonActivo() == null
            && !jugadorActual().getCampo().getBanco().isEmpty();
    }

    public String elegirReemplazo(int indiceBanca) {
        if (!debeReemplazarActivo()) return "No necesitas reemplazar tu Pokémon activo.";
        if (!promoverDeBanca(indiceBanca)) return "Debes elegir un Pokémon de tu banca.";
        return null;
    }

    public String retirarDeBanca(int indiceBanca) {
        Pokemon pokemon = pokemonEnUbicacion(true, indiceBanca);
        return retirar(pokemon);
    }

    public String adjuntarEnergia(boolean activo, int indiceBanca) {
        return adjuntarEnergia(pokemonEnUbicacion(!activo, indiceBanca));
    }

    public String jugarEntrenador(int indiceMano, boolean tieneObjetivo, boolean objetivoActivo,
            int indiceBanca) {
        Carta carta = cartaEnMano(indiceMano);
        if (!(carta instanceof Entrenador entrenador)) return "La carta seleccionada no es un entrenador.";
        Pokemon objetivo = tieneObjetivo ? pokemonEnUbicacion(!objetivoActivo, indiceBanca) : null;
        return jugarEntrenador(entrenador, objetivo);
    }

    private Pokemon pokemonEnUbicacion(boolean banca, int indiceBanca) {
        Jugador jugador = jugadorActual();
        if (!banca) return jugador.getCampo().getPokemonActivo();
        List<Pokemon> pokemonEnBanca = jugador.getCampo().getBanco();
        return indiceBanca >= 0 && indiceBanca < pokemonEnBanca.size() ? pokemonEnBanca.get(indiceBanca) : null;
    }

    private Carta cartaEnMano(int indiceMano) {
        List<Carta> mano = jugadorActual().getMano();
        return indiceMano >= 0 && indiceMano < mano.size() ? mano.get(indiceMano) : null;
    }

    // 1. Validar antes de pedirle el clic al usuario (cumple RF9 de explicar acciones inválidas)
public String validarRetirada() {
    if (partidaTerminada) return "La partida ya termino.";
    if (jugadorActual().isYaRetiroEsteTurno()) {
        return "Ya retiraste un Pokémon en este turno.";
    }
    Pokemon activo = jugadorActual().getCampo().getPokemonActivo();
    if (activo == null) {
        return "No tienes un Pokémon activo.";
    }
    if (jugadorActual().getCampo().getBanco().isEmpty()) {
        return "No tienes Pokémon en la banca para realizar el cambio.";
    }
    int costo = jugadorActual().getCostoRetirada();
    if (activo.getEnergias().size() < costo) {
        return activo.getNombre() + " necesita " + costo + " energía(s) para retirarse.";
    }
    return null; // null = cumple todas las condiciones
}

// 2. Descartar energías e intercambiar Activo <-> Banca en el modelo
public String retirar(Pokemon elegidoBanca) {
    CampoDeBatalla campoAux = jugadorActual().getCampo() ;
    String error = validarRetirada();
    if (error != null) {
        return error;
    }
    if (elegidoBanca == null || !campoAux.getBanco().contains(elegidoBanca)) {
        return "Debes elegir un Pokémon válido de tu banca.";
    }

    Pokemon activoAnterior = campoAux.getPokemonActivo();
    int costo = jugadorActual().getCostoRetirada();

    // Descartar la cantidad de energías del costo de retirada
    for (int i = 0; i < costo; i++) {
        activoAnterior.getEnergias().remove(0);
    }

    // Intercambiar posiciones en Campo (el activo pasa a la banca conservando daño y energías restantes)
    campoAux.getBanco().remove(elegidoBanca);
    campoAux.getBanco().add(activoAnterior);
    campoAux.colocarActivo(elegidoBanca); // Usa tu setter de activo en Campo

    jugadorActual().setYaRetiroEsteTurno(true);
    jugadorActual().desactivarTurboVelocidad();
    ultimoEvento = "Pokémon activo retirado";
    return null;
}

    public String atacar(int indiceAtaque) throws AccionNoPermitidaException, EstadoJuegoInvalidoException {
        if (partidaTerminada) throw new EstadoJuegoInvalidoException("La partida ya terminó.");
        Pokemon activo = jugadorActual().getCampo().getPokemonActivo();
        if (activo == null || indiceAtaque < 0 || indiceAtaque >= activo.getAtaques().size())
            throw new AccionNoPermitidaException("Ataque no válido: no hay Pokémon activo o el índice no existe.");
        if(esPrimerTurno()){
            throw new AccionNoPermitidaException("No se puede atacar en el primer turno.");
        }
        Ataque ataque = activo.getAtaques().get(indiceAtaque);
        if (!puedeAtacar(ataque))
            throw new AccionNoPermitidaException("No fue posible atacar: revisa tus energías o el estado del turno.");
        boolean resultado = jugadorActual().atacar(ataque, jugadorRival());
        if (!resultado) {
            throw new AccionNoPermitidaException("No fue posible realizar el ataque; revisa las energías disponibles.");
        }

        ultimoEvento = "" + activo.getNombre() + " usó " + ataque.getNombre();
        if (verificarGanador()) {
            ultimoEvento += ". " + anunciarGanador();
            return "FIN_PARTIDA";
        }
        String eventoAtaque = ultimoEvento;
        pasarTurno();
        ultimoEvento = eventoAtaque;
        return null;
    }
    

    public Jugador obtenerGanador() {
        if (ganador != null) {
            return ganador;
        }
        if (jugador1.gano()) {
            registrarVictoria(jugador1, CondicionVictoria.PUNTOS_DE_PREMIO);
        } else if (jugador2.gano()) {
            registrarVictoria(jugador2, CondicionVictoria.PUNTOS_DE_PREMIO);
        } else if (!esPrimerTurno()
                && jugador1.tienePokemonEnJuego() && !jugador2.tienePokemonEnJuego()) {
            registrarVictoria(jugador1, CondicionVictoria.SIN_POKEMON);
        } else if (!esPrimerTurno()
                && jugador2.tienePokemonEnJuego() && !jugador1.tienePokemonEnJuego()) {
            registrarVictoria(jugador2, CondicionVictoria.SIN_POKEMON);
        }
        return ganador;
    }

    public boolean verificarGanador() {
        return obtenerGanador() != null;
    }

        public String anunciarGanador() {
            Jugador ganadorActual = obtenerGanador();
            if (ganadorActual == null || condicionVictoria == null) {
                return "La partida continúa.";
            }
            return "¡" + ganadorActual.getNombre() + " es el campeón del duelo!\n"
                + "Condición de victoria: " + condicionVictoria.getDescripcion() + ".";
        }

        private void registrarVictoria(Jugador ganador, CondicionVictoria condicion) {
            this.ganador = ganador;
            this.condicionVictoria = condicion;
            this.partidaTerminada = true;
        }

        public CondicionVictoria getCondicionVictoria() {
            return condicionVictoria;
        }

    public String seleccionarCartaMano(Carta carta) {
        Jugador actual = jugadorActual();
        if (carta == null || !actual.getMano().contains(carta)) {
            return "Esa carta no está en tu mano";
        }
        // Si es Básico, valida de inmediato si cabe en el campo
        if (carta instanceof PokemonBasico) {
            return actual.validarColocacion(carta);
        }
        // Si es Evolución, permite seleccionarla para elegir el Pokémon objetivo en el segundo clic
        return null;
    }

    public String seleccionarCartaMano(int indiceMano) {
        return seleccionarCartaMano(cartaEnMano(indiceMano));
    }

    public String jugarCartaEnCampo(Carta carta, boolean esPuestoActivo, Pokemon objetivo) {
            if (partidaTerminada) return "La partida ya termino.";
            Jugador actual = jugadorActual();

            // 1. Si es Evolución, requiere hacer clic sobre un Pokémon ya en juego
            if (carta instanceof PokemonEvolucion) {
                String error = actual.validarEvolucion(carta, objetivo);
                if (error != null) {
                    return error;
                }
                actual.evolucionar(carta, objetivo);
                ultimoEvento = "Evolución realizada: " + carta.getNombre();
                return null;
            }

            // 2. Si es Pokémon Básico, requiere hacer clic en un espacio vacío
            if (objetivo != null) {
                return "Ese espacio ya está ocupado";
            }
            if (esPuestoActivo && actual.getCampo().getPokemonActivo() != null) {
                return "Ya tienes un Pokémon activo";
            }
            if (!esPuestoActivo && actual.getCampo().getPokemonActivo() == null) {
                return "Primero coloca un Pokémon en el puesto Activo";
            }

            String error = actual.validarColocacion(carta);
            if (error != null) {
                return error;
            }
            actual.colocarPokemonEnJuego(carta);
            ultimoEvento = "Pokémon básico colocado: " + carta.getNombre();
            return null;
    }

    public String jugarCartaEnCampo(int indiceMano, boolean esPuestoActivo,
            boolean tieneObjetivo, boolean objetivoActivo, int indiceBanca) {
        Carta carta = cartaEnMano(indiceMano);
        Pokemon objetivo = tieneObjetivo ? pokemonEnUbicacion(!objetivoActivo, indiceBanca) : null;
        return jugarCartaEnCampo(carta, esPuestoActivo, objetivo);
    }

    public boolean puedeBajarBasico(Carta carta) {
        return !partidaTerminada && jugadorActual().validarColocacion(carta) == null;
    }

    public boolean puedeEvolucionar(Pokemon objetivo, Carta carta) {
        return !partidaTerminada && jugadorActual().validarEvolucion(carta, objetivo) == null;
    }

    public boolean puedeUnirEnergia(Pokemon objetivo) {
        Jugador j = jugadorActual();
        return !partidaTerminada && !j.isEnergiaUsadaEsteTurno()
            && j.getEnergiaDisponible() != null && esPokemonPropio(j, objetivo);
    }

    public boolean puedeUsarEntrenador(Entrenador entrenador, Pokemon objetivo) {
        Jugador j = jugadorActual();
        return !partidaTerminada && entrenador != null && j.getMano().contains(entrenador)
            && entrenador.puedeActivar(j) && (!entrenador.requiereObjetivoTablero() || esPokemonPropio(j, objetivo));
    }

    public boolean puedeRetirar(Pokemon elegido) {
        return validarRetirada() == null && elegido != null
            && jugadorActual().getCampo().getBanco().contains(elegido);
    }

    public boolean puedeAtacar(Ataque ataque) {
        Jugador j = jugadorActual();
        Pokemon activo = j.getCampo().getPokemonActivo();
        return !partidaTerminada && !esPrimerTurno() && activo != null && !j.isYaAtacoEsteTurno()
            && j.getCampo().getPokemonActivo().puedeAtacar(ataque)
            && j.getCampo().getPokemonActivo().getAtaques().contains(ataque);
    }

    public boolean puedeTerminarTurno() {
        return !partidaTerminada && jugadorActual().getCampo().getPokemonActivo() != null;
    }

    private boolean esPokemonPropio(Jugador jugador, Pokemon pokemon) {
        return pokemon != null && (jugador.getCampo().getPokemonActivo() == pokemon
            || jugador.getCampo().getBanco().contains(pokemon));
    }

    public List<EstadoJuego.Accion> obtenerAccionesDisponibles() {
        List<EstadoJuego.Accion> acciones = new ArrayList<>();
        if (partidaTerminada) return List.of();
        Jugador j = jugadorActual();
        if (j.getMano().stream().anyMatch(c -> puedeBajarBasico(c))) acciones.add(EstadoJuego.Accion.BAJAR_BASICO);
        if (j.getMano().stream().anyMatch(c -> c instanceof PokemonEvolucion e
                && (esPokemonPropio(j, j.getCampo().getPokemonActivo())
                    && puedeEvolucionar(j.getCampo().getPokemonActivo(), e)
                    || j.getCampo().getBanco().stream().anyMatch(p -> puedeEvolucionar(p, e)))))
            acciones.add(EstadoJuego.Accion.EVOLUCIONAR);
        if (j.getEnergiaDisponible() != null && !j.isEnergiaUsadaEsteTurno()
                && (j.getCampo().getPokemonActivo() != null || !j.getCampo().getBanco().isEmpty()))
            acciones.add(EstadoJuego.Accion.UNIR_ENERGIA);
        if (j.getMano().stream().anyMatch(c -> c instanceof Entrenador e && e.puedeActivar(j)))
            acciones.add(EstadoJuego.Accion.USAR_ENTRENADOR);
        if (validarRetirada() == null) acciones.add(EstadoJuego.Accion.RETIRAR);
        Pokemon activo = j.getCampo().getPokemonActivo();
        if (activo != null && !esPrimerTurno() && !j.isYaAtacoEsteTurno()
                && activo.getAtaques().stream().anyMatch(activo::puedeAtacar)) acciones.add(EstadoJuego.Accion.ATACAR);
        if (puedeTerminarTurno()) acciones.add(EstadoJuego.Accion.TERMINAR_TURNO);
        return List.copyOf(acciones);
    }

    public EstadoJuego obtenerEstadoJuego() {
        obtenerGanador();
        Jugador actual = jugadorActual(), rival = jugadorRival();
        return new EstadoJuego(turno, actual.getNombre(), actual.isEnergiaUsadaEsteTurno(),
            actual.isSoporteUsadoEsteTurno(), actual.isYaAtacoEsteTurno(),
            new EstadoJuego.JugadorVista(actual), new EstadoJuego.JugadorVista(rival),
            obtenerAccionesDisponibles(), ultimoEvento, partidaTerminada,
            ganador == null ? null : ganador.getNombre());
    }

    public Jugador rendirse() {
        if (partidaTerminada) {
            return ganador;
        }
        registrarVictoria(jugadorRival(), CondicionVictoria.RENDICION);
        return this.ganador;
    }

    public boolean isPartidaTerminada() {
        return partidaTerminada;
    }

    public Jugador getGanador() {
        return ganador;
    }

    private void cambiarTurno() {
        this.turno++;
    }

    public Jugador jugadorActual() {

        if (turno % 2 != 0) {
            return jugador1;
        }

        return jugador2;
    }

    public Jugador jugadorRival() {

        if ((turno % 2) != 0) {
            return jugador2;
        }

        return jugador1;
    }

    public Jugador getJugador1() {
        return jugador1;
    }

    public Jugador getJugador2() {
        return jugador2;
    }

    public int getTurno() {
        return turno;
    }

    public void restaurarTurno(int turno) throws EstadoJuegoInvalidoException {
        if (turno < 1) {
            throw new EstadoJuegoInvalidoException("El turno guardado debe ser 1 o mayor.");
        }
        this.turno = turno;
    }

}
