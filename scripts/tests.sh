#!/bin/bash
# Compila src/ y test/ y corre los tests de JUnit 5.
# Sale con código distinto de 0 si algún test falla.
# Uso: ./scripts/tests.sh

set -euo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$RAIZ"

JUNIT="lib/test/junit-platform-console-standalone-1.10.2.jar"

./scripts/compilar.sh

echo ">> Compilando test/ en bin-test/..."
rm -rf bin-test
javac -encoding UTF-8 -cp "bin:lib/*:$JUNIT" -d bin-test $(find test -name "*.java")

echo ">> Corriendo tests..."
java -jar "$JUNIT" execute \
	--class-path "bin-test:bin:lib/*" \
	--scan-classpath bin-test \
	--fail-if-no-tests \
	--disable-banner
