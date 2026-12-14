package vista;

import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.GroupLayout;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import java.util.Random;

import controlador.ControladorJuego;
import modelo.EstadoJuego;
import modelo.TipoEnergia;
@SuppressWarnings({"serial", "this-escape"})
public class VistaGUI extends JFrame implements VistaJuego {

    private static final int CARD_WIDTH = 100;
    private static final int CARD_HEIGHT = 135;

    private ControladorJuego controlador;
    private EstadoJuego estado;
    private JPopupMenu popup;
    private PokemonPanel panelActivoRival;
    private JPanel panelCentroTablero;
    private JScrollPane scrollMano;
    @SuppressWarnings("serial")
    private Image imagenDorsoMazo;
    private double escalaCartas = 1.0;
    private boolean energiaSeleccionada = false;
    private EstadoJuego.CartaVista cartaSeleccionada = null;
    private boolean eligiendoReemplazo = false;
    private boolean eligiendoRetirada = false;
    private EstadoJuego.CartaVista entrenadorPendiente = null;

    /**
     * Creates new form Tablero
     */
    public VistaGUI() {
        initComponents();
        armarInterfaz();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panelFondo, BorderLayout.CENTER);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        conectarEventos();
    }

    @Override public void iniciar(ControladorJuego controlador) {
        this.controlador = controlador;
        new PantallaInicio(controlador, this).setVisible(true);
    }

    public void mostrar() { setVisible(true); }

    private void armarInterfaz() {
        panelActivoRival = new PokemonPanel(false);
        panelActivoRival.setBackground(panelActivo.getBackground());
        ImageIcon dorso = (ImageIcon) jLabel3.getIcon();
        imagenDorsoMazo = dorso == null ? null : dorso.getImage();

        panelFondo.removeAll();
        panelFondo.setLayout(new BorderLayout());

        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panelFondo.add(contenido, BorderLayout.CENTER);

        JPanel izquierda = crearColumnaIzquierda();
        JPanel centro = crearColumnaCentral();
        JPanel derecha = crearColumnaDerecha();

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 8, 0, 8);
        c.gridx = 0;
        c.weightx = 0;
        contenido.add(izquierda, c);
        c.gridx = 1;
        c.weightx = 1;
        contenido.add(centro, c);
        c.gridx = 2;
        c.weightx = 0;
        contenido.add(derecha, c);

        ajustarTamanosCartas();
        panelFondo.revalidate();
        panelFondo.repaint();
    }

    private JPanel crearColumnaIzquierda() {
        JPanel columna = new JPanel(new BorderLayout(0, 18));
        columna.setOpaque(false);
        columna.setPreferredSize(new Dimension(190, 400));

        JPanel superior = new JPanel();
        superior.setOpaque(false);
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));
        jLabel17.setAlignmentX(Component.CENTER_ALIGNMENT);
        jLabel17.setHorizontalAlignment(JLabel.CENTER);
        jLabel18.setHorizontalAlignment(JLabel.CENTER);
        superior.add(jLabel17);
        superior.add(Box.createVerticalStrut(18));
        superior.add(crearBloqueMazo(jLabel2, jLabel3, jLabel10));
        columna.add(superior, BorderLayout.NORTH);

        JPanel inferior = new JPanel();
        inferior.setOpaque(false);
        inferior.setLayout(new BoxLayout(inferior, BoxLayout.Y_AXIS));
        jLabel19.setAlignmentX(Component.CENTER_ALIGNMENT);
        jLabel18.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel energias = new JPanel(new GridLayout(2, 2, 6, 6));
        energias.setOpaque(false);
        energias.add(jPanel15);
        energias.add(jPanel16);
        energias.add(jPanel18);
        energias.add(jPanel13);
        inferior.add(jLabel19);
        inferior.add(Box.createVerticalStrut(8));
        inferior.add(energias);
        inferior.add(Box.createVerticalStrut(12));
        inferior.add(jLabel18);
        columna.add(inferior, BorderLayout.SOUTH);

        JPanel filaJugador = new JPanel(new BorderLayout(8, 0));
        filaJugador.setOpaque(false);
        filaJugador.add(jLabel18, BorderLayout.CENTER);
        filaJugador.add(btnRendirse, BorderLayout.EAST);
        filaJugador.add(btnGuardar, BorderLayout.EAST);

        inferior.add(filaJugador);
        return columna;
    }

    private JPanel crearColumnaCentral() {
        JPanel columna = new JPanel(new BorderLayout(0, 8));
        columna.setOpaque(false);

        jLabel20.setAlignmentX(Component.CENTER_ALIGNMENT);
        columna.add(jLabel20, BorderLayout.NORTH);

        panelCentroTablero = new JPanel();
        panelCentroTablero.setOpaque(false);
        panelCentroTablero.setLayout(new BoxLayout(panelCentroTablero, BoxLayout.Y_AXIS));

        manoRival.setOpaque(false);
        manoRival.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 2));
        manoRival.setAlignmentX(Component.CENTER_ALIGNMENT);


        JPanel bancaRival = crearFilaCartas(panelBanco5, panelBanco4);
        JPanel activoRival = crearPilaCarta(jLabel11, panelActivoRival);
        JPanel activoPropio = crearPilaCarta(jLabel12, panelActivo);
        JPanel bancaPropia = crearFilaCartas(panelBanco3, panelBanco1);
        jLabel20.setHorizontalAlignment(JLabel.CENTER);
        jLabel11.setHorizontalAlignment(JLabel.CENTER);
        jLabel12.setHorizontalAlignment(JLabel.CENTER);

        panelCentroTablero.add(manoRival);
        panelCentroTablero.add(Box.createVerticalGlue());
        panelCentroTablero.add(bancaRival);
        panelCentroTablero.add(Box.createVerticalGlue());
        panelCentroTablero.add(activoRival);
        panelCentroTablero.add(Box.createVerticalGlue());
        panelCentroTablero.add(activoPropio);
        panelCentroTablero.add(Box.createVerticalGlue());
        panelCentroTablero.add(bancaPropia);
        panelCentroTablero.add(Box.createVerticalGlue());

        panelCentroTablero.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajustarTamanosCartas();
            }
        });
        columna.add(panelCentroTablero, BorderLayout.CENTER);

        panelMano.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelMano.setOpaque(false);
        scrollMano = new JScrollPane(panelMano,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollMano.setBorder(BorderFactory.createEmptyBorder());
        scrollMano.setOpaque(false);
        scrollMano.getViewport().setOpaque(false);

        JPanel pie = new JPanel();
        pie.setOpaque(false);
        pie.setLayout(new BoxLayout(pie, BoxLayout.Y_AXIS));
        scrollMano.setAlignmentX(Component.CENTER_ALIGNMENT);
        pie.add(scrollMano);
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        inferior.setOpaque(false);
        inferior.add(jButton1);
        pie.add(inferior);
        columna.add(pie, BorderLayout.SOUTH);
        return columna;
    }

    private JPanel crearColumnaDerecha() {
        JPanel columna = new JPanel(new BorderLayout(0, 12));
        columna.setOpaque(false);
        columna.setPreferredSize(new Dimension(250, 400));

        jLabel7.setAlignmentX(Component.CENTER_ALIGNMENT);
        jLabel7.setHorizontalAlignment(JLabel.CENTER);
        columna.add(jLabel7, BorderLayout.NORTH);
        jScrollPane1.setPreferredSize(new Dimension(235, 340));
        columna.add(jScrollPane1, BorderLayout.CENTER);

        JPanel inferior = new JPanel();
        inferior.setOpaque(false);
        inferior.setLayout(new BoxLayout(inferior, BoxLayout.Y_AXIS));
        inferior.add(crearBloqueMazo(jLabel6, jLabel4, jLabel9));
        inferior.add(Box.createVerticalStrut(12));
        jLabel8.setAlignmentX(Component.CENTER_ALIGNMENT);
        inferior.add(jLabel8);
        columna.add(inferior, BorderLayout.SOUTH);
        return columna;
    }

    private JPanel crearBloqueMazo(JLabel titulo, JLabel dorso, JLabel contador) {
        JPanel bloque = new JPanel();
        bloque.setOpaque(false);
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        dorso.setAlignmentX(Component.CENTER_ALIGNMENT);
        contador.setAlignmentX(Component.CENTER_ALIGNMENT);
        bloque.add(titulo);
        bloque.add(Box.createVerticalStrut(8));
        bloque.add(dorso);
        bloque.add(Box.createVerticalStrut(8));
        bloque.add(contador);
        return bloque;
    }

    private JPanel crearFilaCartas(PokemonPanel... cartas) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        fila.setOpaque(false);
        for (PokemonPanel carta : cartas) {
            fila.add(carta);
        }
        fila.setAlignmentX(Component.CENTER_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        return fila;
    }

    private JPanel crearPilaCarta(JLabel etiqueta, PokemonPanel carta) {
        JPanel pila = new JPanel();
        pila.setOpaque(false);
        pila.setLayout(new BoxLayout(pila, BoxLayout.Y_AXIS));
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        carta.setAlignmentX(Component.CENTER_ALIGNMENT);
        pila.add(etiqueta);
        pila.add(Box.createVerticalStrut(5));
        pila.add(carta);
        pila.setAlignmentX(Component.CENTER_ALIGNMENT);
        pila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        return pila;
    }

    private void ajustarTamanosCartas() {
        int ancho = panelCentroTablero == null ? 0 : panelCentroTablero.getWidth();
        int alto = panelCentroTablero == null ? 0 : panelCentroTablero.getHeight();
        if (ancho > 0 && alto > 0) {
            escalaCartas = Math.max(0.75, Math.min(1.25,
                Math.min(ancho / 950.0, alto / 820.0)));
        }

        int anchoCarta = (int) Math.round(CARD_WIDTH * escalaCartas);
        int altoCarta = (int) Math.round(CARD_HEIGHT * escalaCartas);
        establecerTamano(panelActivo, anchoCarta, altoCarta);
        establecerTamano(panelActivoRival, anchoCarta, altoCarta);
        establecerTamano(panelBanco1, anchoCarta, altoCarta);
        establecerTamano(panelBanco2, anchoCarta, altoCarta);
        establecerTamano(panelBanco3, anchoCarta, altoCarta);
        establecerTamano(panelBanco4, anchoCarta, altoCarta);
        establecerTamano(panelBanco5, anchoCarta, altoCarta);
        ajustarTamanoDorso(jLabel3, anchoCarta, altoCarta);
        ajustarTamanoDorso(jLabel4, anchoCarta, altoCarta);


        for (Component componente : panelMano.getComponents()) {
            if (componente instanceof PokemonPanel carta) {
                establecerTamano(carta, anchoCarta, altoCarta);
            }
        }
        int anchoMano = Math.max(400, panelMano.getComponentCount() * (anchoCarta + 30));
        panelMano.setPreferredSize(new Dimension(anchoMano, altoCarta + 10));
        panelMano.revalidate();
        actualizarManoRival();
        if (panelCentroTablero != null){
            panelCentroTablero.revalidate();
        }
    }

    private void establecerTamano(PokemonPanel panel, int ancho, int alto) {
        if (panel == null) return;
        Dimension tamano = new Dimension(ancho, alto);
        panel.setPreferredSize(tamano);
        panel.setMinimumSize(tamano);
        panel.setMaximumSize(tamano);
        panel.revalidate();
        panel.repaint();
    }

    private void ajustarTamanoDorso(JLabel etiqueta, int ancho, int alto) {
        Dimension tamano = new Dimension(ancho, alto);
        etiqueta.setPreferredSize(tamano);
        etiqueta.setMinimumSize(tamano);
        etiqueta.setMaximumSize(tamano);
        if (imagenDorsoMazo != null) {
            Image imagen = imagenDorsoMazo.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            etiqueta.setIcon(new ImageIcon(imagen));
        }
    }

    public void rendirse(){
    String nombreActual = estado == null ? "Jugador" : estado.getJugadorActivo();
    int opcion = JOptionPane.showConfirmDialog(
            this,
            nombreActual + ", ¿seguro que deseas rendirte?",
            "Confirmar rendición",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );
    if (opcion == JOptionPane.YES_OPTION) {
        controlador.rendirse();
    }
}
    private final MouseAdapter mostrarCarta = new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            PokemonPanel panel = (PokemonPanel) e.getSource();
            EstadoJuego.CartaVista carta = panel.getCartaVista();
            EstadoJuego.PokemonVista pokemon = panel.getPokemonVista();
            String ruta = carta != null ? carta.getRutaImagen()
                : pokemon != null ? pokemon.getRutaImagen() : null;
            if (ruta == null) return;

            panelVistaPrevia.cargarSoloImagen(ruta);
            JPanel vp = panelVistaPrevia.getPanel();

            // Al lado izquierdo
            vp.setLocation(50,
                        (getLayeredPane().getHeight() - vp.getHeight()) / 2);
            vp.setVisible(true);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        panelVistaPrevia.getPanel().setVisible(false);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        panelVistaPrevia.getPanel().setVisible(false);
    }
};

    private String escogerFondo() {
        Random random = new Random();
        int opcion = random.nextInt(4) + 1;
        switch (opcion) {
            case 1:
                return "/Cartas_POCKETCG/Playmat.png";
            case 2:
                return "/Cartas_POCKETCG/Playmat2.png";
            case 3:
                return "/Cartas_POCKETCG/Playmat3.png";
            case 4:
                return "/Cartas_POCKETCG/Playmat4.png";
            default:
                return "/Cartas_POCKETCG/Playmat.png";
        }
    }

    private void initComponents() {
        panelFondo = new PanelFondo(escogerFondo());
        jLabel3 = new JLabel();
        jLabel4 = new JLabel();
        panelBanco1 = new PokemonPanel(false);
        panelBanco2 = new PokemonPanel(false);
        panelBanco3 = new PokemonPanel(false);
        panelBanco4 = new PokemonPanel(false);
        manoRival = new JPanel();
        panelActivo = new PokemonPanel(false);
        panelBanco5 = new PokemonPanel(false);

        panelMano = new JPanel();
        jPanel16 = new JPanel();
        jLabel2 = new JLabel();
        jPanel15 = new JPanel();
        jScrollPane1 = new JScrollPane();
        jTextArea1 = new JTextArea();
        jLabel6 = new JLabel();
        jLabel7 = new JLabel();
        jButton1 = new JButton();
        jLabel8 = new JLabel();
        jLabel9 = new JLabel();
        jLabel10 = new JLabel();
        jLabel11 = new JLabel();
        jLabel12 = new JLabel();
        jPanel18 = new JPanel();
        jLabel17 = new JLabel();
        jLabel18 = new JLabel();
        jLabel19 = new JLabel();
        jLabel20 = new JLabel();
        jPanel13 = new JPanel();
        btnGuardar = new JButton();

        panelVistaPrevia = new PanelPopup();
        JPanel vistaPrevia = panelVistaPrevia.getPanel();
        vistaPrevia.setSize(280,360);
        vistaPrevia.setVisible(false);
        getLayeredPane().add(vistaPrevia, JLayeredPane.POPUP_LAYER);

        btnRendirse = new JButton();
        panelInformacion = new PanelPopup();
        popup = new JPopupMenu();
        popup.add(panelInformacion.getPanel());

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelFondo.setBackground(new java.awt.Color(255, 255, 255));
        panelFondo.setPreferredSize(new java.awt.Dimension(550, 512));
        panelFondo.setLayout(null);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Cartas_POCKETCG/CartaImagen.png"))); // NOI18N

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Cartas_POCKETCG/CartaImagen.png"))); // NOI18N

        panelBanco1.setBackground(new java.awt.Color(182, 180, 214));


        panelBanco2.setBackground(new java.awt.Color(182, 180, 214));


        panelBanco3.setBackground(new java.awt.Color(182, 180, 214));


        panelBanco4.setBackground(new java.awt.Color(182, 180, 214));


        manoRival.setBackground(new java.awt.Color(204, 204, 255));
        manoRival.setLayout(null);

        panelActivo.setBackground(new java.awt.Color(182, 180, 214));


        panelBanco5.setBackground(new java.awt.Color(182, 180, 214));



        panelMano.setBackground(new java.awt.Color(204, 204, 255));
        panelMano.setLayout(null);


        jPanel16.setBackground(new java.awt.Color(204, 255, 204));
        jPanel16.setLayout(null);



        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setForeground(new java.awt.Color(204, 0, 51));
        jLabel2.setText("Mazo rival");
        jLabel2.setOpaque(true);


        jPanel15.setBackground(new java.awt.Color(204, 255, 204));
        jPanel15.setLayout(null);


        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);


        jLabel6.setBackground(new java.awt.Color(255, 255, 255));
        jLabel6.setForeground(new java.awt.Color(204, 0, 51));
        jLabel6.setText("Mazo propio");
        jLabel6.setOpaque(true);
        panelFondo.add(jLabel6);
        jLabel6.setBounds(240, 592, 70, 16);

        jLabel7.setText("Premios: 1/3");
        jLabel7.setOpaque(true);


        jButton1.setText("Pasar turno");


        jLabel8.setText("Premios: 1/3");
        jLabel8.setOpaque(true);


        jLabel9.setText("Número de cartas : 0");
        jLabel9.setOpaque(true);

        jLabel10.setText("Número de cartas : 0");
        jLabel10.setOpaque(true);


        jLabel11.setText("Activo Rival");
        jLabel11.setOpaque(true);

        jLabel12.setText("Activo propio");
        jLabel12.setOpaque(true);


        jPanel18.setBackground(new java.awt.Color(204, 255, 204));
        jPanel18.setLayout(null);



        jLabel17.setText("Rival");
        jLabel17.setOpaque(true);


        jLabel18.setText("Mi nombre");
        jLabel18.setOpaque(true);


        jLabel19.setText("Estado de energía");
        jLabel19.setOpaque(true);


        jLabel20.setText("Turno");
        jLabel20.setOpaque(true);


        jPanel13.setBackground(new java.awt.Color(204, 255, 204));
        jPanel13.setLayout(null);

        btnRendirse.setText("Rendirse");
        btnRendirse.setForeground(new Color(180, 30, 30));
        btnRendirse.setFont(btnRendirse.getFont().deriveFont(Font.BOLD, 11f));
        btnRendirse.setMargin(new Insets(2, 8, 2, 8));
        btnRendirse.setFocusable(false);

        btnGuardar.setText("Guardar");

        jPanel15.setVisible(false);
        jPanel16.setVisible(false);
        jPanel18.setVisible(false);
        jPanel13.setVisible(false);


        javax.swing.GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(panelFondo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(1288, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(panelFondo, javax.swing.GroupLayout.PREFERRED_SIZE, 716, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(61, 61, 61))
        );

        pack();
    }// </editor-fold>

    private void actualizarMano() {
        if (estado == null) return;
        EstadoJuego.JugadorVista jugador = estado.getJugador();

        panelMano.removeAll();                            // 1. borra lo anterior
        for (EstadoJuego.CartaVista carta : jugador.getMano()) {
            PokemonPanel cp = new PokemonPanel(true);
            cp.mostrarCartaVista(carta);
            cp.addMouseListener(clickTablero);
            cp.addMouseListener(mostrarCarta);
            panelMano.add(cp);
        }
        panelMano.revalidate();                           // 3. recalcula el layout
        panelMano.repaint();                              // 4. redibuja
        ajustarTamanosCartas();
    }

    private void ejecutarAtaque(int indice) {
        popup.setVisible(false);
        controlador.atacar(indice);
}

    private void iniciarRetirada() {
        popup.setVisible(false);
        controlador.iniciarRetirada();
}

    // Variables declaration - do not modify
    private JButton jButton1;
    private JLabel jLabel10;
    private JLabel jLabel11;
    private JLabel jLabel12;
    private JLabel jLabel17;
    private JLabel jLabel18;
    private JLabel jLabel19;
    private JLabel jLabel2;
    private JLabel jLabel20;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel6;
    private JLabel jLabel7;
    private JLabel jLabel8;
    private JLabel jLabel9;
    private JPanel panelFondo;
    private JPanel panelMano; // Panel mano
    private JPanel manoRival; // Panel mano rival
    private JPanel jPanel13;
    private JPanel jPanel15;
    private JPanel jPanel16;
    private JPanel jPanel18;
    private PokemonPanel panelBanco1;
    private PokemonPanel panelBanco2;
    private PokemonPanel panelBanco3;
    private PokemonPanel panelBanco5;
    private PokemonPanel panelBanco4;
    private PokemonPanel panelActivo; // Panel pokemon activo propio
    private JScrollPane jScrollPane1;
    private JTextArea jTextArea1;
    private PanelPopup panelInformacion;
    private JButton btnRendirse;
    private PanelPopup panelVistaPrevia;
    private JButton btnGuardar;
    // End of variables declaration


    public void registrarEvento(String mensaje) {
        jTextArea1.append(mensaje + "\n");
    }


    private void pasarTurno(){
        eligiendoRetirada = false;
        cartaSeleccionada = null;
        energiaSeleccionada = false;
        popup.setVisible(false);
        limpiarBordesMano();
        controlador.pasarTurno();
}

    private final MouseAdapter clicEnergia = new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent e) {
        if (eligiendoReemplazo) {
            registrarEvento("Primero debes elegir un Pokémon de tu banca para el puesto Activo.");
            return;
        }
        if (estado == null || estado.getJugador().getEnergiaDisponible() == null) {
            registrarEvento("No tienes energía disponible este turno.");
            return;
        }

        energiaSeleccionada = !energiaSeleccionada;
        cartaSeleccionada = null;
        actualizar(); // Muestra u oculta el borde amarillo en jLabel19

        if (energiaSeleccionada) {
            registrarEvento("Energía seleccionada. Elige un Pokémon de tu campo.");
        } else{
            mostrarMensaje("Selección de energía cancelada.");
            actualizar();
        }
    }
};
private void limpiarBordesMano() {
    for (Component comp : panelMano.getComponents()) {
        if (comp instanceof PokemonPanel pp) {
            pp.setBorder(null);
        }
    }
}
    private void limpiarBordeEnergia() {
        jLabel19.setBorder(null);
    }

private void limpiarSelecciones() {
    cartaSeleccionada = null;
    entrenadorPendiente = null;
    energiaSeleccionada = false;
    eligiendoRetirada = false;
    eligiendoReemplazo = false;
    popup.setVisible(false);
    panelBanco1.setBorder(null);
    panelBanco3.setBorder(null);
    limpiarBordesMano();
}

private final MouseAdapter clickTablero = new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent e) {
        Component origen = (Component) e.getSource();

        while (origen != null && !(origen instanceof PokemonPanel)) {
            origen = origen.getParent();
        }

        PokemonPanel panelClickeado = null;
        if (origen instanceof PokemonPanel pp) {
            panelClickeado = pp;
        }

        EstadoJuego.CartaVista cartaClickeada = null;
        EstadoJuego.PokemonVista objetivo = null;

        if (panelClickeado != null) {
            cartaClickeada = panelClickeado.getCartaVista();
            objetivo = panelClickeado.getPokemonVista();
        }

        // 1. Reemplazo obligatorio tras KO
        if (eligiendoReemplazo) {
            entrenadorPendiente = null;
            if ((panelClickeado == panelBanco1 || panelClickeado == panelBanco3) && objetivo != null) {
                if (controlador.elegirReemplazo(indiceBanca(panelClickeado))) {
                    eligiendoReemplazo = false;
                    cartaSeleccionada = null;
                    limpiarBordesMano();

                    panelBanco1.setBorder(null);
                    panelBanco3.setBorder(null);

                    registrarEvento(objetivo.getNombre() + " sube de la banca al puesto Activo.");
                    actualizar();
                    actualizarMano();
                }
            } else {
                    JOptionPane.showMessageDialog(
                    VistaGUI.this,
                    "Debes hacer clic sobre un Pokémon de tu banca (no de tu mano ni del rival)."
                );
            }
            return;
        }

        // 2. Selección de banca para retirada
        if (eligiendoRetirada) {
            entrenadorPendiente = null;
            if ((panelClickeado == panelBanco1 || panelClickeado == panelBanco3) && objetivo != null) {
                boolean retirado = controlador.retirar(indiceBanca(panelClickeado));
                eligiendoRetirada = false;
                panelBanco1.setBorder(null);
                panelBanco3.setBorder(null);

                if (retirado) {
                    actualizar();
                }
            } else {
                eligiendoRetirada = false;
                panelBanco1.setBorder(null);
                panelBanco3.setBorder(null);
                registrarEvento("Retirada cancelada.");
            }
            return;
        }

        // 3. Si hay un ENTRENADOR seleccionado (pendiente de 2.º clic)
        if (entrenadorPendiente != null) {
            if (!entrenadorPendiente.requiereObjetivo()) {
                // Sin objetivo (Investigación del Profesor, Poké Ball, Turbo Velocidad):
                // Solo se activa si hiciste clic en el FONDO (panelClickeado == null)
                if (panelClickeado == null) {
                    controlador.jugarEntrenador(entrenadorPendiente.getIndiceMano(), false, false, -1);
                } else {
                    // Si tocaste la misma carta, otra carta o cualquier PokemonPanel, se deselecciona
                    registrarEvento("Uso de " + entrenadorPendiente.getNombre() + " cancelado.");
                }
            } else {
                // Con objetivo (Misty, Poción):
                // Solo se activa si tocaste uno de tus Pokémon en juego (Activo o Banca)
                boolean esObjetivoValido = (panelClickeado == panelActivo
                        || panelClickeado == panelBanco1
                        || panelClickeado == panelBanco3) && objetivo != null;

                if (esObjetivoValido) {
                    boolean objetivoActivo = panelClickeado == panelActivo;
                    controlador.jugarEntrenador(entrenadorPendiente.getIndiceMano(), true,
                        objetivoActivo, objetivoActivo ? -1 : indiceBanca(panelClickeado));
                } else {
                    // Si tocaste el fondo, la misma carta, un hueco vacío o al rival, se deselecciona
                    registrarEvento("Uso de " + entrenadorPendiente.getNombre() + " cancelado.");
                }
            }

            entrenadorPendiente = null;
            limpiarBordesMano();
            return;
        }

        // 4. PRIMER CLIC: El jugador tocó una carta en su mano (DEBE ir antes de validar esCampoPropio)
        if (panelClickeado != null && panelClickeado.getParent() == panelMano) {
            if(energiaSeleccionada){
                energiaSeleccionada = false;
                limpiarBordeEnergia();
                mostrarMensaje("Energia deseleccionada");
            }
            if (cartaClickeada == null) {
                return;
            }

            // Si vuelve a tocar la misma carta Pokémon seleccionada, la deselecciona
            if (cartaSeleccionada != null
                    && cartaClickeada.getIndiceMano() == cartaSeleccionada.getIndiceMano()) {
                cartaSeleccionada = null;
                limpiarBordesMano();
                registrarEvento("Deseleccionaste: " + cartaClickeada.getNombre());
                return;
            }

            entrenadorPendiente = null;
            cartaSeleccionada = null;
            energiaSeleccionada = false;
            limpiarBordesMano();

            // Caso A: Carta de Entrenador
            if (cartaClickeada.getTipo() == EstadoJuego.TipoCarta.ENTRENADOR) {
                entrenadorPendiente = cartaClickeada;
                panelClickeado.setBorder(BorderFactory.createLineBorder(new Color(255, 204, 0), 3));
                if (cartaClickeada.requiereObjetivo()) {
                    registrarEvento("Seleccionaste " + cartaClickeada.getNombre() + ". Haz clic en un Pokémon de tu campo (o vuelve a tocarla para cancelar).");
                } else {
                    registrarEvento("Seleccionaste " + cartaClickeada.getNombre() + ". Haz clic en el fondo para activarla (o vuelve a tocarla para cancelar).");
                }
                return;
            }

            // Caso B: Carta Pokémon (Básico o Evolución)
            if (!controlador.seleccionarCartaMano(cartaClickeada.getIndiceMano())) {
                return;
            }
            cartaSeleccionada = cartaClickeada;
            panelClickeado.setBorder(BorderFactory.createLineBorder(new Color(255, 204, 0), 3));
            registrarEvento("Seleccionaste: " + cartaClickeada.getNombre());
            return;
        }

        // 5. Si tocó el fondo o cualquier panel fuera del campo (ej. rival), deselecciona carta Pokémon
        boolean esCampoPropio = (panelClickeado == panelActivo
                || panelClickeado == panelBanco1
                || panelClickeado == panelBanco3);

        if (panelClickeado == null || !esCampoPropio) {
            if (cartaSeleccionada != null) {
                cartaSeleccionada = null;
                limpiarBordesMano();
                registrarEvento("Selección cancelada.");
            }
            if (energiaSeleccionada) {
                energiaSeleccionada = false;
                limpiarBordeEnergia();
                mostrarMensaje("Energía deseleccionada.");
            }  
            return;
        }

        // 6. SEGUNDO CLIC: El jugador tocó Activo o Banca propia
        if (cartaSeleccionada != null) {
            boolean esActivo = (panelClickeado == panelActivo);
            if (!controlador.jugarCartaEnCampo(cartaSeleccionada.getIndiceMano(), esActivo,
                objetivo != null, esActivo, esActivo ? -1 : indiceBanca(panelClickeado))) {
                return;
            }
            cartaSeleccionada = null;
            limpiarBordesMano();
            actualizar();
            actualizarMano();
            return;
        }

        if (energiaSeleccionada) {
            if (objetivo == null) {
                JOptionPane.showMessageDialog(VistaGUI.this, "Selecciona un Pokémon en tu campo para adjuntar la energía.");
                return;
            }
            boolean objetivoActivo = panelClickeado == panelActivo;
            if (!controlador.adjuntarEnergia(objetivoActivo,
                objetivoActivo ? -1 : indiceBanca(panelClickeado))) {
                return;
            }
            energiaSeleccionada = false;
            return;
        }

        if (panelClickeado == panelActivo && objetivo != null) {
            int costo = estado.getJugador().getCostoRetiradaActual();
            panelInformacion.cargarPokemon(objetivo, costo);
            int x = (panelFondo.getWidth() - popup.getPreferredSize().width) / 2;
            int y = (panelFondo.getHeight() - popup.getPreferredSize().height) / 2;
            popup.show(panelFondo, x, y);
        } else {
            JOptionPane.showMessageDialog(VistaGUI.this, "Primero selecciona una carta de tu mano");
        }
    }
};

private void conectarEventos() {
    panelFondo.addMouseListener(clickTablero);
    panelMano.addMouseListener(clickTablero);
    panelActivo.addMouseListener(clickTablero);
    panelBanco1.addMouseListener(clickTablero);
    panelBanco3.addMouseListener(clickTablero);
    panelActivoRival.addMouseListener(clickTablero);
    panelBanco4.addMouseListener(clickTablero);
    panelBanco5.addMouseListener(clickTablero);

    panelActivo.addMouseListener(mostrarCarta);
    panelActivoRival.addMouseListener(mostrarCarta);
    panelBanco1.addMouseListener(mostrarCarta);
    panelBanco3.addMouseListener(mostrarCarta);
    panelBanco4.addMouseListener(mostrarCarta);
    panelBanco5.addMouseListener(mostrarCarta);


    jLabel19.addMouseListener(clicEnergia);
    jButton1.addActionListener(e -> pasarTurno());
    btnRendirse.addActionListener(e -> rendirse());
    btnGuardar.addActionListener(e -> controlador.guardarPartida());
    panelInformacion.getBttnAtaque1().addActionListener(e -> ejecutarAtaque(0));
    panelInformacion.getBttnAtaque2().addActionListener(e -> ejecutarAtaque(1));
    panelInformacion.getBttnRetirar().addActionListener(e -> iniciarRetirada());

}
    private void actualizarManoRival() {
    if (estado == null) return;
    EstadoJuego.JugadorVista rival = estado.getOponente();
    int anchoCarta = (int) Math.round(CARD_WIDTH * escalaCartas);
    int altoCarta = (int) Math.round(CARD_HEIGHT * escalaCartas);

    manoRival.removeAll();
    manoRival.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 4));
    manoRival.setOpaque(false);
    manoRival.setPreferredSize(new Dimension(800, altoCarta + 8));


    ImageIcon iconoReverso = null;
    if (imagenDorsoMazo != null) {
        Image imgEscalada = imagenDorsoMazo.getScaledInstance(anchoCarta, altoCarta, Image.SCALE_SMOOTH);
        iconoReverso = new ImageIcon(imgEscalada);
    }

    for (int i = 0; i < rival.getMano().size(); i++) {
        JLabel cartaOculta = new JLabel(iconoReverso);
        Dimension tamano = new Dimension(anchoCarta, altoCarta);
        cartaOculta.setPreferredSize(tamano);
        cartaOculta.setMinimumSize(tamano);
        cartaOculta.setMaximumSize(tamano);
        manoRival.add(cartaOculta);
    }

    manoRival.revalidate();
    manoRival.repaint();
}

    private void actualizar() {
        if (estado == null) return;
        EstadoJuego.JugadorVista propio = estado.getJugador();
        EstadoJuego.JugadorVista rival = estado.getOponente();

        panelActivo.mostrarPokemonVista(propio.getActivo());
        panelActivoRival.mostrarPokemonVista(rival.getActivo());
        mostrarBanca(propio.getBanca(), panelBanco3, panelBanco1);
        mostrarBanca(rival.getBanca(), panelBanco5, panelBanco4);
        actualizarManoRival();

        jLabel17.setText("Rival: " + rival.getNombre());
        jLabel18.setText("Mi nombre: " + propio.getNombre());
        jLabel20.setText("Turno " + estado.getNumeroTurno() + " - " + propio.getNombre());
        jLabel7.setText("Premios: " + rival.getPuntos() + "/" + rival.getPuntosMeta());
        jLabel8.setText("Premios: " + propio.getPuntos() + "/" + propio.getPuntosMeta());
        jLabel10.setText("Número de cartas: " + rival.getCartasEnMazo());
        jLabel9.setText("Número de cartas: " + propio.getCartasEnMazo());

        TipoEnergia disponible = propio.getEnergiaDisponible();
        IconosEnergia iconosEnergia = new IconosEnergia();

        if (disponible == null) {
            jLabel19.setIcon(null);
            jLabel19.setText("No hay energía");
            jLabel19.setBorder(null);
        } else {
            jLabel19.setText("");
            ImageIcon icon = new ImageIcon(iconosEnergia.getRutaEnergia(disponible));
            jLabel19.setIcon(icon);
            jLabel19.setBorder(energiaSeleccionada
                    ? BorderFactory.createLineBorder(new Color(255, 204, 0), 2, true)
                    : null);
        }

        ajustarTamanosCartas();
    }

    private void mostrarBanca(java.util.List<EstadoJuego.PokemonVista> banco, PokemonPanel primero, PokemonPanel segundo) {
        primero.mostrarPokemonVista(banco.size() > 0 ? banco.get(0) : null);
        segundo.mostrarPokemonVista(banco.size() > 1 ? banco.get(1) : null);
    }

    private int indiceBanca(PokemonPanel panel) {
        // En la vista panelBanco3 muestra la primera posición y panelBanco1 la segunda.
        return panel == panelBanco3 ? 0 : panel == panelBanco1 ? 1 : -1;
    }

    @Override public void mostrarEstado(EstadoJuego estado) {
        this.estado = estado;
        actualizar();
        actualizarMano();
        actualizarManoRival();
    }

    @Override public void mostrarCambioTurno(String nombre) {
        new PantallaCambio(null, nombre, "/Cartas_POCKETCG/PantallaCambioTurno.jpeg").setVisible(true);
        registrarEvento("Turno " + (estado == null ? "" : estado.getNumeroTurno()) + " - Juega: " + nombre);
        limpiarSelecciones();
    }

    @Override public void mostrarMensaje(String mensaje) { registrarEvento(mensaje); }

    @Override public void mostrarError(String error) { JOptionPane.showMessageDialog(this, error); }

    @Override public void solicitarRetirada() {
        eligiendoRetirada = true;
        panelBanco1.setBorder(BorderFactory.createLineBorder(Color.CYAN, 3));
        panelBanco3.setBorder(BorderFactory.createLineBorder(Color.CYAN, 3));
        registrarEvento("Selecciona un Pokémon de tu banca para completar la retirada.");
    }

    @Override public void solicitarReemplazoActivo() {
        eligiendoReemplazo = true;
        panelBanco1.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 3));
        panelBanco3.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 3));
        registrarEvento("Tu Pokémon activo fue derrotado. Elige uno de la banca.");
    }

    @Override public void anunciarGanador(String nombreGanador, String texto) {
        int opcion = JOptionPane.showOptionDialog(this, nombreGanador + "\n" + texto,
            "Fin de la partida", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, new Object[] {"Jugar otra partida", "Salir"}, "Jugar otra partida");
        if (opcion == 0) new ConfiguracionPartida(controlador, this).setVisible(true);
        dispose();
    }

};
