#!/bin/sh
# Compile les fichiers de src puis ouvre l'application
cd "$(dirname "$0")" || exit 1
mkdir -p build
javac -encoding UTF-8 -cp "lib/*" -d build src/*.java && java -cp "build:lib/*" FenetrePrincipale
