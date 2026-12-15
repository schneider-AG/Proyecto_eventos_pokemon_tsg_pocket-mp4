package controlador;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.EstadoJuego;
import modelo.MotorJuego;
import modelo.Jugador;
import modelo.Mazo;
import modelo.ZonaEnergia;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.ArchivoNoEncontradoException;
import modelo.excepciones.CartaDesconocidaException;
import modelo.excepciones.EstadoJuegoInvalidoException;
import modelo.excepciones.MazoInvalidoException;
import modelo.excepciones.PersistenciaException;
import persistencia.PersistenciaPartida;
import persistencia.CargarPartida;
import persistencia.GuardarMazo;
import vista.VistaJuego;
import persistencia.CargarMazo;

/** Coordina las acciones del usuario y comunica a la vista snapshots de lectura. */
public class ControladorJuego {
    private final VistaJuego vista;
    private MotorJuego juego;
    private boolean finAnunciado;

    public ControladorJuego(VistaJuego vista) {
        if (vista == null) throw new IllegalArgumentException("La vista no puede ser null.");
        this.vista = vista;
    }

    public void inicializacion() { vista.iniciar(this); }

    public List<String> getNombresMazos() { return new CatalogoCartas().getNombreMazos(); }

    public void iniciarPartida(String nombre1, int mazo1, String nombre2, int mazo2) {
        try {
            CatalogoCartas catalogo = new CatalogoCartas();
            Mazo m1 = crearMazo(catalogo, mazo1);
            Mazo m2 = crearMazo(catalogo, mazo2);
            if (m1 == null || m2 == null) {
                vista.mostrarError("Selecciona un mazo válido para cada jugador.");
                return;
            }
            Jugador j1 = new Jugador(nombre1, m1, new ZonaEnergia(m1.getTiposEnergia()));
            Jugador j2 = new Jugador(nombre2, m2, new ZonaEnergia(m2.getTiposEnergia()));
            juego = new MotorJuego(j1, j2);
            finAnunciado = false;
            if (!juego.iniciarPartida()) {
                vista.mostrarError("No se pudo iniciar la partida.");
                return;
            }
        } catch (MazoInvalidoException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        } catch (EstadoJuegoInvalidoException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        } catch (IllegalArgumentException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        }
        actualizarVista();
    }


    public void guardarPartida() {
    if (juego == null) {
        vista.mostrarError("No hay una partida en curso para guardar.");
        return;
    }
    try {
        new PersistenciaPartida().guardar(juego);
        vista.mostrarMensaje("Partida guardada.");
    } catch (PersistenciaException ex) {
        vista.mostrarError(ex.getMessage());
    }
}

    public void cargarPartida() {
        MotorJuego cargado;                       // variable local
        try {
            cargado = new CargarPartida().cargar();
        } catch (ArchivoNoEncontradoException ex) {
            vista.mostrarError("No hay ninguna partida guardada.");
            return;
        } catch (ArchivoCorruptoException ex) {
            vista.mostrarError("El archivo está dañado: " + ex.getMessage());
            return;
        } catch (CartaDesconocidaException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        } catch (PersistenciaException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        } catch (MazoInvalidoException | EstadoJuegoInvalidoException ex) {
            vista.mostrarError("La partida guardada es inconsistente: " + ex.getMessage());
            return;
        }
        juego = cargado;                          // solo si todo salió bien
        finAnunciado = false;
        actualizarVista();
        if (juego.debeReemplazarActivo()) vista.solicitarReemplazoActivo();
    }

    public void actualizarVista() {
        if (juego == null) return;
        EstadoJuego estado = juego.obtenerEstadoJuego();
        vista.mostrarEstado(estado);
        anunciarFinSiCorresponde(estado);
    }

    public void pasarTurno() {
        if (!accionesDisponibles()) return;
        String error = juego.pasarTurno();
        if (error != null && !"FIN_PARTIDA".equals(error)) { vista.mostrarError(error); return; }
        actualizarVista();
        if (juego.isPartidaTerminada()) return;
        vista.mostrarCambioTurno(juego.jugadorActual().getNombre());
        revisarReemplazo();
    }

    public void rendirse() {
        if (!accionesDisponibles()) return;
        String nombre = juego.jugadorActual().getNombre();
        juego.rendirse();
        vista.mostrarMensaje(nombre + " se rindió.");
        actualizarVista();
    }

    public boolean seleccionarCartaMano(int indiceMano) {
        if (!accionesDisponibles()) return false;
        String error = juego.seleccionarCartaMano(indiceMano);
        if (error != null) { vista.mostrarError(error); return false; }
        return true;
    }

    public boolean jugarCartaEnCampo(int indiceMano, boolean enPuestoActivo,
            boolean tieneObjetivo, boolean objetivoActivo, int indiceBanca) {
        if (!accionesDisponibles()) return false;
        EstadoJuego.JugadorVista actual = juego.obtenerEstadoJuego().getJugador();
        String nombre = indiceMano >= 0 && indiceMano < actual.getMano().size()
            ? actual.getMano().get(indiceMano).getNombre() : "carta";
        String error = juego.jugarCartaEnCampo(indiceMano, enPuestoActivo,
            tieneObjetivo, objetivoActivo, indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje("Jugaste: " + nombre);
        actualizarVista();
        return true;
    }

    public boolean jugarEntrenador(int indiceMano, boolean tieneObjetivo,
            boolean objetivoActivo, int indiceBanca) {
        if (!accionesDisponibles()) return false;
        EstadoJuego estado = juego.obtenerEstadoJuego();
        EstadoJuego.CartaVista carta = cartaEnMano(estado, indiceMano);
        String nombre = carta == null ? "Entrenador" : carta.getNombre();
        EstadoJuego.PokemonVista objetivo = pokemonUbicado(estado.getJugador(),
            tieneObjetivo, objetivoActivo, indiceBanca);
        String error = juego.jugarEntrenador(indiceMano, tieneObjetivo, objetivoActivo, indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje(objetivo == null ? nombre + " usado." : nombre + " usado en " + objetivo.getNombre() + ".");
        actualizarVista();
        return true;
    }

    public boolean adjuntarEnergia(boolean objetivoActivo, int indiceBanca) {
        if (!accionesDisponibles()) return false;
        EstadoJuego estado = juego.obtenerEstadoJuego();
        EstadoJuego.PokemonVista objetivo = pokemonUbicado(estado.getJugador(), true, objetivoActivo, indiceBanca);
        String error = juego.adjuntarEnergia(objetivoActivo, indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje("Energía adjuntada a " + (objetivo == null ? "Pokémon" : objetivo.getNombre()) + ".");
        actualizarVista();
        return true;
    }

    public void atacar(int indiceAtaque) {
        if (!accionesDisponibles()) return;
        String resultado;
        try {
            resultado = juego.atacar(indiceAtaque);
        } catch (AccionNoPermitidaException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        } catch (EstadoJuegoInvalidoException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        }
        if (resultado != null && !"FIN_PARTIDA".equals(resultado)) { vista.mostrarError(resultado); return; }
        vista.mostrarMensaje("Ataque realizado.");
        actualizarVista();
        if (juego.isPartidaTerminada()) return;
        vista.mostrarCambioTurno(juego.jugadorActual().getNombre());
        revisarReemplazo();
    }

    public void iniciarRetirada() {
        if (!accionesDisponibles()) return;
        String error = juego.validarRetirada();
        if (error != null) { vista.mostrarError(error); return; }
        vista.solicitarRetirada();
    }

    public boolean retirar(int indiceBanca) {
        if (!accionesDisponibles()) return false;
        EstadoJuego.PokemonVista elegido = pokemonUbicado(juego.obtenerEstadoJuego().getJugador(), true, false, indiceBanca);
        String error = juego.retirarDeBanca(indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje((elegido == null ? "Pokémon" : elegido.getNombre()) + " entra al puesto Activo por retirada.");
        actualizarVista();
        return true;
    }

    private void revisarReemplazo() {
        if (juego.debeReemplazarActivo()) vista.solicitarReemplazoActivo();
    }

    public boolean elegirReemplazo(int indiceBanca) {
        if (!accionesDisponibles()) return false;
        EstadoJuego.PokemonVista elegido = pokemonUbicado(juego.obtenerEstadoJuego().getJugador(), true, false, indiceBanca);
        String error = juego.elegirReemplazo(indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje((elegido == null ? "Pokémon" : elegido.getNombre()) + " sube desde la banca al puesto Activo.");
        actualizarVista();
        return true;
    }

    public boolean terminarPartida() {
        return juego != null && anunciarFinSiCorresponde(juego.obtenerEstadoJuego());
    }

    private boolean accionesDisponibles() {
        if (juego == null) {
            vista.mostrarError("La partida todavía no ha comenzado.");
            return false;
        }
        EstadoJuego estado = juego.obtenerEstadoJuego();
        if (estado.isJuegoTerminado()) {
            anunciarFinSiCorresponde(estado);
            return false;
        }
        return true;
    }

    private boolean anunciarFinSiCorresponde(EstadoJuego estado) {
        if (!estado.isJuegoTerminado()) return false;
        if (!finAnunciado && estado.getGanador() != null) {
            String motivo = juego.getCondicionVictoria() == null
                ? estado.getUltimoEvento() : juego.getCondicionVictoria().getDescripcion();
            vista.anunciarGanador(estado.getGanador(), motivo);
            finAnunciado = true;
        }
        return true;
    }

    private EstadoJuego.CartaVista cartaEnMano(EstadoJuego estado, int indice) {
        var mano = estado.getJugador().getMano();
        return indice >= 0 && indice < mano.size() ? mano.get(indice) : null;
    }

    private EstadoJuego.PokemonVista pokemonUbicado(EstadoJuego.JugadorVista jugador,
            boolean tieneObjetivo, boolean activo, int indiceBanca) {
        if (!tieneObjetivo) return null;
        if (activo) return jugador.getActivo();
        var banca = jugador.getBanca();
        return indiceBanca >= 0 && indiceBanca < banca.size() ? banca.get(indiceBanca) : null;
    }

public List<EstadoJuego.CartaVista> getCatalogoCartas() {
    List<Carta> todas = new CatalogoCartas().getTodasLasCartas();
    List<EstadoJuego.CartaVista> vistas = new ArrayList<>();
    for (int i = 0; i < todas.size(); i++) {
        vistas.add(new EstadoJuego.CartaVista(todas.get(i), i));
    }
    return vistas;
}

/** Devuelve null si el mazo es válido, o el mensaje de error (mismo patrón del resto del proyecto). */
    public String guardarMazoPersonalizado(List<String> nombres) {
        try {
            CatalogoCartas catalogoCartas = new CatalogoCartas();
            Mazo nuevoMazo = catalogoCartas.crearMazoPersonalizado(nombres);
            GuardarMazo persistencia = new GuardarMazo();
            persistencia.guardarMazo(nuevoMazo);

            return null;
        } catch (MazoInvalidoException | PersistenciaException | IOException ex) {
            return ex.getMessage();
        }
    }

    private Mazo crearMazo(CatalogoCartas catalogo, int opcion) throws MazoInvalidoException {
            if (opcion == 4) {
                try {
                    CargarMazo persistencia = new CargarMazo();
                    List<String> nombres = persistencia.leerMazo();

                    if (nombres == null || nombres.isEmpty()) {
                        throw new MazoInvalidoException("Aún no has creado un mazo personalizado.");
                    }

                    return catalogo.crearMazoPersonalizado(nombres);

                } catch (PersistenciaException ex) {
                    throw new MazoInvalidoException("Aún no has creado un mazo personalizado.");
                }
            }
            return catalogo.crearMazoPredefinido(opcion);
        }
    }