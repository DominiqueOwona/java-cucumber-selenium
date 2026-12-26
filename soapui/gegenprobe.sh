#!/usr/bin/env bash
# Schaltet jeden Fehler des SOAP-Dienstes ein. SoapUI muss ihn mit einer verletzten Prüfung melden.
set -uo pipefail
cd "$(dirname "$0")"
offen=0
for fehler in F12 F13 F14 F15 F16; do
  ausgabe="$(FEHLER=$fehler ./ausfuehren.sh 2>&1)"
  if grep -aqE 'Total Failed Assertions: [1-9]' <<< "$ausgabe"; then
    echo "$fehler gefunden"
  else
    echo "$fehler NICHT gefunden"; tail -20 <<< "$ausgabe"; offen=1
  fi
done
exit $offen
