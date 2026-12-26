package ch.owona.praxisportal.schritte;

import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import ch.owona.praxisportal.Server;
import ch.owona.praxisportal.support.DriverFabrik;
import ch.owona.praxisportal.support.Welt;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/** Vor und nach jedem Szenario: eigene Anwendung und ein Browser ohne Cookies. So stören sich Szenarien nicht. */
public class Umgebung {

    private final Welt welt;
    private Playwright playwright;

    public Umgebung(Welt welt) {
        this.welt = welt;
    }

    @Before(order = 0)
    public void anwendungStarten() throws IOException {
        welt.server = Server.starten();
    }

    @Before(value = "@selenium", order = 1)
    public void seleniumStarten() {
        welt.driver = DriverFabrik.ausleihen();
    }

    @Before(value = "@playwright", order = 1)
    public void playwrightStarten() {
        playwright = Playwright.create();
        var optionen = new BrowserType.LaunchOptions()
                .setChannel(System.getProperty("playwrightKanal", "chrome"))
                .setHeadless(Boolean.parseBoolean(System.getProperty("headless", "true")));
        welt.page = playwright.chromium().launch(optionen).newPage();
        welt.page.setDefaultTimeout(5000);
    }

    // After-Hooks laufen in umgekehrter Reihenfolge: zuerst der Browser, zuletzt die Anwendung.
    @After(value = "@selenium", order = 1)
    public void seleniumBeenden(Scenario szenario) {
        if (welt.driver == null) {
            return;
        }
        try {
            if (szenario.isFailed()) {
                szenario.attach(((TakesScreenshot) welt.driver).getScreenshotAs(OutputType.BYTES), "image/png", "Bildschirm");
            }
        } finally {
            DriverFabrik.zurueckgeben(welt.driver);
        }
    }

    @After(value = "@playwright", order = 1)
    public void playwrightBeenden(Scenario szenario) {
        if (playwright == null) {
            return;
        }
        try {
            if (szenario.isFailed() && welt.page != null) {
                szenario.attach(welt.page.screenshot(), "image/png", "Bildschirm");
            }
        } finally {
            playwright.close();
        }
    }

    @After(order = 0)
    public void anwendungBeenden() {
        if (welt.server != null) {
            welt.server.close();
        }
    }

    @AfterAll
    public static void browserSchliessen() {
        // Die Gegenprobe startet Cucumber 17-mal und schliesst die Browser selbst erst am Schluss.
        if (!Boolean.getBoolean("browserBehalten")) {
            DriverFabrik.alleSchliessen();
        }
    }
}
