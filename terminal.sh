#!/bin/bash
# Roda a versão do TERMINAL (o Main.java apresentado em POO), sem banco de dados.
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out src/*.java || exit 1
java -cp "out:lib/*" Main
