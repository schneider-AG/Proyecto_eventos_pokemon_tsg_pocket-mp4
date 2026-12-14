package modelo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import modelo.excepciones.CartaDesconocidaException;
import modelo.excepciones.MazoInvalidoException;

public class CatalogoCartas {

    private final Map<String, Supplier<Carta>> fabricas = new HashMap<>();


    public Carta crearCartaPorNombre(String nombre) throws CartaDesconocidaException {
        Supplier<Carta> fabrica = fabricas.get(nombre);
        if (fabrica == null) throw new CartaDesconocidaException("Carta desconocida: '" + nombre + "'.");
        return fabrica.get();
    }

    public Mazo crearMazoPredefinido(int opcion) throws MazoInvalidoException {
        List<TipoEnergia> tipoEnergia = new ArrayList<>();

        if (opcion == 1) {
            tipoEnergia.add(TipoEnergia.FUEGO);
            tipoEnergia.add(TipoEnergia.AGUA);
            return new Mazo(armarMazoFuegoAgua(), tipoEnergia);
        }else if (opcion == 2) {
            tipoEnergia.add(TipoEnergia.ELECTRICO);
            tipoEnergia.add(TipoEnergia.PSIQUICO);
            return new Mazo(armarMazoElectricoPsiquico(), tipoEnergia);
        }
        else if (opcion == 3) {
            return new Mazo(armarMazoCampeones(), null);
        }
        return null;
    }
    

    public List<String> getNombreMazos() {
        List<String> nombres = new ArrayList<>();
        nombres.add("Mazo Fuego/Agua");
        nombres.add("Mazo Eléctrico/Psíquico");
        nombres.add("Mazo Campeones de Gimnasio");
        nombres.add("Mazo Personalizado");
        return nombres;
    }

    
    private List<Carta> armarMazoFuegoAgua() {
        List<Carta> cartas = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            cartas.add(crearCharmander());
            cartas.add(crearCharmeleon());
            cartas.add(crearSquirtle());
            cartas.add(crearWartortle());
            cartas.add(crearMagikarp());
            cartas.add(new PokeBall());
        }
        cartas.add(crearCharizard());
        cartas.add(crearBlastoise());
        cartas.add(crearGyarados());
        cartas.add(crearMoltresEx());
        cartas.add(new InvestigacionDelProfesor());
        cartas.add(new Pocion());
        cartas.add(new Misty());
        cartas.add(new TurboVelocidad());
        return cartas;
    }

    private List<Carta> armarMazoElectricoPsiquico() {
        List<Carta> cartas = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
        cartas.add(crearPikachu());
        cartas.add(crearRaichu());
        cartas.add(crearJigglypuff());
        cartas.add(crearWigglytuff());
        cartas.add(crearMewtwoEx());
        cartas.add(new InvestigacionDelProfesor());
        cartas.add(new Pocion());
        cartas.add(new PokeBall());
    }
        cartas.add(crearZapdosEx());
        cartas.add(crearSnorlax());
        cartas.add(new Misty());
        cartas.add(new TurboVelocidad());
        return cartas;
    }


    private List<Carta> armarMazoCampeones() {
        List<Carta> cartas = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            cartas.add(crearPikachu());
            cartas.add(crearCharmander());
            cartas.add(crearJigglypuff());
            cartas.add(crearMewtwoEx());
            cartas.add(new InvestigacionDelProfesor());
            cartas.add(new Pocion());
            cartas.add(new PokeBall());
        }
        cartas.add(crearRaichu());
        cartas.add(crearCharmeleon());
        cartas.add(crearWigglytuff());
        cartas.add(crearZapdosEx());
        cartas.add(new Misty());
        cartas.add(new TurboVelocidad());
        return cartas;
    }

    /** Una copia de cada carta distinta del juego, para el editor. */
    public List<Carta> getTodasLasCartas() {
        List<Carta> cartas = new ArrayList<>();
        cartas.add(crearCharmander());
        cartas.add(crearCharmeleon());
        cartas.add(crearCharizard());
        cartas.add(crearSquirtle());
        cartas.add(crearWartortle());
        cartas.add(crearBlastoise());
        cartas.add(crearMagikarp());
        cartas.add(crearGyarados());
        cartas.add(crearPikachu());
        cartas.add(crearRaichu());
        cartas.add(crearJigglypuff());
        cartas.add(crearWigglytuff());
        cartas.add(crearSnorlax());
        cartas.add(crearMewtwoEx());
        cartas.add(crearZapdosEx());
        cartas.add(crearMoltresEx());
        cartas.add(crearArticunoEx());
        cartas.add(new InvestigacionDelProfesor());
        cartas.add(new Pocion());
        cartas.add(new PokeBall());
        cartas.add(new Misty());
        cartas.add(new TurboVelocidad());
        return cartas;
    }

    public Mazo crearMazoPersonalizado(List<String> nombres) throws MazoInvalidoException {
        if (nombres == null || nombres.isEmpty()) {
            throw new MazoInvalidoException("No hay cartas en el mazo.");
        }
        
        List<Carta> cartas = new ArrayList<>();
        
        for (String nombre : nombres) {
            try {
                // Crea SOLO la instancia de la carta solicitada y valida si existe
                cartas.add(crearCarta(nombre));
            } catch (CartaDesconocidaException e) {
                throw new MazoInvalidoException(e.getMessage());
            }
        }
        
        return new Mazo(cartas, null); // null: Mazo calcula los tipos de energía por defecto
    }

    public Carta crearCarta(String nombre) throws CartaDesconocidaException {
        if (nombre == null || nombre.isBlank()) {
            throw new CartaDesconocidaException("El nombre de la carta está vacío.");
        }
        return switch (nombre) {
            // Pokémon básicos
            case "Charmander"  -> crearCharmander();
            case "Squirtle"    -> crearSquirtle();
            case "Magikarp"    -> crearMagikarp();
            case "Pikachu"     -> crearPikachu();
            case "Jigglypuff"  -> crearJigglypuff();
            case "Snorlax"     -> crearSnorlax();
            // Pokémon ex
            case "Moltres ex"  -> crearMoltresEx();
            case "Articuno ex" -> crearArticunoEx();
            case "Mewtwo ex"   -> crearMewtwoEx();
            case "Zapdos ex"   -> crearZapdosEx();
            // Fase 1
            case "Charmeleon"  -> crearCharmeleon();
            case "Wartortle"   -> crearWartortle();
            case "Gyarados"    -> crearGyarados();
            case "Raichu"      -> crearRaichu();
            case "Wigglytuff"  -> crearWigglytuff();
            // Fase 2
            case "Charizard"   -> crearCharizard();
            case "Blastoise"   -> crearBlastoise();
            // Entrenadores
            case "Poke Ball"                  -> new PokeBall();
            case "Investigacion del Profesor" -> new InvestigacionDelProfesor();
            case "Pocion"                     -> new Pocion();
            case "Misty"                      -> new Misty();
            case "Turbo Velocidad"            -> new TurboVelocidad();
            default -> throw new CartaDesconocidaException(
                "La carta '" + nombre + "' no existe en el catálogo.");
        };
    }

private PokemonFase1 crearRaichu() {
    PokemonFase1 p = new PokemonFase1(
        "Raichu", 
        "/Cartas_POCKETCG/Raichu.png",
        TipoEnergia.ELECTRICO, 
        (short)100, 
        (short)100, 
        (byte)1, 
        "Pikachu");

    p.agregarAtaque(new Ataque(
        "Trueno", 
        2, 
        TipoEnergia.ELECTRICO, 
        60));
        return p;
}
private PokemonFase1 crearCharmeleon() {
    PokemonFase1 p = new PokemonFase1(
        "Charmeleon",
        "/Cartas_POCKETCG/Charmeleon.png",
        TipoEnergia.FUEGO, 
        (short)90, 
        (short)90, 
        (byte)2, 
        "Charmander");
    p.agregarAtaque(new Ataque(
        "Garra Ignea",
        2, 
        TipoEnergia.FUEGO, 
        50)); return p;
}
private PokemonFase2 crearCharizard() {
    PokemonFase2 p = new PokemonFase2(
        "Charizard", 
        "/Cartas_POCKETCG/Charizard.png",
        TipoEnergia.FUEGO, 
        (short)150, 
        (short)150, 
        (byte)2, 
        "Charmeleon");
    p.agregarAtaque(new Ataque(
        "Giro Fuego", 
        4, 
        TipoEnergia.FUEGO, 
        120)); return p;
}
private PokemonFase1 crearWartortle() {
    PokemonFase1 p = new PokemonFase1(
        "Wartortle", 
        "/Cartas_POCKETCG/Wartortle.png",
        TipoEnergia.AGUA, 
        (short)80, 
        (short)80, 
        (byte)1, 
        "Squirtle");
    p.agregarAtaque(new Ataque(
        "Salpicadura", 
        2, 
        TipoEnergia.AGUA, 
        40)); return p;
}
private PokemonFase2 crearBlastoise() {
    PokemonFase2 p = new PokemonFase2(
    "Blastoise", 
    "/Cartas_POCKETCG/Blastoise.png",
    TipoEnergia.AGUA,
    (short)150,
    (short)150,
    (byte)3,
        "Wartortle");
    p.agregarAtaque(new Ataque(
        "Hidrobomba",
        3, 
        TipoEnergia.AGUA,
        100)); return p;
}
private PokemonFase1 crearWigglytuff() {
    PokemonFase1 p = new PokemonFase1(
        "Wigglytuff",
        "/Cartas_POCKETCG/Wigglytuff.png",
        TipoEnergia.INCOLORO, 
        (short)110,
        (short)110, 
        (byte)2,
        "Jigglypuff");
    p.agregarAtaque(new Ataque(
        "Bofeton", 
        2,
        TipoEnergia.INCOLORO, 
        50)); return p;
}
private PokemonFase1 crearGyarados() {
    PokemonFase1 p = new PokemonFase1(
        "Gyarados",
        "/Cartas_POCKETCG/Gyarados.png",
        TipoEnergia.AGUA, 
        (short)150,
        (short)150, 
        (byte)4,
        "Magikarp");
    p.agregarAtaque(new Ataque(
        "Hiperrayo",
        4,
        TipoEnergia.AGUA,
        100)); return p;
}


private PokemonBasico crearCharmander() {

    PokemonBasico charmander =
        new PokemonBasico(
            "Charmander",
            "/Cartas_POCKETCG/Charmander.png",
            TipoEnergia.FUEGO,
            (short)60,
            (short)60,
            (byte)1 
        );

    charmander.agregarAtaque(
        new Ataque(
            "Ascuas",
            1,
            TipoEnergia.FUEGO,
            30
        )
    );

    return charmander;
}

private PokemonBasico crearSquirtle() {

    PokemonBasico squirtle =
        new PokemonBasico(
            "Squirtle",
            "/Cartas_POCKETCG/Squirtle.png",
            TipoEnergia.AGUA,
            (short)60,
            (short)60,
            (byte)1
        );

    squirtle.agregarAtaque(
        new Ataque(
            "Placaje",
            1,
            TipoEnergia.AGUA,
            20
        )
    );


    return squirtle;
}

private PokemonBasico crearPikachu() {

    PokemonBasico pikachu =
        new PokemonBasico(
            "Pikachu",
            "/Cartas_POCKETCG/Pikachu.png",
            TipoEnergia.ELECTRICO,
            (short)60,
            (short)60,
            (byte)1
        );

    pikachu.agregarAtaque(
        new Ataque(
            "Mordisco",
            1,
            TipoEnergia.ELECTRICO,
            20
        )
    );

    return pikachu;
}

private PokemonEx crearMewtwoEx() {

    PokemonEx mewtwo =
        new PokemonEx(
            "Mewtwo ex",
            "/Cartas_POCKETCG/Mewtwo_ex.png",
            TipoEnergia.PSIQUICO,
            (short)150,
            (short)150,
            (byte)1
        );

    mewtwo.agregarAtaque(
        new Ataque(
            "Ataque Psíquico",
            2,
            TipoEnergia.PSIQUICO,
            50
        )
    );

    mewtwo.agregarAtaque(
        new Ataque(
            "Psicorrayo",
            3,
            TipoEnergia.PSIQUICO,
            150
        )
    );

    return mewtwo;
}

private PokemonEx crearZapdosEx() {

    PokemonEx zapdos =
        new PokemonEx(
            "Zapdos ex",
            "/Cartas_POCKETCG/Zapdos_ex.png",
            TipoEnergia.ELECTRICO,
            (short)130,
            (short)130,
            (byte)1
        );

    zapdos.agregarAtaque(
        new Ataque(
            "Picotazo",
            1,
            TipoEnergia.ELECTRICO,
            30
        )
    );

    zapdos.agregarAtaque(
        new Ataque(
            "Tormenta Eléctrica",
            3,
            TipoEnergia.ELECTRICO,
            100
        )
    );

    return zapdos;
}

private PokemonBasico crearMagikarp() {

    PokemonBasico magikarp =
        new PokemonBasico(
            "Magikarp",
            "/Cartas_POCKETCG/Magikarp.png",
            TipoEnergia.AGUA,
            (short)30,
            (short)30,
            (byte)1
        );

    magikarp.agregarAtaque(
        new Ataque(
            "Chapoteo",
            1,
            TipoEnergia.AGUA,
            10
        )
    );

    return magikarp;
}

private PokemonBasico crearJigglypuff() {

    PokemonBasico jigglypuff =
        new PokemonBasico(
            "Jigglypuff",
            "/Cartas_POCKETCG/Jigglypuff.png",
            TipoEnergia.INCOLORO,
            (short)70,
            (short)70,
            (byte)1
        );

    jigglypuff.agregarAtaque(
        new Ataque(
            "Golpe",
            1,
            TipoEnergia.INCOLORO,
            20
        )
    );

    return jigglypuff;
}

private PokemonBasico crearSnorlax() {

    PokemonBasico snorlax =
        new PokemonBasico(
            "Snorlax",
            "/Cartas_POCKETCG/Snorlax.png",
            TipoEnergia.INCOLORO,
            (short)150,
            (short)150,
            (byte)1
        );

    snorlax.agregarAtaque(
        new Ataque(
            "Golpe cuerpo",
            3,
            TipoEnergia.INCOLORO,
            100
        )
    );


    return snorlax;
}

private PokemonEx crearMoltresEx() {

    PokemonEx moltres =
        new PokemonEx(
            "Moltres ex",
            "/Cartas_POCKETCG/Moltres_ex.png",
            TipoEnergia.FUEGO,
            (short)130,
            (short)130,
            (byte)1
        );

    moltres.agregarAtaque(
        new Ataque(
            "Aleteo",
            1,
            TipoEnergia.FUEGO,
            30
        )
    );

    moltres.agregarAtaque(
        new Ataque(
            "Danza infernal",
            3,
            TipoEnergia.FUEGO,
            70
        )
    );

    return moltres;
}

private PokemonEx crearArticunoEx() {

    PokemonEx articuno =
        new PokemonEx(
            "Articuno ex",
            "/Cartas_POCKETCG/Articuno_ex.png",
            TipoEnergia.AGUA,
            (short)130,
            (short)130,
            (byte)1
        );

    articuno.agregarAtaque(
        new Ataque(
            "Viento Helado",
            1,
            TipoEnergia.AGUA,
            30
        )
    );

    articuno.agregarAtaque(
        new Ataque(
            "Ventisca",
            3,
            TipoEnergia.AGUA,
            100
        )
    );

    return articuno;
}

}
