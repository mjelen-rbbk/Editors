import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import org.hsqldb.server.Server;
import org.hsqldb.server.ServerConstants;

/** Vorgegebene Testumgebung. Bei jedem Programmstart entsteht eine neue Datenbank. */
public final class Testdatenbank {
    private Testdatenbank() {}

    public static void main(String[] args) throws Exception {
        Server server = starten();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("Übungsdatenbank gestartet: jdbc:hsqldb:hsql://127.0.0.1/");
        System.out.println("Benutzer: SA, Passwort: leer");
        System.out.println("Zum Beenden die Ausführung stoppen.");

        // Keep the database running until the process is stopped.
        new CountDownLatch(1).await();
    }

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
            return server;
        } catch (IllegalStateException fehler) {
            server.stop();
            throw fehler;
        }
    }
}
