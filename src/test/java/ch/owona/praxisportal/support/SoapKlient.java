package ch.owona.praxisportal.support;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.SchemaFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/** Sendet eine SOAP-Anfrage und liest die XML-Antwort aus. */
public class SoapKlient {

    private static final String NS = "http://owona.ch/deckung/v1";

    private final HttpResponse<String> antwort;
    private final Document xml;

    private SoapKlient(HttpResponse<String> antwort, Document xml) {
        this.antwort = antwort;
        this.xml = xml;
    }

    public static SoapKlient abfragen(String adresse, String karte, String stichtag) throws Exception {
        String anfrage = """
                <?xml version="1.0" encoding="UTF-8"?>
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:d="%s">
                  <soapenv:Body>
                    <d:deckungPruefenAnfrage>
                      <d:kartennummer>%s</d:kartennummer>
                      <d:stichtag>%s</d:stichtag>
                    </d:deckungPruefenAnfrage>
                  </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(NS, karte, stichtag);
        HttpResponse<String> antwort = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(adresse))
                        .timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "text/xml; charset=utf-8")
                        .header("SOAPAction", "\"" + NS + "/deckungPruefen\"")
                        .POST(HttpRequest.BodyPublishers.ofString(anfrage)).build(),
                HttpResponse.BodyHandlers.ofString());
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        return new SoapKlient(antwort, f.newDocumentBuilder().parse(new InputSource(new StringReader(antwort.body()))));
    }

    public int httpStatus() {
        return antwort.statusCode();
    }

    /** Text eines Elements aus dem Namensraum des Dienstes; leer, wenn es fehlt. */
    public String feld(String name) {
        NodeList treffer = xml.getElementsByTagNameNS(NS, name);
        return treffer.getLength() == 0 ? "" : treffer.item(0).getTextContent();
    }

    /** Prüft die Nutzdaten gegen das XSD. Liefert die Schemaverletzung oder einen leeren Text. */
    public String schemaVerletzung(String xsd) throws IOException, SAXException {
        Element nutzdaten = (Element) xml.getElementsByTagNameNS(NS, "deckungPruefenAntwort").item(0);
        if (nutzdaten == null) {
            return "Element deckungPruefenAntwort fehlt";
        }
        var pruefer = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                .newSchema(SoapKlient.class.getResource("/" + xsd)).newValidator();
        try {
            pruefer.validate(new DOMSource(nutzdaten));
            return "";
        } catch (SAXException e) {
            return e.getMessage();
        }
    }
}
