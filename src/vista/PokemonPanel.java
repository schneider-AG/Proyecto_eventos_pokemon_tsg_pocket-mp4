package vista;

import modelo.TipoEnergia;
import modelo.EstadoJuego;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;



@SuppressWarnings({"serial", "this-escape"})
public class PokemonPanel extends JPanel {

    private EstadoJuego.CartaVista cartaVista;
    private EstadoJuego.PokemonVista pokemonVista;

    private static final int ALTO_BARRA = 14;
    private static final int ESPACIO = 2;
    private final List<TipoEnergia> tiposEnPanel = new ArrayList<>();
    private final List<JLabel> labelsEnergia = new ArrayList<>();
    private Image imagenFondo;
    
    public EstadoJuego.CartaVista getCartaVista() { return cartaVista; }
    public EstadoJuego.PokemonVista getPokemonVista() { return pokemonVista; }

    /**
     * Creates new form NewJPanel
     */
    public PokemonPanel(boolean modoMano) {
        initComponents();
        setOpaque(true);
        mostrarImagenYLimpiar(null);
    }

    /** Panel (centrado) donde se agregan los labels de energía. */
    public JPanel getPanelEnergia() {
        return panelEnergia;
    }

    /**
     * Lado de cada label de energía: cuadrado, que quepan 3 en una fila y que
     * entre en el alto que la cuadrícula le dio al panel.
     */
    public int getLadoEnergia(int cantidad) {
        int columnas = (Math.max(3, cantidad));

        int anchoDisponible;
        if (panelEnergia.getWidth() > 0) {
            anchoDisponible = panelEnergia.getWidth();
        } else {
            anchoDisponible = getPreferredSize().width - 4;
        }

        int porAlto;
        if (panelEnergia.getHeight() > 0) {
            porAlto = panelEnergia.getHeight() - 2;
        } else {
            porAlto = 20;
        }

        int porAncho = (anchoDisponible - (columnas + 1) * ESPACIO) / columnas;
        return Math.max(10, Math.min(porAncho, porAlto));
    }

    @Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (imagenFondo != null) {
        g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
    }
}

public void setImagen(ImageIcon icono) {
    if (icono != null) {
        this.imagenFondo = icono.getImage();
    } else {
        this.imagenFondo = null;
    }
    repaint();
}
                       
    private void initComponents() {

        barraPs = new javax.swing.JProgressBar();
        panelEnergia = new JPanel();

        setPreferredSize(new Dimension(100, 140));
        setLayout(new BorderLayout());


        panelEnergia.setOpaque(false);
        panelEnergia.setLayout(new FlowLayout(FlowLayout.CENTER, ESPACIO, 1));

        barraPs.setBackground(new Color(0, 204, 51));
        barraPs.setPreferredSize(new Dimension(0, ALTO_BARRA));
    
        JPanel panelInferior = new JPanel(new BorderLayout(0, 2));
        panelInferior.setOpaque(false);
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 2));
        panelInferior.add(panelEnergia, BorderLayout.NORTH);
        panelInferior.add(barraPs, BorderLayout.SOUTH);

        add(panelInferior, BorderLayout.SOUTH);
    }

    private void actualizarEnergias(List<TipoEnergia> energias) {
        if (energias == null) {
            tiposEnPanel.clear();
            labelsEnergia.clear();
            panelEnergia.removeAll();
            return;
        }

        // 1. Elimina de panelEnergia los tipos que ya no tenga el Pokémon
        for (int i = tiposEnPanel.size() - 1; i >= 0; i--) {
            if (!energias.contains(tiposEnPanel.get(i))) {
                panelEnergia.remove(labelsEnergia.get(i));
                tiposEnPanel.remove(i);
                labelsEnergia.remove(i);
            }
        }

        // 2. Si el tipo ya está en panelEnergia, solo actualiza el número con setText;
        //    si es un tipo nuevo (máximo 3), crea el JLabel con su ícono y lo agrega centrado.
        int lado = getLadoEnergia(energias.size());

        for (TipoEnergia tipo : energias) {
            int cantidad = contarEnergias(energias, tipo);
            int indice = tiposEnPanel.indexOf(tipo);

            if (indice != -1) {
                labelsEnergia.get(indice).setText(String.valueOf(cantidad));
            } else if (tiposEnPanel.size() < 3) {
                Image img = new ImageIcon(new IconosEnergia().getRutaEnergia(tipo))
                        .getImage()
                        .getScaledInstance(lado, lado, Image.SCALE_SMOOTH);

                JLabel lblNuevo = new JLabel(String.valueOf(cantidad), new ImageIcon(img), JLabel.CENTER);
                lblNuevo.setFont(new Font("SansSerif", Font.BOLD, 10));
                lblNuevo.setIconTextGap(1);

                tiposEnPanel.add(tipo);
                labelsEnergia.add(lblNuevo);
                panelEnergia.add(lblNuevo);
            }
        }
    }

    private int contarEnergias(List<TipoEnergia> energias, TipoEnergia buscada) {
        int total = 0;
        for (TipoEnergia t : energias) {
            if (t == buscada) {
                total++;
            }
        }
        return total;
    }

    public void mostrarCartaVista(EstadoJuego.CartaVista vista) {
        cartaVista = vista; pokemonVista = null;
        if (vista == null) { mostrarImagenYLimpiar(null); return; }
        cargarImagenCarta(vista.getRutaImagen());
        barraPs.setVisible(false);
        actualizarEnergias((List<TipoEnergia>) null);
        revalidate(); repaint();
    }

    public void mostrarPokemonVista(EstadoJuego.PokemonVista vista) {
        cartaVista = null; pokemonVista = vista;
        if (vista == null) { mostrarImagenYLimpiar(null); return; }
        cargarImagenCarta(vista.getRutaImagen());
        barraPs.setVisible(true);
        barraPs.setMaximum(vista.getPsMaximos());
        barraPs.setValue(vista.getPsActual());
        barraPs.setStringPainted(true);
        barraPs.setString(vista.getPsActual() + " / " + vista.getPsMaximos());
        actualizarEnergias(vista.getEnergias());
        revalidate(); repaint();
    }

    private void mostrarImagenYLimpiar(String ruta) {
        if (ruta == null) setImagen(null); else cargarImagenCarta(ruta);
        barraPs.setVisible(false);
        actualizarEnergias((List<TipoEnergia>) null);
        revalidate(); repaint();
    }

    private void cargarImagenCarta(String ruta) {
        if (ruta == null) { setImagen(null); return; }
        java.net.URL url = getClass().getResource(ruta);
        setImagen(url == null ? null : new ImageIcon(url));
    }

    // Variables declaration - do not modify    
    private JPanel panelEnergia;                 
    private javax.swing.JProgressBar barraPs;
    // End of variables declaration                   
}
