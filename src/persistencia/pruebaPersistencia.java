import modelo.CatalogoCartas;
import modelo.Mazo;
import modelo.ZonaEnergia;
import modelo.Jugador;
import modelo.MotorJuego;


public static void main(String[] args) throws Exception {
    CatalogoCartas catalogo = new CatalogoCartas();
    Mazo m1 = catalogo.crearMazoPredefinido(1);
    Mazo m2 = catalogo.crearMazoPredefinido(3);
    Jugador j1 = new Jugador("Ash", m1, new ZonaEnergia(m1.getTiposEnergia()));
    Jugador j2 = new Jugador("Gary", m2, new ZonaEnergia(m2.getTiposEnergia()));
    MotorJuego juego = new MotorJuego(j1, j2);
    juego.iniciarPartida();

    new PersistenciaPartida().guardar(juego);
    System.out.println("Guardado. Abre datos/partidas/partida.txt");
}
