package ch.owona.praxisportal.support;

import java.time.Duration;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Startet die Browser für Selenium und verwendet sie wieder, weil der Start das Langsamste am Test ist.
 * Vor jedem Szenario werden die Cookies gelöscht, damit keine Anmeldung übrig bleibt.
 */
public final class DriverFabrik {

    private static final ConcurrentLinkedDeque<WebDriver> FREI = new ConcurrentLinkedDeque<>();

    private DriverFabrik() {
    }

    public static WebDriver ausleihen() {
        WebDriver driver = FREI.poll();
        if (driver == null) {
            return erzeugen();
        }
        driver.manage().deleteAllCookies();
        return driver;
    }

    public static void zurueckgeben(WebDriver driver) {
        FREI.push(driver);
    }

    public static void alleSchliessen() {
        for (WebDriver driver = FREI.poll(); driver != null; driver = FREI.poll()) {
            driver.quit();
        }
    }

    private static WebDriver erzeugen() {
        String browser = System.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        WebDriver driver = switch (browser) {
            case "chrome" -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                if (System.getenv("CI") != null) {
                    // Container laufen als root und mit wenig gemeinsamem Speicher
                    o.addArguments("--no-sandbox", "--disable-dev-shm-usage");
                }
                yield new ChromeDriver(o);
            }
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) {
                    o.addArguments("-headless");
                }
                yield new FirefoxDriver(o);
            }
            default -> throw new IllegalArgumentException("Unbekannter Browser: " + browser + " (erlaubt: chrome, firefox)");
        };
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return driver;
    }
}
