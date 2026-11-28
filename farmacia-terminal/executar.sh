#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
if ! command -v javac >/dev/null 2>&1; then
    echo "Instale o JDK 17 ou superior e configure o PATH."
    exit 1
fi
mkdir -p out
javac -encoding UTF-8 --release 17 -d out @fontes.txt
java -Dfile.encoding=UTF-8 -cp out farmacia.Main
