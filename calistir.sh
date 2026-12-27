#!/bin/sh
# Derler ve çalıştırır (Mac / Linux)
cd "$(dirname "$0")" || exit 1
javac -encoding UTF-8 -d out src/dil/*.java src/dil/dao/*.java src/dil/ui/*.java && java -cp "out:lib/*" dil.Main
