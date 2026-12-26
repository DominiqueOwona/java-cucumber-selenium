package ch.owona.praxisportal.support;

import org.openqa.selenium.WebDriver;

import com.microsoft.playwright.Page;

import ch.owona.praxisportal.Server;

/** Gemeinsamer Zustand eines Szenarios. Cucumber erzeugt für jedes Szenario ein neues Objekt. */
public class Welt {
    public Server server;
    public WebDriver driver;
    public Page page;
}
