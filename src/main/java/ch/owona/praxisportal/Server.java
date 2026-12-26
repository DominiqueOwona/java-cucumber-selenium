package ch.owona.praxisportal;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/** Startet Portal und SOAP-Dienst in einem Prozess. Port 0 wählt einen freien Port. */
public final class Server implements AutoCloseable {

    private final HttpServer http;
    private final ExecutorService threads = Executors.newCachedThreadPool();

    public Server(int port, Fehler fehler) throws IOException {
        http = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        Portal portal = new Portal(fehler, adresse() + "/ws/deckung");
        Deckungsdienst dienst = new Deckungsdienst(fehler);
        http.createContext("/", portal::bearbeiten);
        http.createContext("/ws/", dienst::bearbeiten);
        http.setExecutor(threads);
        http.start();
    }

    /** Startet auf einem freien Port, mit dem Fehler aus -Dfehler (falls gesetzt). */
    public static Server starten() throws IOException {
        return new Server(0, Fehler.ausSystemProperty());
    }

    public String adresse() {
        return "http://127.0.0.1:" + http.getAddress().getPort();
    }

    @Override
    public void close() {
        http.stop(0);
        threads.shutdownNow();
    }

    static void senden(HttpExchange x, int status, String typ, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", typ + "; charset=utf-8");
        x.sendResponseHeaders(status, bytes.length);
        try (var aus = x.getResponseBody()) {
            aus.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8085;
        Server server = new Server(port, Fehler.ausSystemProperty());
        System.out.println("Praxisportal: " + server.adresse());
        System.out.println("WSDL:         " + server.adresse() + "/ws/deckung?wsdl");
    }
}
