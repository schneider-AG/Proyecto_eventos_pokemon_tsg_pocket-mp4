# Pokémon TCG Pocket — Mini Proyecto 4

Simulación del juego de cartas **Pokémon TCG Pocket** (expansión *Genetic Apex*) en **Java 21**, jugable por **consola** o por **interfaz gráfica (Swing)** con arquitectura **MVC**. Esta entrega agrega **persistencia en archivos de texto**, **excepciones propias** y **estructuras de datos justificadas**. No se agregaron cartas ni reglas nuevas.

## Integrantes

| Nombre | Código | Grupo | GitHub |
| --- | --- | --- | --- |
| Samuel Mendoza Padilla | 2569299 | 3743 | [@LegendUser-Code](https://github.com/LegendUser-Code) |
| Juan José Bonilla Moya | 2569254 | 3743 | [@juanjosebonilla](https://github.com/juanjosebonilla) |
| Schneider Álvarez Gil | 2569328 | 3743 | [@schneider-AG](https://github.com/schneider-AG) |

## Descripción del juego

Duelo por turnos entre dos entrenadores con mazos de exactamente 20 cartas (máximo 2 copias por carta y al menos 6 Pokémon básicos). En cada turno el jugador roba una carta, recibe una energía, puede jugar entrenadores, colocar Pokémon en el banco, evolucionar, retirar al activo y atacar una vez. Gana quien acumule 3 puntos de premio, o si el rival se queda sin cartas en el mazo o sin Pokémon en juego. Los Pokémon-ex otorgan 2 puntos de premio.

## Instrucciones de ejecución

**Requisito:** JDK 21. No se usan librerías externas.

Las rutas de los archivos de guardado son relativas (`src/persistencia/...`), así que **el programa debe ejecutarse desde la raíz del proyecto**.

```bash
git clone git@github.com:schneider-AG/Proyecto_eventos_pokemon_tsg_pocket-mp4.git
cd Proyecto_eventos_pokemon_tsg_pocket-mp4

# Compilar
javac -encoding UTF-8 -d out $(find src -name "*.java")

# Ejecutar
java -cp out App
```

Al iniciar, el programa pregunta el modo de juego:

1. **Consola**: menús numerados.
2. **Interfaz gráfica (GUI)**: ventanas, botones y diálogos.

Con ambos modos se pueden guardar y cargar partidas y mazos.

## Arquitectura MVC

```
          acciones del usuario               llama / modifica
 ┌───────┐ ────────────────────▶ ┌──────────────┐ ────────────────▶ ┌────────┐
 │ Vista │                       │ Controlador  │                   │ Modelo │
 └───────┘ ◀──────────────────── └──────────────┘ ◀──────────────── └────────┘
 (Consola / GUI)   actualiza vista    atrapa excepciones     estado / excepciones
                                            │
                                            ▼
                                     ┌──────────────┐
                                     │ Persistencia │  (archivos .txt)
                                     └──────────────┘
```

| Paquete | Contenido |
| --- | --- |
| `modelo` | Cartas, jugador, mazo, campo, reglas del turno (`MotorJuego`) y excepciones propias (`modelo.excepciones`). Sin `System.out`, `Scanner` ni Swing. |
| `vista` | Interfaz `VistaJuego` con dos implementaciones: `VistaConsola` y `VistaGUI`. |
| `controlador` | `ControladorJuego`: único que modifica el modelo; atrapa las excepciones y le pide a la vista mostrar el mensaje. |
| `persistencia` | Lectura y escritura de mazos y partidas. Ninguna vista toca archivos. |
| `pruebas` | `PruebasMVC`: verificaciones automáticas de la separación MVC. |

`App.java` solo elige el modo e instancia la vista correspondiente; el controlador es el mismo para ambas.

## Persistencia

Todo se guarda en archivos de texto con `java.io` / `java.nio`. La lectura y escritura vive en el paquete `persistencia`, nunca en las vistas.

| Archivo | Contenido | Clases |
| --- | --- | --- |
| `src/persistencia/datosMazo.txt` | Mazo personalizado | `GuardarMazo`, `CargarMazo` |
| `src/persistencia/datosPartida.txt` | Partida en curso | `PersistenciaPartida` (guardar), `CargarPartida` (cargar) |

### Formato del mazo (`datosMazo.txt`)

Un nombre de carta por línea, 20 líneas. Las líneas vacías se ignoran. Al cargar, el mazo se valida con las reglas del juego.

```
Pikachu
Pikachu
Charmander
...
Poké Ball
```

Se guarda un único mazo personalizado: guardar uno nuevo reemplaza el anterior.

### Formato de la partida (`datosPartida.txt`)

Formato `clave=valor`, línea por línea y **en orden fijo**. Empieza con la cabecera `PARTIDA_V1`, sigue `turno=N` y luego dos secciones, `[JUGADOR1]` y `[JUGADOR2]`.

```
PARTIDA_V1
turno=4
[JUGADOR1]
nombre=Ash
premios=0
turnosJugados=2
turnoGlobal=4
yaAtaco=false
puedeAtacar=true
energiaUsada=true
soporteUsado=false
turboVelocidadUsado=false
yaRetiro=false
energiaActual=FUEGO
tiposPosibles=FUEGO,AGUA
tiposEnergiaMazo=FUEGO,AGUA
mano=Poción,Squirtle,Poké Ball
mazoComposicion=Charmander,2;Squirtle,2;Poción,2;...
mazoRestante=Charmander,Squirtle,...
activo=Charmander;40;FUEGO,FUEGO;1;0
bancaCantidad=1
banca=Squirtle;60;;2;0
[JUGADOR2]
...
```

| Campo | Significado |
| --- | --- |
| `turno`, `turnosJugados`, `turnoGlobal` | Contadores de turno |
| `premios` | Puntos de premio (x/3) |
| `yaAtaco`, `puedeAtacar`, `energiaUsada`, `soporteUsado`, `turboVelocidadUsado`, `yaRetiro` | Banderas de acciones del turno actual (`true`/`false`) |
| `energiaActual` | Energía disponible en la zona de energía, o `NINGUNO` |
| `tiposPosibles` | Tipos que puede generar la zona de energía |
| `tiposEnergiaMazo` | Tipos de energía del mazo |
| `mano` | Nombres de las cartas en mano, separados por coma |
| `mazoComposicion` | Mazo original: `nombre,cantidad` separados por `;` |
| `mazoRestante` | Cartas que quedan por robar, en orden (la cima queda al final) |
| `activo` / `banca` | Pokémon: `nombre;PS;energías;turnoEntrada;turnoUltimaEvolucion`. `activo=VACIO` si no hay |
| `bancaCantidad` | Cantidad de líneas `banca=` que siguen (máximo 2) |

Tipos de energía válidos: `FUEGO`, `AGUA`, `ELECTRICO`, `PSIQUICO`, `INCOLORO`.

Al cargar, `CargarPartida` primero lee y valida todos los campos, luego reconstruye el mazo, la zona de energía y el jugador, y restaura banderas, contadores, mano y campo. La partida queda en el mismo estado en que se guardó.

### Archivos de ejemplo incluidos

- `src/persistencia/datosMazo.txt`: mazo de ejemplo.
- `src/persistencia/datosPartida.txt`: partida guardada de ejemplo.

## Excepciones propias

Paquete `modelo.excepciones`. El modelo y la persistencia las lanzan, el `ControladorJuego` las atrapa y la vista muestra un mensaje claro con `mostrarError`. No hay `catch` vacíos en el código del juego.

| Excepción | Extiende | Se lanza cuando | Dónde se lanza | Dónde se maneja |
| --- | --- | --- | --- | --- |
| `MazoInvalidoException` | `Exception` | El mazo no cumple 20 cartas, máx. 2 copias y mín. 6 básicos | `Mazo`, `CatalogoCartas` | `ControladorJuego` (`iniciarPartida`, `cargarPartida`, `guardarMazoPersonalizado`) |
| `AccionNoPermitidaException` | `Exception` | Se intenta una jugada que no se puede hacer en el estado actual del turno | `MotorJuego` | `ControladorJuego` (`atacar`) |
| `EstadoJuegoInvalidoException` | `Exception` | La partida se crea o restaura con datos inconsistentes (p. ej. banca con más de 2 Pokémon) | `Jugador`, `Pokemon`, `MotorJuego`, `CargarPartida` | `ControladorJuego` |
| `CartaDesconocidaException` | `Exception` | Un nombre de carta no existe en el catálogo | `CatalogoCartas` | `ControladorJuego` (`cargarPartida`) |
| `PersistenciaException` | `Exception` | Falla al guardar, leer o interpretar un archivo | `GuardarMazo`, `CargarMazo`, `PersistenciaPartida`, `CargarPartida` | `ControladorJuego` |
| `ArchivoCorruptoException` | `PersistenciaException` | El archivo está mal formado: línea inesperada, número inválido, energía desconocida | `CargarPartida` | `ControladorJuego` (`cargarPartida`) |
| `ArchivoNoEncontradoException` | `IOException` | No existe el archivo de partida | `CargarPartida` | `ControladorJuego` (`cargarPartida`): muestra "No hay ninguna partida guardada." |

## Estructuras de datos

| Estructura | Dónde se usó | Por qué |
| --- | --- | --- |
| `ArrayDeque` (`Deque<Carta>`) | `Mazo.cartas` | El mazo funciona como pila: robar con `removeLast()` y devolver cartas al final son O(1). Una lista tendría que desplazar elementos. Además permite quitar el primer básico (Poké Ball) con `iterator.remove()` |
| `HashMap<String, Integer>` | `Mazo.cumpleReglas` | Cuenta las copias de cada carta por nombre en una sola pasada O(1) por carta, para validar el máximo de 2 copias sin recorrer conteos previos |
| `HashMap<String, Integer>` | `PersistenciaPartida` | Agrupa el mazo en pares `nombre,cantidad` para guardarlo de forma compacta en `mazoComposicion` |
| `HashMap<String, Supplier<Carta>>` | `CatalogoCartas` | Busca por nombre la fábrica de cada carta en O(1) y crea una instancia nueva por copia, necesario al cargar mazos y partidas desde texto |
| `LinkedHashMap<String, CartaVista>` | `EditorMazo` (GUI) | Indexa el catálogo por nombre y conserva el orden de inserción para mostrar las cartas siempre en el mismo orden |
| `ArrayList` | Mano, banco, composición del mazo | La mano y el banco se acceden por índice (menús y clics) y son pequeños; la lista es la estructura natural |

## Flujo de trabajo en GitHub

Una rama por tarea (`feature/persistencia`, `feature/excepciones`, `feature/estructuras`, `docs/...`), commits descriptivos y Pull Requests revisados hacia `main`.