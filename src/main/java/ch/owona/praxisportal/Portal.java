package ch.owona.praxisportal;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import com.sun.net.httpserver.HttpExchange;

/** Weboberfläche: Anmeldung, Folgerezept bestellen, Liste der Bestellungen. */
final class Portal {

    private static final String BENUTZER = "praxis";
    private static final String PASSWORT = "demo-1234";
    private static final Set<String> MEDIKAMENTE = Set.of("Ramipril 5 mg", "Metformin 850 mg", "Levothyroxin 50 µg");

    private final Fehler fehler;
    private final String dienstAdresse;
    private final HttpClient client = HttpClient.newHttpClient();
    private final Set<String> sitzungen = ConcurrentHashMap.newKeySet();
    private final List<String> bestellungen = new CopyOnWriteArrayList<>();

    Portal(Fehler fehler, String dienstAdresse) {
        this.fehler = fehler;
        this.dienstAdresse = dienstAdresse;
    }

    void bearbeiten(HttpExchange x) throws IOException {
        String ziel = x.getRequestMethod() + " " + x.getRequestURI().getPath();
        if (ziel.equals("GET /")) {
            Server.senden(x, 200, "text/html", login(""));
        } else if (ziel.equals("POST /anmelden")) {
            anmelden(x);
        } else if (!angemeldet(x) && !(fehler == Fehler.F02 && ziel.equals("GET /bestellen"))) {
            umleiten(x, "/");
        } else if (ziel.equals("GET /bestellen")) {
            Server.senden(x, 200, "text/html", bestellformular());
        } else if (ziel.equals("POST /bestellen")) {
            Server.senden(x, 200, "text/plain", bestellen(formular(x)));
        } else if (ziel.equals("GET /bestellungen")) {
            Server.senden(x, 200, "text/html", liste());
        } else {
            Server.senden(x, 404, "text/plain", "Seite nicht gefunden");
        }
    }

    private void anmelden(HttpExchange x) throws IOException {
        Map<String, String> f = formular(x);
        boolean passwortOk = PASSWORT.equals(f.get("passwort")) || fehler == Fehler.F01;
        if (BENUTZER.equals(f.get("benutzer")) && passwortOk) {
            String id = UUID.randomUUID().toString();
            sitzungen.add(id);
            x.getResponseHeaders().set("Set-Cookie", "sitzung=" + id + "; HttpOnly; SameSite=Strict; Path=/");
            umleiten(x, "/bestellen");
        } else {
            // Bewusst dieselbe Meldung für beide Fälle: Sie verrät nicht, ob es den Benutzer gibt.
            Server.senden(x, 401, "text/html", login("Benutzername oder Passwort ist falsch."));
        }
    }

    private boolean angemeldet(HttpExchange x) {
        String cookie = x.getRequestHeaders().getFirst("Cookie");
        return cookie != null && sitzungen.stream().anyMatch(id -> cookie.contains("sitzung=" + id));
    }

    private String bestellen(Map<String, String> f) {
        String karte = f.getOrDefault("karte", "").replace(" ", "");
        String medikament = f.getOrDefault("medikament", "");
        if (!karte.matches("80756\\d{15}")) {
            return fehler == Fehler.F03 ? "Die Karte ist nicht bekannt."
                    : "Die Kartennummer muss 20 Ziffern haben und mit 80756 beginnen.";
        }
        if (!MEDIKAMENTE.contains(medikament)) {
            return "Bitte ein Medikament wählen.";
        }
        int menge;
        try {
            menge = Integer.parseInt(f.getOrDefault("packungen", ""));
        } catch (NumberFormatException e) {
            menge = -1;
        }
        int minimum = fehler == Fehler.F04 ? 0 : 1;
        int maximum = fehler == Fehler.F05 ? 4 : 3;
        if (menge < minimum || menge > maximum) {
            return "Es sind 1 bis 3 Packungen möglich.";
        }

        String zeile = menge + " x " + medikament;
        String ablehnung = switch (deckung(karte)) {
            case "AKTIV" -> null;
            case "ABGELAUFEN" -> fehler == Fehler.F06 ? null : "Die Versicherungsdeckung ist abgelaufen.";
            case "KARTE_UNBEKANNT" -> "Die Karte ist nicht bekannt.";
            default -> fehler == Fehler.F07 ? null
                    : "Die Deckung konnte nicht geprüft werden. Bitte später erneut versuchen.";
        };
        if (ablehnung != null) {
            if (fehler == Fehler.F09) {
                bestellungen.add(zeile);
            }
            return ablehnung;
        }
        if (fehler != Fehler.F08) {
            bestellungen.add(zeile);
        }
        return "Bestellung aufgenommen: " + zeile;
    }

    /** Fragt den SOAP-Dienst. Jede unerwartete Antwort gilt als Ausfall. */
    private String deckung(String karte) {
        String anfrage = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
                  <soapenv:Body>
                    <d:deckungPruefenAnfrage xmlns:d="%s">
                      <d:kartennummer>%s</d:kartennummer>
                      <d:stichtag>%s</d:stichtag>
                    </d:deckungPruefenAnfrage>
                  </soapenv:Body>
                </soapenv:Envelope>""".formatted(Deckungsdienst.NS, karte, LocalDate.now());
        try {
            HttpResponse<String> antwort = client.send(HttpRequest.newBuilder(URI.create(dienstAdresse))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "text/xml; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(anfrage)).build(),
                    HttpResponse.BodyHandlers.ofString());
            for (String wert : List.of("AKTIV", "ABGELAUFEN", "KARTE_UNBEKANNT")) {
                if (antwort.body().contains(">" + wert + "<")) {
                    return wert;
                }
            }
            return "AUSFALL";
        } catch (IOException e) {
            return "AUSFALL";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "AUSFALL";
        }
    }

    // ---------- HTML ----------

    private static String login(String meldung) {
        return seite("Anmeldung", """
                <form method="post" action="/anmelden">
                  <label>Benutzername <input name="benutzer" data-test="benutzer" autocomplete="off"></label>
                  <label>Passwort <input name="passwort" type="password" data-test="passwort"></label>
                  <button data-test="anmelden">Anmelden</button>
                </form>
                """ + (meldung.isEmpty() ? "" : "<p role=\"alert\" data-test=\"meldung\">" + meldung + "</p>"));
    }

    private String bestellformular() {
        return seite("Folgerezept bestellen", """
                <form id="bestellung">
                  <label>Kartennummer <input name="karte" data-test="karte"></label>
                  <label>Medikament
                    <select name="medikament" data-test="medikament">
                      <option value="">Bitte wählen</option>
                      <option>Ramipril 5 mg</option>
                      <option>Metformin 850 mg</option>
                      <option>Levothyroxin 50 µg</option>
                    </select></label>
                  <label>Packungen <input name="packungen" value="1" data-test="packungen"></label>
                  <button data-test="bestellen">Bestellen</button>
                </form>
                <p role="status" data-test="meldung"></p>
                <p><a href="/bestellungen" data-test="zur-liste">Bestellungen anzeigen</a></p>
                <script>
                  const formular = document.getElementById('bestellung');
                  const knopf = formular.querySelector('button');
                  const meldung = document.querySelector('[data-test=meldung]');
                  formular.addEventListener('submit', async (e) => {
                    e.preventDefault();
                    meldung.textContent = '';
                    /*SPERRE*/
                    try {
                      // Kurze Verzögerung wie bei einem echten Dienst: Tests müssen gezielt warten.
                      await new Promise((fertig) => setTimeout(fertig, 300));
                      const antwort = await fetch('/bestellen', { method: 'POST', body: new URLSearchParams(new FormData(formular)) });
                      meldung.textContent = await antwort.text();
                    } catch (fehler) {
                      /*NETZFEHLER*/
                    } finally {
                      knopf.disabled = false;
                    }
                  });
                </script>
                """
                .replace("/*SPERRE*/", fehler == Fehler.F10 ? "" : "knopf.disabled = true;")
                .replace("/*NETZFEHLER*/", fehler == Fehler.F11 ? ""
                        : "meldung.textContent = 'Keine Verbindung. Die Bestellung wurde nicht gesendet.';"));
    }

    private String liste() {
        StringBuilder zeilen = new StringBuilder();
        for (String b : bestellungen) {
            zeilen.append("<li data-test=\"bestellung\">").append(b).append("</li>\n");
        }
        return seite("Bestellungen", "<ul>\n" + zeilen + "</ul>\n<p><a href=\"/bestellen\">Neue Bestellung</a></p>");
    }

    private static String seite(String titel, String inhalt) {
        return """
                <!DOCTYPE html>
                <html lang="de-CH">
                <head>
                <meta charset="utf-8">
                <title>%s | Praxisportal</title>
                <style>
                  body { font-family: sans-serif; max-width: 32rem; margin: 2rem auto; color: #222; }
                  label { display: block; margin: 0 0 1rem; }
                  input, select { display: block; width: 100%%; padding: .4rem; box-sizing: border-box; }
                  [data-test=meldung] { font-weight: bold; min-height: 1.5rem; }
                </style>
                </head>
                <body>
                <h1>%s</h1>
                %s
                </body>
                </html>
                """.formatted(titel, titel, inhalt);
    }

    // ---------- HTTP ----------

    private static void umleiten(HttpExchange x, String ziel) throws IOException {
        x.getResponseHeaders().set("Location", ziel);
        x.sendResponseHeaders(303, -1);
        x.close();
    }

    private static Map<String, String> formular(HttpExchange x) throws IOException {
        Map<String, String> werte = new HashMap<>();
        String text = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String paar : text.split("&")) {
            String[] teile = paar.split("=", 2);
            if (teile.length == 2) {
                werte.put(URLDecoder.decode(teile[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(teile[1], StandardCharsets.UTF_8));
            }
        }
        return werte;
    }
}
