#!/bin/sh
# Compila e executa o projeto (Linux/macOS).
set -e
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out $(find src -name "*.java")
mkdir -p resultados
java -Xmx4g -cp out Main 0.15 resultados | tee resultados/saida_execucao.txt
