import java.awt.GraphicsEnvironment;
import java.util.Scanner;
import javax.swing.SwingUtilities;

import controlador.ControladorJuego;
import vista.VistaConsola;
import vista.VistaGUI;
import vista.VistaJuego;

/** Punto de entrada: selecciona una vista y la conecta al controlador común. */
public final class App {
    private App() { }

    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            int modo = seleccionarModo(entrada);
            if (modo == 1) {
                iniciar(new VistaConsola(entrada));
            } else if (modo == 2) {
                if (GraphicsEnvironment.isHeadless()) {
                    System.out.println("No hay una pantalla disponible para iniciar la GUI.");
                    return;
                }
                // La vista y sus componentes Swing se crean en el hilo de eventos.
                SwingUtilities.invokeLater(() -> iniciar(new VistaGUI()));
            }
        }
    }

    private static int seleccionarModo(Scanner entrada) {
        while (true) {
            System.out.println("=== Pokémon TCG Pocket ===");
            System.out.println("1. Consola");
            System.out.println("2. Interfaz gráfica (GUI)");
            System.out.println("0. Salir");
            System.out.print("Selecciona el modo: ");

            if (!entrada.hasNextLine()) return 0;
            String opcion = entrada.nextLine().trim();
            switch (opcion) {
                case "1":
                    return 1;
                case "2":
                    return 2;
                case "0":
                case "q":
                case "Q":
                    return 0;
                default:
                    System.out.println("Opción inválida. Escribe 1, 2 o 0.");
            }
        }
    }

    private static void iniciar(VistaJuego vista) {
        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.inicializacion();
    }
}
