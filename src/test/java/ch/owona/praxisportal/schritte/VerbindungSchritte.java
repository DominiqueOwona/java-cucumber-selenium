package ch.owona.praxisportal.schritte;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import ch.owona.praxisportal.support.Welt;
import io.cucumber.java.de.Angenommen;
import io.cucumber.java.de.Dann;
import io.cucumber.java.de.Wenn;

/** Schritte mit Playwright: Netzverkehr zählen und unterbrechen. */
public class VerbindungSchritte {

    private final Welt welt;
    private final AtomicInteger bestellanfragen = new AtomicInteger();

    public VerbindungSchritte(Welt welt) {
        this.welt = welt;
    }

    @Angenommen("das Bestellformular ist in Playwright ausgefüllt")
    public void formularAusfuellen() {
        Page page = welt.page;
        page.navigate(welt.server.adresse());
        page.getByLabel("Benutzername").fill("praxis");
        page.getByLabel("Passwort").fill("demo-1234");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Anmelden")).click();
        page.getByLabel("Kartennummer").fill("80756000010000000001");
        page.getByLabel("Medikament").selectOption("Ramipril 5 mg");
        page.onRequest(anfrage -> {
            if (anfrage.method().equals("POST") && anfrage.url().endsWith("/bestellen")) {
                bestellanfragen.incrementAndGet();
            }
        });
    }

    @Angenommen("die Verbindung zum Server bricht beim Bestellen ab")
    public void verbindungUnterbrechen() {
        welt.page.route("**/bestellen", route -> route.abort("connectionreset"));
    }

    @Wenn("ich einmal auf {string} klicke")
    public void klicken(String knopf) {
        knopf(knopf).click();
    }

    @Wenn("ich doppelt auf {string} klicke")
    public void doppeltKlicken(String knopf) {
        knopf(knopf).dblclick();
        // Der Knopf ist erst wieder frei, wenn die Anfrage beantwortet ist.
        PlaywrightAssertions.assertThat(meldung()).containsText("Bestellung aufgenommen");
        PlaywrightAssertions.assertThat(knopf(knopf)).isEnabled();
        // Zeit für eine mögliche zweite Anfrage, damit der Test sie nicht verpasst.
        welt.page.waitForTimeout(700);
    }

    @Dann("wurde(n) genau {int} Bestellanfrage(n) gesendet")
    public void anfragenPruefen(int anzahl) {
        assertEquals(anzahl, bestellanfragen.get(), "Gesendete Bestellanfragen");
    }

    @Dann("zeigt das Portal {string}")
    public void meldungPruefen(String text) {
        PlaywrightAssertions.assertThat(meldung())
                .hasText(text, new LocatorAssertions.HasTextOptions().setTimeout(5000));
    }

    @Dann("in der Bestellliste steht/stehen genau {int} Eintrag/Einträge")
    public void listePruefen(int anzahl) {
        welt.page.navigate(welt.server.adresse() + "/bestellungen");
        PlaywrightAssertions.assertThat(welt.page.getByRole(AriaRole.LISTITEM)).hasCount(anzahl);
    }

    private Locator knopf(String name) {
        return welt.page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name));
    }

    private Locator meldung() {
        return welt.page.getByRole(AriaRole.STATUS);
    }
}
