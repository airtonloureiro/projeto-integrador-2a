#!/usr/bin/env bash
# Script para compilar e executar a Agenda Telefonica (Linux / macOS).
# Uso: bash compilar-e-rodar.sh
set -e

DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$DIR"

JAR="lib/postgresql-42.7.4.jar"

echo ">> Compilando..."
mkdir -p bin
javac -cp "$JAR" -d bin src/*.java

echo ">> Executando..."
# No classpath, ':' separa entradas no Linux/macOS.
java -cp "bin:$JAR" AgendaTeste
