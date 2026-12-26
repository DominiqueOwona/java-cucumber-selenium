# language: de
@playwright
Funktionalität: Bestellen bei Netzproblemen und Doppelklick
  Diese Fälle brauchen Zugriff auf den Netzverkehr des Browsers.
  Playwright kann Anfragen zählen und unterbrechen.

  Grundlage:
    Angenommen das Bestellformular ist in Playwright ausgefüllt

  @REQ-08
  Szenario: Ein Doppelklick löst nur eine Bestellung aus
    Wenn ich doppelt auf "Bestellen" klicke
    Dann wurde genau 1 Bestellanfrage gesendet
    Und in der Bestellliste steht genau 1 Eintrag

  @REQ-09
  Szenario: Bei unterbrochener Verbindung erscheint eine klare Meldung
    Angenommen die Verbindung zum Server bricht beim Bestellen ab
    Wenn ich einmal auf "Bestellen" klicke
    Dann zeigt das Portal "Keine Verbindung. Die Bestellung wurde nicht gesendet."
    Und in der Bestellliste stehen genau 0 Einträge
