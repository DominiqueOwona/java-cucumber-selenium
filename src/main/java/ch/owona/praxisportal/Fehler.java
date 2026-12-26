package ch.owona.praxisportal;

/**
 * Fehler, die sich für die Gegenprobe absichtlich einschalten lassen (-Dfehler=F05).
 * Jeder Fehler verletzt genau eine Anforderung aus SPEZIFIKATION.md.
 */
public enum Fehler {
    F01("REQ-01", "Anmeldung akzeptiert jedes Passwort"),
    F02("REQ-02", "Bestellseite ist ohne Anmeldung erreichbar"),
    F03("REQ-03", "Kartennummer mit falscher Länge wird als unbekannte Karte gemeldet"),
    F04("REQ-04", "0 Packungen werden angenommen"),
    F05("REQ-04", "4 Packungen werden angenommen"),
    F06("REQ-05", "Bestellung trotz abgelaufener Deckung"),
    F07("REQ-06", "Bestellung trotz Ausfall der Deckungsprüfung"),
    F08("REQ-07", "Angenommene Bestellung fehlt in der Liste"),
    F09("REQ-07", "Abgelehnte Bestellung steht trotzdem in der Liste"),
    F10("REQ-08", "Doppelklick löst zwei Bestellungen aus"),
    F11("REQ-09", "Keine Meldung bei unterbrochener Verbindung"),
    F12("REQ-10", "Deckung endet einen Tag zu früh"),
    F13("REQ-11", "Unbekannte Karte liefert den Status ABGELAUFEN statt eines Fehlers"),
    F14("REQ-12", "Datum im Format TT.MM.JJJJ statt xs:date"),
    F15("REQ-12", "Umlaute in der Antwort falsch kodiert"),
    F16("REQ-13", "Ungültige Anfrage wird als unbekannte Karte gemeldet");

    public final String regel;
    public final String beschreibung;

    Fehler(String regel, String beschreibung) {
        this.regel = regel;
        this.beschreibung = beschreibung;
    }

    /** Liest den eingeschalteten Fehler; leer bedeutet: die Anwendung läuft korrekt. */
    static Fehler ausSystemProperty() {
        String name = System.getProperty("fehler", "").trim();
        return name.isEmpty() ? null : valueOf(name);
    }
}
