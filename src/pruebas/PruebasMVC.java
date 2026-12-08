package pruebas;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import controlador.ControladorJuego;
import modelo.EstadoJuego;
import vista.VistaConsola;
import vista.VistaJuego;

/**
 * Pruebas del MP3 solo con Java SE (sin JUnit).
 * Ejecutar desde la raíz del repositorio: java -cp out pruebas.PruebasMVC
 */
public final class PruebasMVC {
    private static int aprobadas;
    private static int fallidas;

    private PruebasMVC() { }

    /** Vista de prueba: registra lo que el controlador le pide, sin consola ni GUI. */
    private static final class VistaFalsa implements VistaJuego {
        ControladorJuego controlador;
        final List<EstadoJuego> estados = new ArrayList<>();
        final List<String> mensajes = new ArrayList<>();
        final List<String> errores = new ArrayList<>();
        final List<String> cambiosTurno = new ArrayList<>();
        String ganador;

        @Override public void iniciar(ControladorJuego c) { controlador = c; }
        @Override public void mostrarEstado(EstadoJuego e) { estados.add(e); }
        @Override public void mostrarCambioTurno(String n) { cambiosTurno.add(n); }
        @Override public void mostrarMensaje(String m) { mensajes.add(m); }
        @Override public void mostrarError(String e) { errores.add(e); }
        @Override public void solicitarRetirada() { }
        @Override public void solicitarReemplazoActivo() { }
        @Override public void anunciarGanador(String n, String t) { ganador = n; }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("=== Pruebas MVC ===");
        modeloSinEntradaSalidaNiGUI();
        controladorSoloConoceLaInterfaz();
        controladorFuncionaConCualquierVista();
        accionesAntesDeIniciarSeRechazan();
        mazoInvalidoMuestraError();
        pasarTurnoPideAVistaCambioOError();
        vistaConsolaConEntradaSimulada();
        System.out.printf("%nResultado: %d aprobadas, %d fallidas%n", aprobadas, fallidas);
        if (fallidas > 0) System.exit(1);
    }

    // ---------- Pruebas estáticas (rúbrica: separación del modelo / interfaz común) ----------

    private static void modeloSinEntradaSalidaNiGUI() throws IOException {
        String[] prohibidos = { "System.out", "System.err", "System.in", "Scanner",
            "javax.swing", "java.awt", "javafx" };
        boolean limpio = true;
        for (Path p : archivosJava(Path.of("src", "modelo"))) {
            String codigo = Files.readString(p);
            for (String token : prohibidos) {
                if (codigo.contains(token)) {
                    limpio = false;
                    System.out.println("   -> " + p + " contiene '" + token + "'");
                }
            }
        }
        verificar("El modelo no tiene System.out/Scanner/Swing/AWT", limpio);
    }

    private static void controladorSoloConoceLaInterfaz() throws IOException {
        Path controlador = archivosJava(Path.of("src")).stream()
            .filter(p -> p.getFileName().toString().equals("ControladorJuego.java"))
            .findFirst().orElse(null);
        verificar("Existe ControladorJuego.java", controlador != null);
        if (controlador == null) return;

        String codigo = Files.readString(controlador);
        verificar("El controlador no menciona VistaConsola ni VistaGUI",
            !codigo.contains("VistaConsola") && !codigo.contains("VistaGUI"));
        verificar("El controlador no importa Swing/AWT",
            !codigo.contains("javax.swing") && !codigo.contains("java.awt"));

        Matcher m = Pattern.compile("import vista\\.(\\w+);").matcher(codigo);
        boolean soloInterfaz = true;
        while (m.find()) {
            if (!m.group(1).equals("VistaJuego")) soloInterfaz = false;
        }
        verificar("Del paquete vista el controlador solo importa VistaJuego", soloInterfaz);
    }

    // ---------- Pruebas dinámicas con una vista falsa ----------

    private static void controladorFuncionaConCualquierVista() {
        VistaFalsa vista = new VistaFalsa();
        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.inicializacion();
        verificar("inicializacion() le entrega el controlador a la vista", vista.controlador == controlador);

        controlador.iniciarPartida("Ash", 1, "Gary", 2);
        verificar("iniciarPartida no produce errores", vista.errores.isEmpty());
        verificar("Tras iniciar, el controlador le pide a la vista mostrar el estado", !vista.estados.isEmpty());
        if (vista.estados.isEmpty()) return;

        EstadoJuego estado = vista.estados.get(vista.estados.size() - 1);
        verificar("El estado trae a los dos jugadores",
            "Ash".equals(estado.getJugador().getNombre()) && "Gary".equals(estado.getOponente().getNombre())
            || "Gary".equals(estado.getJugador().getNombre()) && "Ash".equals(estado.getOponente().getNombre()));
        verificar("El jugador actual tiene cartas en la mano", !estado.getJugador().getMano().isEmpty());
        verificar("La partida no arranca terminada", !estado.isJuegoTerminado());
    }

    private static void accionesAntesDeIniciarSeRechazan() {
        VistaFalsa vista = new VistaFalsa();
        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.atacar(0);
        controlador.pasarTurno();
        verificar("Acciones antes de iniciar se rechazan con mensaje de error", vista.errores.size() == 2);
    }

    private static void mazoInvalidoMuestraError() {
        VistaFalsa vista = new VistaFalsa();
        ControladorJuego controlador = new ControladorJuego(vista);
        try {
            controlador.iniciarPartida("Ash", 0, "Gary", 1);
            verificar("Mazo inexistente: la vista recibe un error (sin excepción)", !vista.errores.isEmpty());
        } catch (RuntimeException ex) {
            verificar("Mazo inexistente: la vista recibe un error (sin excepción) -> " + ex.getClass().getSimpleName(), false);
        }
    }

    private static void pasarTurnoPideAVistaCambioOError() {
        VistaFalsa vista = new VistaFalsa();
        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.iniciarPartida("Ash", 1, "Gary", 2);
        controlador.pasarTurno();
        verificar("pasarTurno responde con cambio de turno o con un error explicado",
            !vista.cambiosTurno.isEmpty() || !vista.errores.isEmpty());
    }

    // ---------- Misma lógica, vista real de consola ----------

    private static void vistaConsolaConEntradaSimulada() {
        PrintStream original = System.out;
        ByteArrayOutputStream captura = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captura, true, "UTF-8"));
            // nombre1, mazo1, nombre2, mazo2, acción 0 (salir)
            Scanner entrada = new Scanner("Ash\n1\nGary\n2\n0\n");
            new ControladorJuego(new VistaConsola(entrada)).inicializacion();
            System.setOut(original);
            verificar("VistaConsola + el mismo controlador arrancan y salen sin excepción", true);
            verificar("VistaConsola imprime algo en consola", captura.size() > 0);
        } catch (Exception ex) {
            System.setOut(original);
            verificar("VistaConsola + el mismo controlador arrancan sin excepción -> " + ex, false);
        }
    }

    // ---------- Utilidades ----------

    private static List<Path> archivosJava(Path raiz) throws IOException {
        try (Stream<Path> s = Files.walk(raiz)) {
            return s.filter(p -> p.toString().endsWith(".java")).toList();
        }
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) { aprobadas++; System.out.println("[OK]    " + nombre); }
        else { fallidas++; System.out.println("[FALLA] " + nombre); }
    }
}
