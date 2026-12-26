package ch.owona.praxisportal.schritte;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ch.owona.praxisportal.support.SoapKlient;
import ch.owona.praxisportal.support.Welt;
import io.cucumber.java.de.Dann;
import io.cucumber.java.de.Wenn;

/** Schritte für den SOAP-Dienst, ohne Browser. */
public class DeckungSchritte {

    private final Welt welt;
    private SoapKlient antwort;

    public DeckungSchritte(Welt welt) {
        this.welt = welt;
    }

    @Wenn("ich die Deckung der Karte {string} am {string} abfrage")
    public void abfragen(String karte, String stichtag) throws Exception {
        antwort = SoapKlient.abfragen(welt.server.adresse() + "/ws/deckung", karte, stichtag);
    }

    @Dann("ist der HTTP-Status {int}")
    public void statusPruefen(int status) {
        assertEquals(status, antwort.httpStatus(), "HTTP-Status");
    }

    @Dann("das XML-Feld {string} hat den Wert {string}")
    public void feldPruefen(String feld, String wert) {
        assertEquals(wert, antwort.feld(feld), "XML-Feld " + feld);
    }

    @Dann("der SOAP-Fehler hat den Code {string}")
    public void fehlercodePruefen(String code) {
        assertEquals(code, antwort.feld("code"), "Fehlercode");
    }

    @Dann("entspricht die Antwort dem Schema {string}")
    public void schemaPruefen(String xsd) throws Exception {
        assertEquals("", antwort.schemaVerletzung(xsd), "Schemaverletzung");
    }
}
