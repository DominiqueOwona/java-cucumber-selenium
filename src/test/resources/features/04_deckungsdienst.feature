# language: de
@soap
Funktionalität: SOAP-Dienst zur Deckungsprüfung
  Der Dienst wird ohne Oberfläche geprüft: Inhalt, Fehlerfälle und Schema der XML-Antwort.

  @REQ-10
  Szenariogrundriss: Der letzte Gültigkeitstag zählt noch mit (<Stichtag>)
    Wenn ich die Deckung der Karte "80756000010000000003" am "<Stichtag>" abfrage
    Dann ist der HTTP-Status 200
    Und das XML-Feld "status" hat den Wert "<Status>"
    Und das XML-Feld "gueltigBis" hat den Wert "2026-12-31"

    Beispiele:
      | Stichtag   | Status     |
      | 2026-12-30 | AKTIV      |
      | 2026-12-31 | AKTIV      |
      | 2027-01-01 | ABGELAUFEN |

  @REQ-11
  Szenario: Eine unbekannte Karte liefert einen SOAP-Fehler
    Wenn ich die Deckung der Karte "80756000010000000777" am "2026-12-31" abfrage
    Dann ist der HTTP-Status 500
    Und der SOAP-Fehler hat den Code "KARTE_UNBEKANNT"

  @REQ-12
  Szenario: Die Antwort entspricht dem Schema und enthält richtige Umlaute
    Wenn ich die Deckung der Karte "80756000010000000001" am "2026-12-31" abfrage
    Dann entspricht die Antwort dem Schema "deckung.xsd"
    Und das XML-Feld "versicherer" hat den Wert "Zürisana Krankenkasse"

  @REQ-13
  Szenariogrundriss: Ungültige Anfragen werden abgelehnt (<Fall>)
    Wenn ich die Deckung der Karte "<Karte>" am "<Stichtag>" abfrage
    Dann ist der HTTP-Status 500
    Und der SOAP-Fehler hat den Code "UNGUELTIGE_ANFRAGE"

    Beispiele:
      | Fall                   | Karte                | Stichtag   |
      | Kartennummer zu kurz   | 80756                | 2026-12-31 |
      | Datum im falschen Format | 80756000010000000001 | 31.12.2026 |
      | Tag gibt es nicht      | 80756000010000000001 | 2026-02-30 |
