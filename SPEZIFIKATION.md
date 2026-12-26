# Spezifikation Praxisportal

Erfundene Anwendung. Eine Praxis bestellt Folgerezepte. Vor jeder Bestellung fragt das Portal per SOAP beim Versicherer nach, ob die Karte gedeckt ist.

| Nr. | Anforderung |
|---|---|
| REQ-01 | Nur richtige Zugangsdaten führen zur Bestellseite. Bei falschen erscheint immer dieselbe Meldung, egal ob Benutzername oder Passwort falsch ist. |
| REQ-02 | Ohne Anmeldung ist die Bestellseite gesperrt. |
| REQ-03 | Die Kartennummer hat 20 Ziffern und beginnt mit 80756. |
| REQ-04 | Pro Bestellung sind 1 bis 3 Packungen möglich. |
| REQ-05 | Bei abgelaufener Deckung oder unbekannter Karte wird die Bestellung abgelehnt, mit Angabe des Grundes. |
| REQ-06 | Ist die Deckungsprüfung nicht erreichbar, wird nichts bestellt. |
| REQ-07 | Die Liste zeigt alle aufgenommenen und keine abgelehnten Bestellungen. |
| REQ-08 | Ein Doppelklick löst nur eine Bestellung aus. |
| REQ-09 | Bricht die Verbindung ab, sagt das Portal, dass die Bestellung nicht gesendet wurde. |
| REQ-10 | Die Deckung gilt bis und mit dem Datum `gueltigBis`. |
| REQ-11 | Eine unbekannte Karte liefert einen SOAP-Fehler mit dem Code `KARTE_UNBEKANNT`. |
| REQ-12 | Die Antwort entspricht `deckung.xsd` und ist in UTF-8 kodiert. |
| REQ-13 | Eine Anfrage, die dem Schema nicht entspricht, liefert den Code `UNGUELTIGE_ANFRAGE`. |

## Testkarten

| Kartennummer | Verhalten |
|---|---|
| 80756000010000000001 | gedeckt bis 31.12.2099 |
| 80756000010000000002 | abgelaufen seit 31.12.2020 |
| 80756000010000000003 | gedeckt bis 31.12.2026, für die Grenzwerte |
| 80756000010000000009 | der Dienst antwortet mit HTTP 503 |
| alle anderen | unbekannt |

Anmeldung: `praxis` / `demo-1234`
