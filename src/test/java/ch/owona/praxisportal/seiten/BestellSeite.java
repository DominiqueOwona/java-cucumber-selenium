package ch.owona.praxisportal.seiten;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/** Page Object für das Bestellformular und die Liste der Bestellungen. */
public class BestellSeite extends Seite {

    private static final By KARTE = test("karte");
    private static final By MEDIKAMENT = test("medikament");
    private static final By PACKUNGEN = test("packungen");
    private static final By BESTELLEN = test("bestellen");
    private static final By ZUR_LISTE = test("zur-liste");
    private static final By BESTELLUNG = test("bestellung");

    public BestellSeite(WebDriver driver) {
        super(driver);
    }

    public void direktAufrufen(String adresse) {
        driver.get(adresse + "/bestellen");
    }

    public void bestellen(int menge, String medikament, String karte) {
        ausfuellen(KARTE, karte);
        new Select(sichtbar(MEDIKAMENT)).selectByVisibleText(medikament);
        ausfuellen(PACKUNGEN, String.valueOf(menge));
        driver.findElement(BESTELLEN).click();
    }

    /** Wechselt zur Liste und liest alle Einträge. */
    public List<String> bestellungen() {
        sichtbar(ZUR_LISTE).click();
        warten.until(ExpectedConditions.titleContains("Bestellungen"));
        // Der Titel steht am Anfang des Dokuments, die Liste erst danach: fertig laden lassen.
        warten.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete' || null"));
        return driver.findElements(BESTELLUNG).stream().map(WebElement::getText).toList();
    }
}
