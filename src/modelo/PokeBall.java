package modelo;
public class PokeBall extends Objeto {

    public PokeBall() {
        super(
            "Poke Ball",
            "/Cartas_POCKETCG/Poke_Ball.png",
            "Busca un Pokemon basico y lo agrega a la mano",
            false
        );
    }

    @Override
    public Boolean puedeActivar(Jugador jugador) {
        return jugador != null;
    }

@Override
public String Activar(Jugador jugador, Pokemon objetivo) {

    if (!puedeActivar(jugador)) {
        return "No puedes activar " + getNombre() + " en este momento.";
    }

    Carta carta = jugador.getMazo().extraerPokemonBasico();
    if (carta == null) {
        return "No se encontro una carta basica.";
    }
    jugador.getMano().add(carta);
    jugador.getMazo().barajar();
    return null;
}
}
