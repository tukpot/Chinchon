# Chinchón

Juego de cartas Chinchón multijugador en red, hecho en Java para la materia Programación Orientada a Objetos (POO 2022). Usa una arquitectura MVC distribuida con RMI, a través de la librería [`LibreriaRMIMVC`](lib/LibreriaRMIMVC.jar) de la UNLu.

![Partida en curso en la vista gráfica: mazo y pila de descarte arriba, la mano del jugador abajo y el panel de la partida a la derecha](docs/captura.png)

## Características

- Partidas de 2 o más jugadores en red: un servidor y un cliente por jugador.
- Dos vistas posibles para el cliente:
  - **Vista gráfica** (Swing), con las cartas de la baraja española.
  - **Pseudoconsola**, una vista de texto.
- Ranking de **top jugadores** (rondas cerradas por cada uno) que se guarda entre partidas en `top_jugadores.ser`.

## Reglas implementadas

- Se juega con la baraja española de 48 cartas, sin comodines.
- En su turno, cada jugador toma una carta del mazo o de la pila de descarte y después descarta una. Si el mazo se acaba, se rearma barajando la pila de descarte (menos la carta de arriba).
- Puede cerrar la ronda quien tenga la mano armada en juegos (escaleras del mismo palo o grupos del mismo número). La carta con la que corta va a la pila de descarte.
- Al cerrar, cada jugador suma los puntos de las cartas que no usó en ningún juego. Quien cierra sin cartas sobrantes resta 10 puntos.
- Quien llega a **100 puntos** queda eliminado, y gana el último jugador que queda. Si en la misma ronda todos llegan a 100, gana el que tenga menos puntos.
- Si alguien cierra con **chinchón** (las 7 cartas en escalera del mismo palo), gana la partida directamente.
- Cuando termina una partida, se arranca otra en cuanto todos vuelven a marcar «Listo para jugar». Quien se conecta con una ronda en curso juega desde la ronda siguiente.

## Requisitos

- JDK 17 o superior.
- Las dependencias ya vienen en [`lib/`](lib/) (`LibreriaRMIMVC.jar` y `miglayout15-swing.jar`). Para los tests se usa el launcher de JUnit 5 que está en [`lib/test/`](lib/test/).
- Los scripts de [`scripts/`](scripts/) son de bash (Linux, macOS o WSL).

## Compilar

```bash
./scripts/compilar.sh
```

Compila todo `src/` en `bin/` y copia las imágenes de la vista gráfica, que se cargan desde el classpath. El equivalente a mano es:

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
cp -r src/proyectos/poo2022/chinchon/vista/vista2D/imagenes \
  bin/proyectos/poo2022/chinchon/vista/vista2D/
```

## Cómo ejecutarlo

### Todo en una misma PC (para probar)

Hay dos opciones. Las dos usan el puerto `8888` para el servidor, así que no pueden correr al mismo tiempo.

#### Un solo proceso: `MultijugadorLocal`

Levanta el servidor y todos los clientes dentro de un mismo proceso, en `127.0.0.1`, sin preguntar puertos ni IP. Es la forma más rápida de probar. Primero hay que [compilar](#compilar) y después:

```bash
java -cp "bin:lib/*" proyectos.poo2022.chinchon.ejecutables.MultijugadorLocal                # 2 clientes con vista gráfica
java -cp "bin:lib/*" proyectos.poo2022.chinchon.ejecutables.MultijugadorLocal 2d consola 2d  # un cliente por argumento
```

Cada argumento abre un cliente con la vista indicada: `2d` (vista gráfica) o `consola` (pseudoconsola). Los clientes escuchan en los puertos 9999, 9998, etc. Si se cierra cualquier ventana, se cierra todo.

#### Varios procesos: `multijugador-local.sh`

El script [`scripts/multijugador-local.sh`](scripts/multijugador-local.sh) compila el proyecto (con `compilar.sh`), levanta el servidor y abre N clientes gráficos, cada uno en su propio proceso, igual que en una partida en red:

```bash
./scripts/multijugador-local.sh      # 2 clientes
./scripts/multijugador-local.sh 3    # 3 clientes
```

Cada cliente pregunta dos cosas al abrirse:

- **Puerto del cliente**: tiene que ser distinto para cada cliente (9999, 9998, …).
- **IP del servidor**: dejar `127.0.0.1`.

### En red

Con el proyecto [compilado](#compilar) en cada PC:

1. En la PC que va a hacer de servidor (escucha en el puerto `8888`):

   ```bash
   java -cp "bin:lib/*" proyectos.poo2022.chinchon.ejecutables.ServidorJuego
   ```

   Al arrancar muestra la IP de la red local que tienen que usar los clientes (saltea las interfaces de Docker, bridges y VPNs). Si la PC no tiene red, usa `127.0.0.1` y solo se puede jugar desde esa misma PC.

2. En la PC de cada jugador, abrir un cliente gráfico o de consola e ingresar el puerto del cliente y la IP que muestra el servidor (si se cancela cualquiera de los dos diálogos, el cliente se cierra):

   ```bash
   java -cp "bin:lib/*" proyectos.poo2022.chinchon.ejecutables.ConectarClienteGrafico
   java -cp "bin:lib/*" proyectos.poo2022.chinchon.ejecutables.ConectarClienteConsola
   ```

> **Linux con Wayland / KWin:** si las ventanas aparecen en blanco, exportar `_JAVA_AWT_WM_NONREPARENTING=1` antes de abrir el cliente o `MultijugadorLocal`. El script local ya lo hace.

## Tests

```bash
./scripts/tests.sh
```

Compila `src/` y `test/` y corre los tests de JUnit 5 con el launcher de `lib/test/`. Si falla algún test, sale con código distinto de 0. Por ahora cubren `ComprobadorMano`: qué manos se pueden cerrar y qué cartas quedan sin usar.

## Estructura del proyecto

El código fuente está en `src/proyectos/poo2022/chinchon/`:

| Paquete        | Contenido                                                                 |
| -------------- | ------------------------------------------------------------------------- |
| `ejecutables/` | Puntos de entrada: servidor, clientes y modos de juego local.             |
| `modelo/`      | Lógica del juego: `Juego`, `Ronda`, `Jugador`, `Mano`, `Mazo`, `Carta`…   |
| `interactuar/` | `Controlador` e interfaz remota del modelo (`IJuego`).                    |
| `vista/`       | Vistas `Vista2D` (Swing) y `PseudoConsola`, más la ventana de inicio.     |
| `utilidades/`  | `ComprobadorMano` (detecta juegos y si la mano puede cerrarse) y helpers. |
| `enumerados/`  | `Palo`, `Evento` y `EstadoPrograma`.                                      |

Fuera de `src/`:

- `test/`: tests de JUnit 5, con la misma estructura de paquetes que `src/`.
- `scripts/`: `compilar.sh`, `tests.sh` y `multijugador-local.sh`.
- `lib/`: dependencias de la aplicación; `lib/test/`, las de los tests.
- `docs/`: captura y diagrama de clases.

El diagrama de clases está en [`docs/diagrama-uml.png`](docs/diagrama-uml.png).

## Limitaciones conocidas

- El servidor no maneja desconexiones: si un cliente se cierra, la partida no puede seguir y hay que reiniciar el servidor.
