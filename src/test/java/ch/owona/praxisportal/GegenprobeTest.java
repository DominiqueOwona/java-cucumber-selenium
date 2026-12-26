package ch.owona.praxisportal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.owona.praxisportal.support.DriverFabrik;
import io.cucumber.core.cli.Main;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCaseFinished;

/**
 * Prüft die Tests selbst: Mit eingeschaltetem Fehler müssen die Szenarien der betroffenen
 * Anforderung fehlschlagen, und zwar an einer Prüfung und nicht wegen eines Absturzes.
 */
class GegenprobeTest {

    private static final List<TestCaseFinished> ERGEBNISSE = Collections.synchronizedList(new ArrayList<>());

    /** Sammelt die Ergebnisse eines Cucumber-Laufs. */
    public static class Sammler implements ConcurrentEventListener {
        @Override
        public void setEventPublisher(EventPublisher publisher) {
            publisher.registerHandlerFor(TestCaseFinished.class, ERGEBNISSE::add);
        }
    }

    @BeforeAll
    static void browserBehalten() {
        System.setProperty("browserBehalten", "true");
    }

    @AfterAll
    static void browserSchliessen() {
        System.clearProperty("browserBehalten");
        DriverFabrik.alleSchliessen();
    }

    @AfterEach
    void fehlerAusschalten() {
        System.setProperty("fehler", "");
    }

    @Test
    @DisplayName("Ohne Fehler sind alle Szenarien grün")
    void ohneFehler() {
        ausfuehren("", "not @ignorieren");
        assertFalse(ERGEBNISSE.isEmpty(), "Es wurde kein Szenario ausgeführt");
        assertTrue(fehlschlaege().isEmpty(), () -> "Unerwartet rot: " + namen(fehlschlaege()));
    }

    @ParameterizedTest(name = "{0} wird gefunden")
    @EnumSource(Fehler.class)
    void fehlerWirdGefunden(Fehler fehler) {
        ausfuehren(fehler.name(), "@" + fehler.regel);
        List<TestCaseFinished> rot = fehlschlaege();
        assertFalse(rot.isEmpty(), fehler + " blieb unentdeckt: " + fehler.beschreibung);
        for (TestCaseFinished t : rot) {
            assertEquals(Status.FAILED, t.getResult().getStatus(), t.getTestCase().getName());
            Throwable ursache = t.getResult().getError();
            assertTrue(ursache instanceof AssertionError,
                    () -> "Fehlschlag ohne Prüfung in «" + t.getTestCase().getName() + "»: " + ursache);
        }
        System.out.printf("%s (%s) gefunden von: %s%n", fehler, fehler.regel, namen(rot));
    }

    private static void ausfuehren(String fehler, String tags) {
        ERGEBNISSE.clear();
        System.setProperty("fehler", fehler);
        // Der Filter kommt hier aus --tags, nicht aus der pom.xml.
        System.clearProperty("cucumber.filter.tags");
        Main.run("--glue", "ch.owona.praxisportal.schritte",
                "--plugin", Sammler.class.getName(),
                "--threads", "4",
                "--tags", tags,
                "classpath:features");
    }

    private static List<TestCaseFinished> fehlschlaege() {
        return ERGEBNISSE.stream().filter(t -> !t.getResult().getStatus().isOk()).toList();
    }

    private static List<String> namen(List<TestCaseFinished> faelle) {
        return faelle.stream().map(t -> t.getTestCase().getName()).toList();
    }
}
