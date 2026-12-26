# language: de
@selenium
Funktionalität: Anmeldung
  Nur angemeldete Personen dürfen Rezepte bestellen.

  @REQ-01
  Szenario: Mit richtigen Zugangsdaten zur Bestellseite
    Angenommen die Anmeldeseite ist geöffnet
    Wenn ich mich als "praxis" mit dem Passwort "demo-1234" anmelde
    Dann sehe ich die Seite "Folgerezept bestellen"

  @REQ-01
  Szenariogrundriss: Falsche Zugangsdaten werden abgelehnt (<Fall>)
    Angenommen die Anmeldeseite ist geöffnet
    Wenn ich mich als "<Benutzer>" mit dem Passwort "<Passwort>" anmelde
    Dann sehe ich die Seite "Anmeldung"
    Und ich sehe die Meldung "Benutzername oder Passwort ist falsch."

    Beispiele:
      | Fall                | Benutzer  | Passwort  |
      | Passwort falsch     | praxis    | falsch    |
      | Benutzer unbekannt  | niemand   | demo-1234 |
      | Passwort leer       | praxis    |           |

  @REQ-02
  Szenario: Die Bestellseite ist ohne Anmeldung gesperrt
    Wenn ich die Bestellseite ohne Anmeldung aufrufe
    Dann sehe ich die Seite "Anmeldung"
