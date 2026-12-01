#!/bin/bash
# Compila todo src/ a bin/ y copia las imágenes de la vista gráfica.
# Uso: ./scripts/compilar.sh

set -euo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$RAIZ"

IMAGENES="proyectos/poo2022/chinchon/vista/vista2D/imagenes"

echo ">> Compilando src/ en bin/..."
rm -rf bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")

# Las imágenes se cargan con getResource: tienen que estar en el classpath
mkdir -p "bin/$(dirname "$IMAGENES")"
cp -r "src/$IMAGENES" "bin/$IMAGENES"
