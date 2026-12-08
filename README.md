# Pokémon TCG Pocket — Mini Proyecto 3 (MVC)

Simulación por turnos del juego de cartas **Pokémon TCG Pocket** (expansión *Genetic Apex*) en **Java 21**, sin librerías externas.
La misma partida se puede jugar por **consola** o por **interfaz gráfica (Swing)**: cambiar de modo solo implica instanciar otra vista; el modelo y el controlador no cambian.

## Integrantes

| Nombre | Código | Grupo | GitHub |
| --- | --- | --- | --- |
| Samuel Mendoza Padilla | 2569299 | 3743 | [@LegendUser-Code](https://github.com/LegendUser-Code) |
| Juan José Bonilla Moya | 2569254 | 3743 | [@juanjosebonilla](https://github.com/juanjosebonilla) |
| Schneider Álvarez Gil | 2569328 | 3743 | [@schneider-AG](https://github.com/schneider-AG) |

## Descripción del juego

Dos entrenadores se enfrentan en el mismo computador, por turnos, con un mazo de 20 cartas cada uno.

- **Cartas:** 10 Pokémon (básicos y *ex*), 7 evoluciones (Fase 1 y Fase 2) y 5 cartas de entrenador (Investigación del Profesor, Poción, Poké Ball, Turbo Velocidad y Misty).
- **Mazo:** exactamente 20 cartas, máximo 2 copias de cada una y al menos 6 Pokémon básicos. Se baraja al inicio y hay *mulligan* si la mano inicial no tiene un básico.
- **Turno:** robar carta, recibir energía de la zona de energía, jugar entrenadores (los Soportes, máximo 1 por turno), bajar básicos al banco, evolucionar, retirar al activo y atacar una vez. El primer jugador no ataca en su primer turno.
- **Combate:** el ataque exige las energías requeridas; las debilidades suman +20 de daño.
- **Victoria:** acumular 3 puntos de premio (los Pokémon *ex* dan 2), que el rival no pueda robar por mazo vacío, o que el rival se quede sin Pokémon en juego.

## Requisitos

- JDK 21 o superior
- Git Bash (o cualquier terminal)

## Instrucciones de ejecución

Todos los comandos se ejecutan desde la **raíz del repositorio**.

**1. Compilar**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

**2. Ejecutar**

```bash
java -cp out App
```

Al iniciar, el programa pregunta el modo:

```
=== Pokémon TCG Pocket ===
1. Consola
2. Interfaz gráfica (GUI)
0. Salir
```

| Modo | Qué hacer |
| --- | --- |
| **Consola** | Escribir `1`. Los nombres, mazos y acciones se eligen con menús numerados. |
| **GUI** | Escribir `2`. Se abre la ventana de Swing; el resto se maneja con clics y botones. |

> La GUI necesita un entorno con pantalla. En un servidor sin interfaz gráfica usa el modo consola.

## Arquitectura MVC

```mermaid
flowchart LR
    U([Usuario])

    subgraph VISTA["Vista (paquete vista)"]
        VJ["«interface»<br/>VistaJuego"]
        VC[VistaConsola]
        VG[VistaGUI]
        VC -. implementa .-> VJ
        VG -. implementa .-> VJ
    end

    subgraph CONTROLADOR["Controlador (paquete controlador)"]
        C[ControladorJuego]
    end

    subgraph MODELO["Modelo (paquete modelo)"]
        M["MotorJuego<br/>Jugador · Mazo · Cartas<br/>CampoDeBatalla · ..."]
        E["EstadoJuego<br/>(snapshot de solo lectura)"]
        M --> E
    end

    U -- "interactúa" --> VC
    U -- "interactúa" --> VG
    VC -- "acciones" --> C
    VG -- "acciones" --> C
    C -- "valida y modifica" --> M
    E -- "estado" --> C
    C -- "mostrarEstado / mostrarMensaje / ..." --> VJ
```

**Cómo se relacionan**

- **Modelo (`modelo`)**: toda la lógica del juego (cartas, jugadores, mazo, turnos, combate, evolución y condiciones de victoria). No tiene `System.out`, `Scanner` ni código de Swing/AWT. Para mostrarse, entrega un `EstadoJuego`, una foto de solo lectura que no expone las entidades mutables.
- **Vista (`vista`)**: `VistaJuego` es la interfaz común, con dos implementaciones: `VistaConsola` y `VistaGUI`. La vista solo muestra el estado y envía las acciones del usuario al controlador; nunca modifica el modelo.
- **Controlador (`controlador`)**: `ControladorJuego` recibe las acciones desde la vista, las valida, se las pasa al modelo y, después de cada acción, le pide a la vista que se actualice. Solo conoce la interfaz `VistaJuego`, así que funciona igual con cualquiera de las dos vistas.
- **Cambio de vista**: en `App.java` solo cambia la línea que instancia la vista (`new VistaConsola(...)` o `new VistaGUI()`); el controlador y el modelo se reutilizan sin tocarlos.

## Estructura del proyecto

```
src/
├── App.java                  # Punto de entrada: elige el modo e instancia la vista
├── controlador/              # ControladorJuego
├── modelo/                   # Lógica del juego y EstadoJuego
├── vista/                    # VistaJuego, VistaConsola, VistaGUI y paneles Swing
└── pruebas/                  # PruebasMVC
```

## Pruebas

Las pruebas usan solo Java SE (sin JUnit). Después de compilar:

```bash
java -cp out pruebas.PruebasMVC
```

Verifican, entre otras cosas:

- Que el modelo no contiene `System.out`, `Scanner`, Swing ni AWT.
- Que el controlador solo depende de la interfaz `VistaJuego` y no menciona `VistaConsola` ni `VistaGUI`.
- Que el controlador funciona con una vista de prueba y con `VistaConsola` usando entrada simulada.
- Que las acciones antes de iniciar la partida y los mazos inválidos se rechazan con un mensaje de error.

### Verificación manual de ambos modos

| Escenario | Consola | GUI |
| --- | --- | --- |
| Iniciar partida con nombres y mazos válidos | ☐ | ☐ |
| Iniciar con datos inválidos muestra error | ☐ | ☐ |
| Adjuntar energía, jugar entrenador y bajar Pokémon al banco | ☐ | ☐ |
| Evolucionar un Pokémon (y ver bloqueada la evolución en el primer turno) | ☐ | ☐ |
| Atacar con debilidad y ver el daño aplicado | ☐ | ☐ |
| Retirar al Pokémon activo | ☐ | ☐ |
| Reemplazo del activo al ser derrotado | ☐ | ☐ |
| Terminar un duelo y anunciar al ganador | ☐ | ☐ |
