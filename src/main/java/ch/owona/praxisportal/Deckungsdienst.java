package ch.owona.praxisportal;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.SchemaFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import com.sun.net.httpserver.HttpExchange;

/** Simulierter SOAP-1.1-Dienst eines Versicherers: Ist die Karte am Stichtag gedeckt? */
final class Deckungsdienst {

    static final String NS = "http://owona.ch/deckung/v1";
    private static final String SOAP = "http://schemas.xmlsoap.org/soap/envelope/";

    private record Karte(String versicherer, LocalDate gueltigBis) {
    }

    /** Erfundene Karten. Die Karte mit der Endung 9 löst einen Ausfall des Dienstes aus. */
    private static final Map<String, Karte> KARTEN = Map.of(
            "80756000010000000001", new Karte("Zürisana Krankenkasse", LocalDate.of(2099, 12, 31)),
            "80756000010000000002", new Karte("Aarevita Versicherung", LocalDate.of(2020, 12, 31)),
            "80756000010000000003", new Karte("Zürisana Krankenkasse", LocalDate.of(2026, 12, 31)));
    private static final String KARTE_AUSFALL = "80756000010000000009";

    private final Fehler fehler;

    Deckungsdienst(Fehler fehler) {
        this.fehler = fehler;
    }

    void bearbeiten(HttpExchange x) throws IOException {
        if (x.getRequestURI().getPath().endsWith("/deckung.xsd")) {
            Server.senden(x, 200, "text/xml", ressource("deckung.xsd"));
        } else if ("GET".equals(x.getRequestMethod())) {
            String adresse = "http://" + x.getRequestHeaders().getFirst("Host") + "/ws/deckung";
            Server.senden(x, 200, "text/xml", ressource("deckung.wsdl").replace("@ADRESSE@", adresse));
        } else {
            pruefen(x);
        }
    }

    private void pruefen(HttpExchange x) throws IOException {
        Element anfrage;
        try {
            anfrage = nutzdaten(x.getRequestBody().readAllBytes());
        } catch (SAXException | IllegalArgumentException e) {
            if (fehler == Fehler.F16) {
                fault(x, "KARTE_UNBEKANNT", "Karte ist nicht bekannt");
            } else {
                fault(x, "UNGUELTIGE_ANFRAGE", "Anfrage entspricht nicht dem Schema");
            }
            return;
        }
        String nummer = feld(anfrage, "kartennummer");
        LocalDate stichtag = LocalDate.parse(feld(anfrage, "stichtag"));

        if (KARTE_AUSFALL.equals(nummer)) {
            Server.senden(x, 503, "text/plain", "Dienst nicht verfügbar");
            return;
        }
        Karte karte = KARTEN.get(nummer);
        if (karte == null) {
            if (fehler != Fehler.F13) {
                fault(x, "KARTE_UNBEKANNT", "Karte ist nicht bekannt");
                return;
            }
            karte = new Karte("Unbekannt", LocalDate.of(1900, 1, 1));
        }
        // Der letzte Gültigkeitstag zählt noch mit.
        boolean aktiv = !stichtag.isAfter(karte.gueltigBis());
        if (fehler == Fehler.F12) {
            aktiv = stichtag.isBefore(karte.gueltigBis());
        }
        String datum = fehler == Fehler.F14
                ? karte.gueltigBis().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                : karte.gueltigBis().toString();
        String versicherer = fehler == Fehler.F15
                ? new String(karte.versicherer().getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1)
                : karte.versicherer();
        antworten(x, 200, """
                <d:deckungPruefenAntwort xmlns:d="%s">
                      <d:kartennummer>%s</d:kartennummer>
                      <d:status>%s</d:status>
                      <d:versicherer>%s</d:versicherer>
                      <d:gueltigBis>%s</d:gueltigBis>
                    </d:deckungPruefenAntwort>""".formatted(NS, nummer, aktiv ? "AKTIV" : "ABGELAUFEN", versicherer, datum));
    }

    /** Holt das erste Element aus dem SOAP-Body und prüft es gegen das XSD. */
    private static Element nutzdaten(byte[] xml) throws SAXException, IOException {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            // Schutz vor XXE: DTDs sind verboten.
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var parser = f.newDocumentBuilder();
            parser.setErrorHandler(null);
            Document dokument = parser.parse(new ByteArrayInputStream(xml));
            Node body = dokument.getElementsByTagNameNS(SOAP, "Body").item(0);
            for (Node n = body == null ? null : body.getFirstChild(); n != null; n = n.getNextSibling()) {
                if (n instanceof Element e) {
                    if (!NS.equals(e.getNamespaceURI()) || !"deckungPruefenAnfrage".equals(e.getLocalName())) {
                        break;
                    }
                    SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                            .newSchema(Deckungsdienst.class.getResource("/deckung.xsd"))
                            .newValidator().validate(new DOMSource(e));
                    return e;
                }
            }
            throw new IllegalArgumentException("Keine deckungPruefenAnfrage im Body");
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String feld(Element e, String name) {
        return e.getElementsByTagNameNS(NS, name).item(0).getTextContent().trim();
    }

    private static void fault(HttpExchange x, String code, String text) throws IOException {
        antworten(x, 500, """
                <soapenv:Fault>
                      <faultcode>soapenv:Client</faultcode>
                      <faultstring>%s</faultstring>
                      <detail><d:deckungFehler xmlns:d="%s"><d:code>%s</d:code></d:deckungFehler></detail>
                    </soapenv:Fault>""".formatted(text, NS, code));
    }

    private static void antworten(HttpExchange x, int status, String inhalt) throws IOException {
        Server.senden(x, status, "text/xml", """
                <?xml version="1.0" encoding="UTF-8"?>
                <soapenv:Envelope xmlns:soapenv="%s">
                  <soapenv:Body>
                    %s
                  </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(SOAP, inhalt));
    }

    private static String ressource(String name) throws IOException {
        try (InputStream in = Deckungsdienst.class.getResourceAsStream("/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
