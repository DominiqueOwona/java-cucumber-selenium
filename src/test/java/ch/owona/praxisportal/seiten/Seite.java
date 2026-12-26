package ch.owona.praxisportal.seiten;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Was alle Seiten gemeinsam haben: warten, ausfüllen, Titel und Meldung lesen. */
public class Seite {

    private static final By TITEL = By.tagName("h1");
    private static final By MELDUNG = By.cssSelector("[data-test='meldung']");

    protected final WebDriver driver;
    protected final WebDriverWait warten;

    public Seite(WebDriver driver) {
        this.driver = driver;
        this.warten = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    protected static By test(String name) {
        return By.cssSelector("[data-test='" + name + "']");
    }

    protected WebElement sichtbar(By selektor) {
        return warten.until(ExpectedConditions.visibilityOfElementLocated(selektor));
    }

    protected void ausfuellen(By feld, String text) {
        WebElement element = sichtbar(feld);
        element.clear();
        element.sendKeys(text);
    }

    public String titel() {
        return sichtbar(TITEL).getText();
    }

    /** Wartet, bis eine Meldung mit Text erscheint. Bleibt sie aus, ist das Ergebnis leer. */
    public String meldung() {
        try {
            return warten.until(d -> {
                var treffer = d.findElements(MELDUNG);
                String text = treffer.isEmpty() ? "" : treffer.getFirst().getText();
                return text.isEmpty() ? null : text;
            });
        } catch (TimeoutException e) {
            return "";
        }
    }
}
