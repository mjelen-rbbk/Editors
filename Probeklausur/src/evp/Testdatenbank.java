package evp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Objects;
import org.hsqldb.server.Server;
import org.hsqldb.server.ServerConstants;

/** Vorgegebene Testumgebung. Bei jedem Programmstart entsteht eine neue Datenbank. */
final class Testdatenbank {
    private Testdatenbank() {}

    static Server starten() throws Exception {
        Server server = new Server();
        server.setLogWriter(null);
        server.setNoSystemExit(true);
        server.setAddress("127.0.0.1");
        server.setPort(9001);
        server.setDatabaseName(0, "");
        server.setDatabasePath(0, "mem:evp");
        server.start();
        try {
            if (server.getState() != ServerConstants.SERVER_STATE_ONLINE) {
                throw new IllegalStateException("Start der Übungsdatenbank auf Port 9001 fehlgeschlagen.",
                        server.getServerError());
            }
            skriptAusfuehren("/schema.sql");
            skriptAusfuehren("/testdaten.sql");
            return server;
        } catch (Exception fehler) {
            server.stop();
            throw fehler;
        }
    }

    static void skriptAusfuehren(String pfad) throws Exception {
        var datei = Objects.requireNonNull(Testdatenbank.class.getResourceAsStream(pfad));
        try (var leser = new BufferedReader(new InputStreamReader(datei, StandardCharsets.UTF_8));
             Connection verbindung = DriverManager.getConnection("jdbc:hsqldb:hsql://127.0.0.1/", "SA", "");
             Statement sql = verbindung.createStatement()) {
            // Die mitgelieferte Datei enthält genau eine vollständige Anweisung pro Zeile.
            for (String zeile : leser.lines().toList()) {
                if (!zeile.isBlank()) {
                    sql.executeUpdate(zeile);
                }
            }
        }
    }
}
