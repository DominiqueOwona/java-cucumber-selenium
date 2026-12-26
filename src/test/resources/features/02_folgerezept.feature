# language: de
@selenium
Funktionalität: Folgerezept bestellen
  Eine Bestellung wird nur aufgenommen, wenn die Angaben stimmen
  und die Versicherung die Karte als gedeckt meldet.

  Grundlage:
    Angenommen ich bin im Portal angemeldet

  @REQ-03
  Szenariogrundriss: Ungültige Kartennummer (<Fall>)
    Wenn ich 1 Packung "Ramipril 5 mg" für die Karte "<Karte>" bestelle
    Dann sehe ich die Meldung "Die Kartennummer muss 20 Ziffern haben und mit 80756 beginnen."

    Beispiele:
      | Fall              | Karte                 |
      | 19 Ziffern        | 8075600001000000000   |
      | 21 Ziffern        | 807560000100000000011 |
      | falscher Anfang   | 90756000010000000001  |
      | Buchstabe         | 8075600001000000000A  |

  @REQ-04
  Szenariogrundriss: Grenzwerte der Menge, erlaubt (<Menge>)
    Wenn ich <Menge> Packungen "Ramipril 5 mg" für die Karte "80756000010000000001" bestelle
    Dann sehe ich die Meldung "Bestellung aufgenommen: <Menge> x Ramipril 5 mg"

    Beispiele:
      | Menge |
      | 1     |
      | 3     |

  @REQ-04
  Szenariogrundriss: Grenzwerte der Menge, nicht erlaubt (<Menge>)
    Wenn ich <Menge> Packungen "Ramipril 5 mg" für die Karte "80756000010000000001" bestelle
    Dann sehe ich die Meldung "Es sind 1 bis 3 Packungen möglich."

    Beispiele:
      | Menge |
      | 0     |
      | 4     |

  @REQ-05
  Szenariogrundriss: Ohne Deckung keine Bestellung (<Fall>)
    Wenn ich 1 Packung "Metformin 850 mg" für die Karte "<Karte>" bestelle
    Dann sehe ich die Meldung "<Meldung>"

    Beispiele:
      | Fall             | Karte                | Meldung                                  |
      | Deckung vorbei   | 80756000010000000002 | Die Versicherungsdeckung ist abgelaufen. |
      | Karte unbekannt  | 80756000010000000777 | Die Karte ist nicht bekannt.             |

  @REQ-06
  Szenario: Fällt die Deckungsprüfung aus, wird nichts bestellt
    Wenn ich 1 Packung "Metformin 850 mg" für die Karte "80756000010000000009" bestelle
    Dann sehe ich die Meldung "Die Deckung konnte nicht geprüft werden. Bitte später erneut versuchen."
    Und enthält die Liste keine Bestellungen

  @REQ-07
  Szenario: Eine aufgenommene Bestellung steht in der Liste
    Wenn ich 2 Packungen "Levothyroxin 50 µg" für die Karte "80756000010000000001" bestelle
    Und ich sehe die Meldung "Bestellung aufgenommen: 2 x Levothyroxin 50 µg"
    Dann enthält die Liste genau diese Bestellungen:
      | 2 x Levothyroxin 50 µg |

  @REQ-07
  Szenario: Eine abgelehnte Bestellung steht nicht in der Liste
    Wenn ich 2 Packungen "Levothyroxin 50 µg" für die Karte "80756000010000000002" bestelle
    Und ich sehe die Meldung "Die Versicherungsdeckung ist abgelaufen."
    Dann enthält die Liste keine Bestellungen
