package ch.owona.praxisportal.schritte;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import ch.owona.praxisportal.seiten.AnmeldeSeite;
import ch.owona.praxisportal.seiten.BestellSeite;
import ch.owona.praxisportal.seiten.Seite;
import ch.owona.praxisportal.support.Welt;
import io.cucumber.java.de.Angenommen;
import io.cucumber.java.de.Dann;
import io.cucumber.java.de.Wenn;

/** Schritte für die Oberfläche mit Selenium. */
public class PortalSchritte {

    private final Welt welt;

    public PortalSchritte(Welt welt) {
        this.welt = welt;
    }

    @Angenommen("die Anmeldeseite ist geöffnet")
    public void anmeldeseiteOeffnen() {
        new AnmeldeSeite(welt.driver).oeffnen(welt.server.adresse());
    }

    @Angenommen("ich bin im Portal angemeldet")
    public void angemeldet() {
        anmeldeseiteOeffnen();
        anmelden("praxis", "demo-1234");
        titelPruefen("Folgerezept bestellen");
    }

    @Wenn("ich mich als {string} mit dem Passwort {string} anmelde")
    public void anmelden(String benutzer, String passwort) {
        new AnmeldeSeite(welt.driver).anmelden(benutzer, passwort);
    }

    @Wenn("ich die Bestellseite ohne Anmeldung aufrufe")
    public void bestellseiteDirektAufrufen() {
        new BestellSeite(welt.driver).direktAufrufen(welt.server.adresse());
    }

    @Wenn("ich {int} Packung(en) {string} für die Karte {string} bestelle")
    public void bestellen(int menge, String medikament, String karte) {
        new BestellSeite(welt.driver).bestellen(menge, medikament, karte);
    }

    @Dann("sehe ich die Seite {string}")
    public void titelPruefen(String titel) {
        assertEquals(titel, new Seite(welt.driver).titel(), "Seitentitel");
    }

    // Steht der Schritt nach «Und», lautet die Wortfolge «ich sehe», nach «Dann» «sehe ich».
    @Dann("^(?:sehe ich|ich sehe) die Meldung \"([^\"]*)\"$")
    public void meldungPruefen(String text) {
        assertEquals(text, new Seite(welt.driver).meldung(), "Meldung");
    }

    @Dann("enthält die Liste genau diese Bestellungen:")
    public void listePruefen(List<String> erwartet) {
        assertEquals(erwartet, new BestellSeite(welt.driver).bestellungen(), "Bestellungen");
    }

    @Dann("enthält die Liste keine Bestellungen")
    public void listeLeer() {
        listePruefen(List.of());
    }
}
