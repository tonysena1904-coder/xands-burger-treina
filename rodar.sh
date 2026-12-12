#!/bin/bash
# Compila as classes e liga o site da Xands Burger (Mac)
# Uso: no Terminal, dentro desta pasta:  ./rodar.sh

cd "$(dirname "$0")"

if ! ls lib/*.jar >/dev/null 2>&1; then
  echo "ERRO: coloque o arquivo mysql-connector-j-....jar dentro da pasta lib (veja o LEIA-ME.md)"
  exit 1
fi

echo "Compilando..."
rm -rf out
javac -encoding UTF-8 -d out src/*.java || exit 1

echo "Iniciando..."
java -cp "out:lib/*" Servidor
