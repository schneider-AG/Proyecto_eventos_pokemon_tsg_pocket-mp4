package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import controlador.ControladorJuego;
import modelo.EstadoJuego;
import modelo.Mazo;

@SuppressWarnings({"serial", "this-escape"})
public class EditorMazo extends JDialog {

    private static final int ANCHO_CARTA = 100;
    private static final int ALTO_CARTA = 135;

    private final ControladorJuego controlador;
    // Nombre -> carta: acceso directo a la carta a partir del nombre guardado en el mazo.
    private final Map<String, EstadoJuego.CartaVista> catalogo = new LinkedHashMap<>();
    private final List<String> nombresMazo = new ArrayList<>();

    private final JPanel panelCatalogo = new JPanel(new GridLayout(0, 5, 8, 8));
    private final JPanel panelMazo = new JPanel(new GridLayout(0, 5, 8, 8));
    private JScrollPane scrollMazo;
    private final JLabel lblContador = new JLabel("", SwingConstants.CENTER);

    public EditorMazo(ControladorJuego controlador, JFrame padre) {
        super(padre, "Editor de mazo", true);
        this.controlador = controlador;
        for (EstadoJuego.CartaVista carta : controlador.getCatalogoCartas()) {
            catalogo.put(carta.getNombre(), carta);
        }
        construirInterfaz();
        llenarCatalogo();
        actualizarMazo();
        setSize(1200, 700);
        setLocationRelativeTo(padre);
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(10, 10));

        JLabel tituloCatalogo = new JLabel("Cartas disponibles (Haz clic en la carta para agregarla)", SwingConstants.CENTER);
        tituloCatalogo.setFont(new Font("SansSerif", Font.BOLD, 14));
        JScrollPane scrollCatalogo = new JScrollPane(envolver(panelCatalogo));
        JPanel izquierda = new JPanel(new BorderLayout(0, 6));
        izquierda.add(tituloCatalogo, BorderLayout.NORTH);
        izquierda.add(scrollCatalogo, BorderLayout.CENTER);

        lblContador.setFont(new Font("SansSerif", Font.BOLD, 14));
        scrollMazo = new JScrollPane(envolver(panelMazo));
        scrollMazo.setBorder(BorderFactory.createTitledBorder("Tu mazo (Haz clic en la carta para quitarla)"));
        JPanel derecha = new JPanel(new BorderLayout(0, 6));
        derecha.add(lblContador, BorderLayout.NORTH);
        derecha.add(scrollMazo, BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        centro.add(izquierda);
        centro.add(derecha);
        add(centro, BorderLayout.CENTER);

        JButton guardar = new JButton("Guardar mazo");
        JButton limpiar = new JButton("Limpiar");
        JButton cancelar = new JButton("Cancelar");
        guardar.addActionListener(e -> guardar());
        limpiar.addActionListener(e -> { nombresMazo.clear(); actualizarMazo(); });
        cancelar.addActionListener(e -> dispose());

        JPanel pie = new JPanel();
        pie.add(guardar);
        pie.add(limpiar);
        pie.add(cancelar);
        add(pie, BorderLayout.SOUTH);
    }

    /** Evita que GridLayout estire las cartas cuando hay pocas filas. */
    private JPanel envolver(JPanel grilla) {
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(grilla, BorderLayout.NORTH);
        return envoltorio;
    }

    private void llenarCatalogo() {
        for (EstadoJuego.CartaVista carta : catalogo.values()) {
            panelCatalogo.add(crearCarta(carta, true));
        }
    }

    private void actualizarMazo() {
        panelMazo.removeAll();
        for (String nombre : nombresMazo) {
            panelMazo.add(crearCarta(catalogo.get(nombre), false));
        }
        lblContador.setText("Mazo: " + nombresMazo.size() + " / " + Mazo.TAMANO);
        panelMazo.revalidate();
        panelMazo.repaint();
    }

    private PokemonPanel crearCarta(EstadoJuego.CartaVista carta, boolean enCatalogo) {
        PokemonPanel panel = new PokemonPanel(true);
        panel.mostrarCartaVista(carta);
        panel.setPreferredSize(new Dimension(ANCHO_CARTA, ALTO_CARTA));
        panel.addMouseListener(oyente(carta.getNombre(), enCatalogo));
        return panel;
    }

    private MouseAdapter oyente(String nombre, boolean enCatalogo) {
        return new MouseAdapter() {
            // Soltar el mouse: si se suelta sobre el panel del mazo (o fuera, según el origen).
            @Override
            public void mouseReleased(MouseEvent e) {
                Component origen = (Component) e.getSource();
                Point punto = SwingUtilities.convertPoint(origen, e.getPoint(), scrollMazo);
                boolean sobreMazo = scrollMazo.contains(punto);
                if (enCatalogo && sobreMazo) {
                    agregar(nombre);
                } else if (!enCatalogo && !sobreMazo) {
                    quitar(nombre);
                }
            }

            // Alternativa sin arrastrar: un clic agrega o quita.
            @Override
            public void mouseClicked(MouseEvent e) {
                if (enCatalogo) agregar(nombre); else quitar(nombre);
            }
        };
    }

    private void agregar(String nombre) {
        if (nombresMazo.size() >= Mazo.TAMANO) {
            JOptionPane.showMessageDialog(this, "El mazo ya tiene " + Mazo.TAMANO + " cartas.");
            return;
        }
        nombresMazo.add(nombre);
        actualizarMazo();
    }

    private void quitar(String nombre) {
        nombresMazo.remove(nombre); // quita solo una copia
        actualizarMazo();
    }

    private void guardar() {
        String error = controlador.guardarMazoPersonalizado(nombresMazo);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Mazo inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Mazo guardado. Elígelo como \"Mazo personalizado\".");
        dispose();
    }
}