#!/bin/bash
# Compila el proyecto, levanta el servidor y abre N clientes gráficos en esta PC.
# Uso: ./multijugador-local.sh [cantidad_de_clientes]   (default: 2)
#
# En los diálogos de cada cliente:
#   - Puerto del cliente: uno distinto para cada uno (9999, 9998, ...)
#   - IP del servidor: dejar 127.0.0.1
#
# Para no pasar por los diálogos, MultijugadorLocal levanta servidor y clientes
# en un solo proceso:
#   java -cp "bin:lib/*" proyectos.poo2022.chinchon.ejecutables.MultijugadorLocal [2d|consola ...]
#
# Cuando se cierran todos los clientes, el servidor se apaga solo
# (no soporta desconexiones: con un cliente cerrado la partida no arranca).

set -euo pipefail

CLIENTES="${1:-2}"
RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../../../.." && pwd)"
cd "$RAIZ"

CP="bin:lib/*"
PAQUETE="proyectos.poo2022.chinchon.ejecutables"
# Sin esto, en KWin/Wayland (XWayland) las ventanas Swing se ven vacías
export _JAVA_AWT_WM_NONREPARENTING=1

echo ">> Compilando..."
rm -rf bin
javac -encoding UTF-8 -nowarn -cp "lib/*" -d bin \
	$(find src -name "*.java") 2>&1 | grep -v "^Note:" || true
# Las imágenes se cargan con getResource: tienen que estar en el classpath
cp -r src/proyectos/poo2022/chinchon/vista/vista2D/imagenes bin/proyectos/poo2022/chinchon/vista/vista2D/

PIDS=()
LOG_SERVIDOR="$(mktemp)"
limpiar() {
	kill "${PIDS[@]}" 2>/dev/null || true
	rm -f "$LOG_SERVIDOR"
}
trap limpiar EXIT INT TERM

echo ">> Levantando servidor..."
java -cp "$CP" "$PAQUETE.ServidorJuego" > >(tee "$LOG_SERVIDOR") 2>&1 &
SERVIDOR=$!
PIDS+=("$SERVIDOR")

for _ in $(seq 1 30); do
	grep -q "corriendo" "$LOG_SERVIDOR" && break
	if ! kill -0 "$SERVIDOR" 2>/dev/null; then
		echo "!! El servidor terminó antes de arrancar" >&2
		exit 1
	fi
	sleep 0.5
done
grep -q "corriendo" "$LOG_SERVIDOR" || { echo "!! El servidor no arrancó a tiempo" >&2; exit 1; }

CLIENTE_PIDS=()
for i in $(seq 1 "$CLIENTES"); do
	echo ">> Abriendo cliente $i (puerto sugerido: $((10000 - i)))"
	java -cp "$CP" "$PAQUETE.ConectarClienteGrafico" &
	CLIENTE_PIDS+=($!)
	PIDS+=($!)
done

echo ">> Listo. Ctrl+C para cerrar todo."
wait "${CLIENTE_PIDS[@]}" || true
echo ">> Se cerraron los clientes, apagando servidor."
