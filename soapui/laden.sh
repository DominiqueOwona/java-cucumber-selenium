#!/usr/bin/env bash
# Lädt SoapUI Open Source für die CI und prüft die Prüfsumme. Ziel: Ordner aus dem ersten Argument.
set -euo pipefail
version=5.10.1
summe=3dee5b74dda5d7937cce701dc7da6c7f91b435ac4ff5234c3b27b794b1736091
mkdir -p "$1"
cd "$1"
[ -d "SoapUI-$version" ] && exit 0
# Das Windows-Paket enthält nur Java-Bibliotheken und läuft deshalb auch unter Linux.
curl -fsSL -o soapui.zip "https://dl.eviware.com/soapuios/$version/SoapUI-$version-windows-bin.zip"
echo "$summe  soapui.zip" | sha256sum -c -
unzip -q soapui.zip && rm soapui.zip
