package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.Jugador;
import modelo.Mazo;
import modelo.MotorJuego;
import modelo.Pokemon;
import modelo.TipoEnergia;
import modelo.ZonaEnergia;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.ArchivoNoEncontradoException;
import modelo.excepciones.CartaDesconocidaException;
import modelo.excepciones.EstadoJuegoInvalidoException;
import modelo.excepciones.MazoInvalidoException;
import modelo.excepciones.PersistenciaException;


public class CargarPartida{
    
    private List<String> lineas;
    private int pos;
    private static final String RUTA = "src/persistencia/datosPartida.txt";
    private CatalogoCartas catalogo = new CatalogoCartas();



    public String siguienteLinea() throws ArchivoCorruptoException {
        if (pos >= lineas.size()) {
            throw new ArchivoCorruptoException(
                "El archivo termina antes de lo esperado (línea " + (pos + 1) + ").");
        }
        return lineas.get(pos++);
        }

    public String leerValor(String clave) throws ArchivoCorruptoException {
        String linea = siguienteLinea();
        String prefijo = clave + "=";
        if (!linea.startsWith(prefijo)) {
            throw new ArchivoCorruptoException(
                "Línea " + pos + ": se esperaba '" + prefijo + "' y se encontró '" + linea + "'.");
        }
        return linea.substring(prefijo.length());
    }

    public void esperarLinea(String esperada) throws ArchivoCorruptoException {
        String linea = siguienteLinea();
        if (!linea.equals(esperada)) {
            throw new ArchivoCorruptoException(
                "Línea " + pos + ": se esperaba '" + esperada + "' y se encontró '" + linea + "'.");
        }
    }

    public int leerEntero(String clave) throws ArchivoCorruptoException {
        String texto = leerValor(clave);
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ArchivoCorruptoException(
                "Línea " + pos + ": '" + clave + "' debe ser un número y es '" + texto + "'.");
        }
    }

    public boolean leerBooleano(String clave) throws ArchivoCorruptoException {
        String texto = leerValor(clave).trim();
        if (texto.equals("true")) return true;
        if (texto.equals("false")) return false;
        throw new ArchivoCorruptoException(
            "Línea " + pos + ": '" + clave + "' debe ser true o false y es '" + texto + "'.");
    }

    public MotorJuego cargar() throws PersistenciaException, ArchivoNoEncontradoException,
    EstadoJuegoInvalidoException, MazoInvalidoException, CartaDesconocidaException{
        leerArchivo();                       // llena lineas y pone pos = 0
        esperarLinea("PARTIDA_V1");
        int turno = leerEntero("turno");

        Jugador j1 = cargarJugador("JUGADOR1");
        Jugador j2 = cargarJugador("JUGADOR2");

        MotorJuego motor = new MotorJuego(j1, j2);   // NO llamar iniciarPartida()
        motor.restaurarTurno(turno);
        return motor;
    }

    private void leerArchivo() throws PersistenciaException, ArchivoNoEncontradoException{
        try {
            lineas = Files.readAllLines(Path.of(RUTA), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new ArchivoNoEncontradoException("No existe el archivo " + RUTA);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + RUTA + ": " + e.getMessage());
        }
        pos = 0;   // reinicia el lector en cada carga
    }

    private Jugador cargarJugador(String seccion) throws PersistenciaException,
    EstadoJuegoInvalidoException, MazoInvalidoException, CartaDesconocidaException{

        esperarLinea("[" + seccion + "]");

        // 1. Lectura: solo variables locales, todavía no se construye nada
        String nombre = leerValor("nombre").trim();
        int premios = leerEntero("premios");
        int turnosJugados = leerEntero("turnosJugados");
        int turnoGlobal = leerEntero("turnoGlobal");
        boolean yaAtaco = leerBooleano("yaAtaco");
        boolean puedeAtacar = leerBooleano("puedeAtacar");
        boolean energiaUsada = leerBooleano("energiaUsada");
        boolean soporteUsado = leerBooleano("soporteUsado");
        boolean turboVelocidadUsado = leerBooleano("turboVelocidadUsado");
        boolean yaRetiro = leerBooleano("yaRetiro");
        String energiaTxt = leerValor("energiaActual");
        List<TipoEnergia> tiposZona = parsearEnergias(leerValor("tiposPosibles"));
        List<TipoEnergia> tiposMazo = parsearEnergias(leerValor("tiposEnergiaMazo"));
        List<Carta> mano = parsearCartas(leerValor("mano"));
        List<Carta> composicion = parsearComposicion(leerValor("mazoComposicion"));
        List<Carta> restantes = parsearCartas(leerValor("mazoRestante"));
        String activoTxt = leerValor("activo");
        int cantBanca = leerEntero("bancaCantidad");
        List<Pokemon> banca = new ArrayList<>();
        for (int i = 0; i < cantBanca; i++) {
            banca.add(parsearPokemon(leerValor("banca")));
        }

        // 2. Validaciones que no dependen de objetos (nombre vacío, cantBanca > 2...)

        // 3. Construcción
        Mazo mazo = Mazo.restaurar(composicion, restantes, tiposMazo);
        ZonaEnergia zona = new ZonaEnergia(tiposZona);
        Jugador j = new Jugador(nombre, mazo, zona);

        // 4. Restauración
        j.restaurarBanderas(puedeAtacar, yaAtaco, yaRetiro, soporteUsado, yaRetiro, energiaUsada, turboVelocidadUsado);
        j.restaurarContadores(premios, turnosJugados, turnoGlobal);
        j.restaurarMano(mano);

        if (!activoTxt.trim().equals("VACIO")) {
            Pokemon activo = parsearPokemon(activoTxt);
            j.getCampo().colocarActivo(activo);
        }

        TipoEnergia energiaActual = null;
        if (!energiaTxt.trim().equals("NINGUNO")) {
            try {
                energiaActual = TipoEnergia.valueOf(energiaTxt.trim());
            } catch (IllegalArgumentException e) {
                throw new ArchivoCorruptoException(
                    "Tipo de energía desconocido en energiaActual: '" + energiaTxt + "'.");
            }
        }
        zona.restaurarEnergiaActual(energiaActual);

        for (Pokemon p : banca) {               
            if (!j.getCampo().agregarABanco(p)) {
                throw new EstadoJuegoInvalidoException(
                    "La banca de " + j.getNombre() + " excede 2 Pokémon.");
            }
        }
        // j.restaurarContadores(...), j.restaurarBanderas(...), j.restaurarMano(mano)
        // zona.restaurarEnergiaActual(...)   (energiaTxt "NINGUNA" -> null, si no valueOf)
        // activo: si no es "VACIO", parsearPokemon(activoTxt) y colocarActivo
        // banca: agregarABanco, y si devuelve false lanza EstadoJuegoInvalidoException
        return j;
    }

    private List<TipoEnergia> parsearEnergias(String texto) throws ArchivoCorruptoException {
        List<TipoEnergia> resultado = new ArrayList<>();
        if (texto.isEmpty()) {
            return resultado;               // lista vacía, no ["" ]
        }
        for (String parte : texto.split(",")) {
            try {
                resultado.add(TipoEnergia.valueOf(parte.trim()));
            } catch (IllegalArgumentException e) {
                throw new ArchivoCorruptoException("Tipo de energía desconocido: '" + parte + "'.");
            }
        }
        return resultado;
    }

    private List<Carta> parsearCartas(String texto)
        throws ArchivoCorruptoException, CartaDesconocidaException {
        List<Carta> resultado = new ArrayList<>();
        if (texto.isEmpty()) {
            return resultado;                 
        }
        for (String nombre : texto.split(",")) {
            resultado.add(catalogo.crearCarta(nombre.trim()));
        }
        return resultado;
    }

    private List<Carta> parsearComposicion(String texto) throws PersistenciaException, ArchivoCorruptoException,
    CartaDesconocidaException{
        List<Carta> resultado = new ArrayList<>();
        if (texto.isEmpty()) {
            return resultado;
        }
        for (String par : texto.split(";")) {
            String[] partes = par.split(",");
            if (partes.length != 2) {
                throw new ArchivoCorruptoException(
                    "Composición inválida: '" + par + "' debe tener la forma nombre,cantidad.");
            }
            String nombre = partes[0].trim();
            int cantidad;
            try {
                cantidad = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                throw new ArchivoCorruptoException(
                    "Cantidad inválida para '" + nombre + "': '" + partes[1] + "'.");
            }
            if (cantidad < 1 || cantidad > Mazo.MAX_COPIAS) {
                throw new ArchivoCorruptoException(
                    "La cantidad de '" + nombre + "' debe estar entre 1 y " + Mazo.MAX_COPIAS + ".");
            }
            for (int i = 0; i < cantidad; i++) {
                resultado.add(catalogo.crearCarta(nombre));   // una instancia nueva por copia
            }
        }
        return resultado;
    }

    private Pokemon parsearPokemon(String texto)
    throws PersistenciaException, EstadoJuegoInvalidoException, CartaDesconocidaException {
        String[] partes = texto.split(";", -1);
        if (partes.length != 5) {
            throw new ArchivoCorruptoException(
                "Pokémon inválido: '" + texto + "' debe tener 5 campos "
                + "(nombre;ps;energias;turnoEntrada;turnoUltimaEvolucion).");
        }

        String nombre = partes[0].trim();
        int ps;
        int turnoEntrada;
        int turnoUltimaEvolucion;
        try {
            ps = Integer.parseInt(partes[1].trim());
            turnoEntrada = Integer.parseInt(partes[3].trim());
            turnoUltimaEvolucion = Integer.parseInt(partes[4].trim());
        } catch (NumberFormatException e) {
            throw new ArchivoCorruptoException(
                "Pokémon '" + nombre + "': PS y turnos deben ser números enteros.");
        }

        List<TipoEnergia> energias = parsearEnergias(partes[2].trim());

        Carta carta = catalogo.crearCarta(nombre);
        if (!(carta instanceof Pokemon pokemon)) {
            throw new ArchivoCorruptoException(
                "'" + nombre + "' no es un Pokémon y no puede estar en el campo.");
        }

        pokemon.restaurarEstado(ps, energias, turnoEntrada, turnoUltimaEvolucion);
        return pokemon;
    }
}
