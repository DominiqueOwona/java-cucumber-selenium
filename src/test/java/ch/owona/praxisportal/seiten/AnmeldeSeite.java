package ch.owona.praxisportal.seiten;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object der Anmeldung. Selektoren stehen nur in den Page Objects. */
public class AnmeldeSeite extends Seite {

    private static final By BENUTZER = test("benutzer");
    private static final By PASSWORT = test("passwort");
    private static final By ANMELDEN = test("anmelden");

    public AnmeldeSeite(WebDriver driver) {
        super(driver);
    }

    public AnmeldeSeite oeffnen(String adresse) {
        driver.get(adresse + "/");
        sichtbar(BENUTZER);
        return this;
    }

    public void anmelden(String benutzer, String passwort) {
        ausfuellen(BENUTZER, benutzer);
        ausfuellen(PASSWORT, passwort);
        String vorher = driver.getCurrentUrl();
        driver.findElement(ANMELDEN).click();
        // Erst weiter, wenn die neue Seite da ist. Sonst liest der nächste Schritt noch den alten Titel.
        // Auf die URL warten, nicht auf den alten Knopf: Ihn während des Seitenwechsels abzufragen
        // führte in ChromeDriver gelegentlich zu einem internen Fehler.
        warten.until(ExpectedConditions.not(ExpectedConditions.urlToBe(vorher)));
    }
}
