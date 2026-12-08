package vista;
import modelo.TipoEnergia;

public class IconosEnergia {

    public String getRutaEnergia(TipoEnergia energia){
        switch(energia){
            case FUEGO:
                return "src/Cartas_POCKETCG/EnergiaFuego.png";
            case AGUA:
                return "src/Cartas_POCKETCG/EnergiaAgua.png";
            case ELECTRICO:
                return "src/Cartas_POCKETCG/EnergiaElectrica.png";
            case PSIQUICO:
                return "src/Cartas_POCKETCG/EnergiaPsiquica.png";
            default:
                return null;
        }
        }
    }
