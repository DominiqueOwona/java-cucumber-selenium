# Praxisportal: Tests mit Java, Cucumber, Selenium, Playwright und SoapUI

Eigenes Übungsprojekt. Getestet wird eine kleine, erfundene Anwendung: Eine Praxis bestellt Folgerezepte, und das Portal fragt vorher bei einem SOAP-Dienst nach, ob die Versicherungskarte gedeckt ist. Portal und Dienst laufen lokal, es gibt keine Abhängigkeit von fremden Servern.

Die 13 Anforderungen und die Testkarten stehen in [SPEZIFIKATION.md](SPEZIFIKATION.md).

## Aufbau

| Teil | Werkzeug | Umfang |
|---|---|---|
| Anmeldung, Bestellung, Liste | Selenium mit Page Objects | 18 Szenarien |
| Doppelklick, Verbindungsabbruch | Playwright for Java | 2 Szenarien |
| SOAP-Dienst: Inhalt, Fehler, XML-Schema | Java-HTTP-Client | 8 Szenarien |
| Derselbe Dienst als SoapUI-Projekt | SoapUI Open Source | 6 Testfälle, 27 Prüfungen |

Die 28 Szenarien sind in deutschem Gherkin geschrieben und liegen in `src/test/resources/features`. Jedes trägt die Nummer seiner Anforderung.

```gherkin
@REQ-10
Szenariogrundriss: Der letzte Gültigkeitstag zählt noch mit (<Stichtag>)
  Wenn ich die Deckung der Karte "80756000010000000003" am "<Stichtag>" abfrage
  Dann ist der HTTP-Status 200
  Und das XML-Feld "status" hat den Wert "<Status>"
```

## Ausführen

Voraussetzung: JDK 21 und Chrome. Maven lädt der Wrapper. Unter Windows `mvnw.cmd` statt `./mvnw`.

```bash
./mvnw test                                      # alle Szenarien
./mvnw test -Dtags=@soap                         # nur ein Teil, auch @selenium, @playwright, @REQ-04
./mvnw test -Dbrowser=firefox -Dtags=@selenium   # Selenium mit Firefox
./mvnw test -Dheadless=false                     # Browser sichtbar
./mvnw test -Pgegenprobe                         # finden die Tests eingebaute Fehler?
```

Der Bericht liegt danach in `target/berichte/szenarien.html`.

Anwendung starten, zum Beispiel für SoapUI:

```bash
./mvnw compile
java -cp target/classes ch.owona.praxisportal.Server
```

Danach `soapui/Deckungsdienst-soapui-project.xml` in SoapUI öffnen. Ohne Oberfläche, mit gesetztem `SOAPUI_HOME`: `soapui/ausfuehren.sh`.

## Gegenprobe

In der Anwendung stecken 16 Fehler, die sich einzeln einschalten lassen (`Fehler.java`). So lässt sich prüfen, ob die Tests bei einem Fehler wirklich rot werden. Bei jedem müssen Szenarien der betroffenen Anforderung fehlschlagen, und zwar an einer Prüfung und nicht wegen eines Absturzes. Alle 16 werden gefunden. SoapUI findet die fünf Fehler des SOAP-Dienstes ebenfalls.

Fehler und Tests stammen aus derselben Hand. Die Zahl zeigt, dass die Prüfungen greifen, nicht, dass sie jeden denkbaren Fehler finden.

## Entscheidungen

- **Selenium und Playwright:** Selenium deckt die normalen Abläufe ab. Playwright übernimmt die zwei Fälle, in denen der Test Anfragen zählen oder unterbrechen muss.
- **Unabhängige Szenarien:** Jedes Szenario startet seine eigene Anwendung auf einem freien Port. Darum können vier gleichzeitig laufen. Selenium verwendet die Browser wieder und löscht vorher die Cookies.
- **Warten:** Die Tests warten auf sichtbare Ergebnisse. Eine feste Pause gibt es nur beim Doppelklick, weil dort das Ausbleiben einer zweiten Anfrage geprüft wird.
- **CI:** Für GitHub Actions und GitLab CI gibt es je eine Pipeline mit denselben Prüfungen. Firefox läuft nur in GitHub Actions.

## Grenzen

- Die Anwendung ist klein und für dieses Projekt gebaut.
- Last, Barrierefreiheit und Sicherheit über die Anmeldung hinaus sind nicht geprüft.
- Der SOAP-Dienst ist simuliert, ohne WS-Security und ohne Zertifikate.
