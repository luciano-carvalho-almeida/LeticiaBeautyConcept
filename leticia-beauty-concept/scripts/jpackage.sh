#!/usr/bin/env bash
# Gera o executável (Linux/macOS) - pasta com o programa e o Java embutido.
set -e
cd "$(dirname "$0")/.."
mvn -q clean package -Dmaven.test.skip=true
JAR=bellagestao-1.0.0-fat.jar
rm -rf target/jpackage-input && mkdir -p target/jpackage-input
cp "target/$JAR" target/jpackage-input/
jpackage --type app-image \
  --name "LeticiaBeautyConcept" --app-version 1.0.0 \
  --input target/jpackage-input --main-jar "$JAR" \
  --main-class br.com.bellagestao.Launcher \
  --icon src/main/resources/images/logo.png \
  --dest target/app \
  --java-options "-Dfile.encoding=UTF-8"
echo "Programa gerado em target/app/LeticiaBeautyConcept"
