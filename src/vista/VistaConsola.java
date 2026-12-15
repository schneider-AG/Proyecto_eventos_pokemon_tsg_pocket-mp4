package vista;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import controlador.ControladorJuego;
import modelo.EstadoJuego;
import modelo.Mazo;

/** Vista de texto que solo consume snapshots y envía acciones al controlador. */
public final class VistaConsola implements VistaJuego {
    private final Scanner entrada;
    private ControladorJuego controlador;
    private EstadoJuego estado;
    private boolean partidaEnCurso;

    public VistaConsola() {
        this(new Scanner(System.in));
    }

    public VistaConsola(Scanner entrada) {
        if (entrada == null) throw new IllegalArgumentException("La entrada no puede ser null.");
        this.entrada = entrada;
    }

    @Override
    public void iniciar(ControladorJuego controlador) {

        this.controlador = controlador;
        do {
            System.out.println("\n=== POCKET TCG (Consola) ===");
            System.out.println("1. Nueva partida");
            System.out.println("2. Crear mazo personalizado");
            System.out.println("3. Cargar partida");
            System.out.println("0. Salir");
            int opcionMenu = leerEntero("Opción: ", 0, 3);
            if (opcionMenu <= 0) return;

            if (opcionMenu == 2) {
                crearMazoPersonalizado();
                continue; // Vuelve al menú principal al terminar de guardar
            }

            estado = null;
            if (opcionMenu == 3) {
                controlador.cargarPartida();
                partidaEnCurso = estado != null && !estado.isJuegoTerminado();
                if (estado == null) continue; // La carga falló; vuelve al menú inicial.
            } else {
                System.out.println("=== Nueva partida ===");
                String nombre1 = leerTexto("Nombre del jugador 1 (Q para cancelar): ");
                if (nombre1 == null) continue;
                int mazo1 = elegirMazo("Jugador 1");
                if (mazo1 < 1) continue;
                String nombre2 = leerTexto("Nombre del jugador 2 (Q para cancelar): ");
                if (nombre2 == null) continue;
                int mazo2 = elegirMazo("Jugador 2");
                if (mazo2 < 1) continue;

                controlador.iniciarPartida(nombre1, mazo1, nombre2, mazo2);
                partidaEnCurso = estado != null && !estado.isJuegoTerminado();
                if (!partidaEnCurso) continue;
            }

        while (partidaEnCurso && entrada.hasNextLine()) {
            mostrarMenuAcciones();
            int accion = leerEntero("Acción: ", 0, 8);
            if (accion <= 0) return;
            ejecutarAccion(accion);
        }
    }while (entrada.hasNextLine());
    }

    private int elegirMazo(String jugador) {
        List<String> mazos = controlador.getNombresMazos();
        System.out.println(jugador + ", elige mazo (Q para cancelar):");
        for (int i = 0; i < mazos.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, mazos.get(i));
        }
        return leerEntero("Mazo: ", 1, mazos.size());
    }

    private void mostrarMenuAcciones() {
        System.out.println("\nAcciones: 1 jugar carta | 2 unir energía | 3 atacar | 4 retirar | 5 pasar turno | 6 rendirse | 7 Guardar | 8 Cargar |0 salir");
        if (estado != null) System.out.println("Acciones que permite el modelo: " + estado.getAccionesDisponibles());
    }

    

    private void ejecutarAccion(int accion) {
        switch (accion) {
            case 1 -> jugarCarta();
            case 2 -> unirEnergia();
            case 3 -> atacar();
            case 4 -> retirar();
            case 5 -> controlador.pasarTurno();
            case 6 -> controlador.rendirse();
            case 7 -> controlador.guardarPartida();
            case 8 -> controlador.cargarPartida();
            default -> mostrarError("Acción inválida.");
        }
    }

    private void jugarCarta() {
        if (!hayEstado()) return;
        List<EstadoJuego.CartaVista> mano = estado.getJugador().getMano();
        if (mano.isEmpty()) { mostrarError("No tienes cartas en la mano."); return; }
        for (EstadoJuego.CartaVista carta : mano) {
            System.out.printf("%d. %s (%s)%n", carta.getIndiceMano(), carta.getNombre(), carta.getTipo());
        }
        int indice = leerEntero("Carta (Q para cancelar): ", 0, mano.size() - 1);
        if (indice < 0) return;
        EstadoJuego.CartaVista carta = mano.get(indice);

        if (carta.getTipo() == EstadoJuego.TipoCarta.ENTRENADOR) {
            Objetivo objetivo = carta.requiereObjetivo() ? elegirObjetivo() : null;
            if (carta.requiereObjetivo() && objetivo == null) return;
            controlador.jugarEntrenador(indice, objetivo != null,
                objetivo != null && objetivo.activo(), objetivo == null ? -1 : objetivo.indiceBanca());
            return;
        }

        if (carta.getTipo() == EstadoJuego.TipoCarta.POKEMON_BASICO) {
            int puesto = leerEntero("Puesto: 1 activo, 2 banca (Q para cancelar): ", 1, 2);
            if (puesto < 1) return;
            if (!controlador.seleccionarCartaMano(indice)) return;
            controlador.jugarCartaEnCampo(indice, puesto == 1, false, false, -1);
            return;
        }

        if (carta.getTipo() == EstadoJuego.TipoCarta.EVOLUCION) {
            controlador.seleccionarCartaMano(indice);
            Objetivo objetivo = elegirObjetivo();
            if (objetivo != null) {
                controlador.jugarCartaEnCampo(indice, false, true, objetivo.activo(), objetivo.indiceBanca());
            }
            return;
        }
        mostrarError("Ese tipo de carta no se puede jugar.");
    }

    private void unirEnergia() {
        Objetivo objetivo = elegirObjetivo();
        if (objetivo != null) controlador.adjuntarEnergia(objetivo.activo(), objetivo.indiceBanca());
    }

    private void atacar() {
        if (!hayEstado()) return;
        EstadoJuego.PokemonVista activo = estado.getJugador().getActivo();
        if (activo == null) { mostrarError("No tienes Pokémon activo."); return; }
        List<EstadoJuego.AtaqueVista> ataques = activo.getAtaques();
        for (int i = 0; i < ataques.size(); i++) {
            System.out.printf("%d. %s%n", i, ataques.get(i).getNombre());
        }
        if (ataques.isEmpty()) { mostrarError("El Pokémon activo no tiene ataques."); return; }
        int indice = leerEntero("Ataque (Q para cancelar): ", 0, ataques.size() - 1);
        if (indice >= 0) controlador.atacar(indice);
    }

    private void retirar() {
        if (!hayEstado() || estado.getJugador().getBanca().isEmpty()) {
            mostrarError("No tienes Pokémon en la banca.");
            return;
        }
        controlador.iniciarRetirada();
        int indice = elegirIndiceBanca("Pokémon para retirar: ");
        if (indice >= 0) controlador.retirar(indice);
    }

    private Objetivo elegirObjetivo() {
        if (!hayEstado()) return null;
        EstadoJuego.JugadorVista jugador = estado.getJugador();
        boolean activoDisponible = jugador.getActivo() != null;
        boolean bancaDisponible = !jugador.getBanca().isEmpty();
        if (!activoDisponible && !bancaDisponible) {
            mostrarError("No tienes Pokémon en juego.");
            return null;
        }
        if (activoDisponible && !bancaDisponible) return new Objetivo(true, -1);
        if (!activoDisponible) {
            int indice = elegirIndiceBanca("Pokémon objetivo: ");
            return indice < 0 ? null : new Objetivo(false, indice);
        }
        System.out.println((activoDisponible ? "1. Activo" : "")
            + (activoDisponible && bancaDisponible ? " | " : "")
            + (bancaDisponible ? "2. Banca" : ""));
        int opcion = leerEntero("Objetivo (Q para cancelar): ", 1, 2);
        if (opcion < 0) return null;
        if (opcion == 1 && activoDisponible) return new Objetivo(true, -1);
        if (opcion == 2 && bancaDisponible) {
            int indice = elegirIndiceBanca("Pokémon objetivo: ");
            return indice < 0 ? null : new Objetivo(false, indice);
        }
        return null;
    }

    private int elegirIndiceBanca(String mensaje) {
        List<EstadoJuego.PokemonVista> banca = estado.getJugador().getBanca();
        for (int i = 0; i < banca.size(); i++) System.out.printf("%d. %s%n", i, banca.get(i).getNombre());
        return leerEntero(mensaje, 0, banca.size() - 1);
    }

    private boolean hayEstado() {
        if (estado != null) return true;
        mostrarError("La partida todavía no está iniciada.");
        return false;
    }

    private void crearMazoPersonalizado() {
        List<EstadoJuego.CartaVista> catalogo = controlador.getCatalogoCartas();
        List<String> nombresSeleccionados = new ArrayList<>();

        System.out.println("\n--- CATALOGO DE CARTAS ---");
        for (int i = 0; i < catalogo.size(); i++) {
            System.out.println((i + 1) + ". " + catalogo.get(i).getNombre());
        }

        System.out.println("\nIngresa el número de la carta para agregarla (0 para guardar y salir):");
        while (nombresSeleccionados.size() < Mazo.TAMANO) {
            int opcion = leerEntero("Carta (" + nombresSeleccionados.size() + "/" + Mazo.TAMANO + "): ", 0, catalogo.size());

            if (opcion == 0) {
                break;
            }
            if (opcion >= 1 && opcion <= catalogo.size()) {
                String nombreCarta = catalogo.get(opcion - 1).getNombre();
                nombresSeleccionados.add(nombreCarta);
                System.out.println("Agregada: " + nombreCarta);
            } else {
                System.out.println("Número inválido.");
            }
        }

        // Reutiliza exactamente el mismo método del controlador que usa la GUI
        String error = controlador.guardarMazoPersonalizado(nombresSeleccionados);
        if (error != null) {
            System.out.println("Error al guardar el mazo: " + error);
        } else {
            System.out.println("¡Mazo personalizado guardado exitosamente!");
        }
    }

    private String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!entrada.hasNextLine()) return null;
            String valor = entrada.nextLine().trim();
            if (valor.equalsIgnoreCase("q")) return null;
            if (!valor.isEmpty()) return valor;
            mostrarError("El valor no puede estar vacío.");
        }
    }

    private int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            if (!entrada.hasNextLine()) return -1;
            String texto = entrada.nextLine().trim();
            if (texto.equalsIgnoreCase("q")) return -1;
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException ignored) {
                // Repetir la solicitud ante entradas no numéricas.
            }
            mostrarError("Escribe un número entre " + minimo + " y " + maximo + ".");
        }
    }

    @Override
    public void mostrarEstado(EstadoJuego estado) {
        this.estado = estado;
        EstadoJuego.JugadorVista propio = estado.getJugador();
        EstadoJuego.JugadorVista rival = estado.getOponente();
        System.out.printf("\nTurno %d: %s%n", estado.getNumeroTurno(), estado.getJugadorActivo());
        mostrarJugador(propio);
        mostrarJugador(rival);
    }

    private void mostrarJugador(EstadoJuego.JugadorVista jugador) {
        System.out.printf("%s | premios %d/%d | mazo %d | energía %s%n",
            jugador.getNombre(), jugador.getPuntos(), jugador.getPuntosMeta(),
            jugador.getCartasEnMazo(), jugador.getEnergiaDisponible());
        System.out.println("  Activo: " + (jugador.getActivo() == null ? "(vacío)" : jugador.getActivo().getNombre()));
        System.out.println("  Banca: " + jugador.getBanca().stream().map(EstadoJuego.PokemonVista::getNombre).toList());
        System.out.println("  Mano: " + jugador.getMano().stream().map(EstadoJuego.CartaVista::getNombre).toList());
    }

    @Override public void mostrarCambioTurno(String nombre) { mostrarMensaje("Ahora juega " + nombre + "."); }
    @Override public void mostrarMensaje(String mensaje) { System.out.println(mensaje); }
    @Override public void mostrarError(String error) { System.out.println("Error: " + error); }
    @Override public void solicitarRetirada() { mostrarMensaje("Elige un Pokémon de la banca para retirarlo."); }
    @Override public void solicitarReemplazoActivo() {
        if (estado == null || estado.getJugador().getBanca().isEmpty()) return;
        mostrarMensaje("Elige un Pokémon de la banca para reemplazar al activo.");
        int indice = elegirIndiceBanca("Pokémon que sube al puesto activo: ");
        if (indice >= 0) controlador.elegirReemplazo(indice);
    }
    @Override public void anunciarGanador(String ganador, String texto) {
        mostrarMensaje("Ganador: " + ganador + " — " + texto);
        partidaEnCurso = false;
    }

    private record Objetivo(boolean activo, int indiceBanca) { }
}
