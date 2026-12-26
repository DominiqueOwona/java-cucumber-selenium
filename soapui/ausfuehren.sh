#!/usr/bin/env bash
# Startet die Anwendung und führt das SoapUI-Projekt auf der Kommandozeile aus.
# Voraussetzung: SOAPUI_HOME zeigt auf das entpackte SoapUI, das Projekt ist kompiliert.
# Optional: PORT (Standard 8085) und FEHLER, zum Beispiel FEHLER=F12.
set -euo pipefail
cd "$(dirname "$0")/.."
port="${PORT:-8085}"
berichte="soapui/berichte/${FEHLER:-ohne-fehler}"
mkdir -p "$berichte"
berichte="$(cd "$berichte" && pwd)"
projekt="$PWD/soapui/Deckungsdienst-soapui-project.xml"

java -Dfehler="${FEHLER:-}" -cp target/classes ch.owona.praxisportal.Server "$port" &
server=$!
trap 'kill $server 2>/dev/null || true' EXIT
for _ in $(seq 1 30); do
  curl -fs "http://127.0.0.1:$port/ws/deckung?wsdl" > /dev/null && break
  sleep 0.5
done

trenner=":"
if command -v cygpath > /dev/null; then   # Git Bash unter Windows
  trenner=";"
  berichte="$(cygpath -w "$berichte")"
  projekt="$(cygpath -w "$projekt")"
fi
cd "$SOAPUI_HOME/bin"
jar="$(ls soapui-*.jar)"
java -Dsoapui.home=. -Dfile.encoding=UTF-8 -Djava.awt.headless=true \
  --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED \
  -cp "$jar$trenner../lib/*" com.eviware.soapui.tools.SoapUITestCaseRunner \
  -r -j "-Padresse=http://127.0.0.1:$port" "-f$berichte" "$projekt"
