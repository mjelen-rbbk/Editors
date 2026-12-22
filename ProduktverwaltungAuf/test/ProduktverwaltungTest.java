
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;
import org.junit.runners.MethodSorters;

/**
 * Automatisierter GUI-Test (EDT-sicher ohne Timing-Probleme)
 *
 * @author rla
 * @version 2.7
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ProduktverwaltungTest {

    @Test
    public void test010Title() {
        String title = getOnEDT(() -> frame.getTitle()).toLowerCase().trim();
        assertTrue(title.contains("produktverwaltung"));
        assertTrue(title.contains("(c)"));
        assertTrue(title.contains("202"));
        assertTrue(title.contains("it"));
        assertFalse(title.contains("itxx"));
        String[] words = title.split(" ");
        assertTrue(words.length > 4);
        name = words[3] + " " + words[4];
        assertTrue(name.length() > 3);
        assertNotEquals("max mustermann,", name);
    }

    @Test
    public void test020URLbeimStart() {
        String url = getOnEDT(() -> frame.tfURL.getText());
        assertEquals("jdbc:hsqldb:hsql://localhost/", url);
    }

    @Test
    public void test030UserBeimStart() {
        String user = getOnEDT(() -> frame.tfLogin.getText());
        assertEquals("SA", user);
    }

    @Test
    public void test040PasswortBeimStart() {
        String pwd = getOnEDT(() -> new String(frame.pfLogin.getPassword()));
        assertEquals("", pwd);
    }

    @Test
    public void test050ComboboxBeimStart() {
        runOnEDT(() -> {
            JComboBox<String> cb = frame.cbURL;
            assertEquals(0, cb.getSelectedIndex());
            assertEquals("jdbc:hsqldb:hsql://localhost/", cb.getItemAt(0));
            assertEquals("jdbc:hsqldb:hsql://127.0.0.1/", cb.getItemAt(1));
        });
    }

    @Test
    public void test060URLnachAuswahlVonItem1() {
        runOnEDT(() -> frame.cbURL.setSelectedIndex(1));
        String url = getOnEDT(() -> frame.tfURL.getText());
        assertEquals("jdbc:hsqldb:hsql://127.0.0.1/", url);
    }

    @Test
    public void test070ComboboxNachDerAblageEinerURL() {
        runOnEDT(() -> {
            frame.tfURL.setText("TestItemEintrag");
            frame.buURL.doClick();
        });
        String item = getOnEDT(() -> {
            int index = frame.cbURL.getModel().getSize() - 1;
            return frame.cbURL.getItemAt(index);
        });
        assertEquals("TestItemEintrag", item);
    }

    @Test
    public void test080ProduktauswahlBeimStart() {
        assertFalse(getOnEDT(() -> frame.paProduktauswahl.isVisible()));
    }

    @Test
    public void test090FehlerhafteAnmeldung() {
        anmelden("looser", "falsches Passwort", "fehlerhafteURL");
        String meldung = getOnEDT(() -> frame.taMeldungen.getText());
        assertTrue(meldung.toLowerCase().contains("verbindungsaufbau zur datenbank nicht moeglich"));
        assertFalse(getOnEDT(() -> frame.paProduktauswahl.isVisible()));
    }

    @Test
    public void test095FehlerhafteNachErfolgreicherAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        anmelden("looser", "falsches Passwort", "fehlerhafteURL");
        String meldung = getOnEDT(() -> frame.taMeldungen.getText());
        assertTrue(meldung.toLowerCase().contains("verbindungsaufbau zur datenbank nicht moeglich"));
        assertFalse(getOnEDT(() -> frame.paProduktauswahl.isVisible()));
    }

    @Test
    public void test100KorrekteAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        String meldung = getOnEDT(() -> frame.taMeldungen.getText());
        assertTrue(meldung.toLowerCase().contains("verbindung zur datenbank aufgebaut"));
        assertTrue(getOnEDT(() -> frame.paProduktauswahl.isVisible()));
    }

    @Test
    public void test110ProduktAuswahlNachAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        assertEquals("0", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt0", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(10.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);
    }

    @Test
    public void test120ProduktAuswahlUmsatzNachAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        assertFalse(getOnEDT(() -> frame.tfUmsatz.isEditable()));
        assertEquals("10", getOnEDT(() -> frame.tfUmsatz.getText()));
    }

    @Test
    public void test130TabellenUeberschriftenNachAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        assertEquals("Nr.", getOnEDT(() -> frame.jTable.getColumnName(0)));
        assertEquals("Name", getOnEDT(() -> frame.jTable.getColumnName(1)));
        assertEquals("Preis", getOnEDT(() -> frame.jTable.getColumnName(2)));
        assertEquals("Umsatz", getOnEDT(() -> frame.jTable.getColumnName(3)));
    }

    @Test
    public void test140TabelleNrNamePreisNachAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        assertEquals("0", valueAt(0, 0));
        assertEquals("Produkt0", valueAt(0, 1));
        assertEquals(10.00, Double.parseDouble(valueAt(0, 2).replace(',', '.')), 0.001);

        assertEquals("400", valueAt(4, 0));
        assertEquals("Produkt4", valueAt(4, 1));
        assertEquals(14.00, Double.parseDouble(valueAt(4, 2).replace(',', '.')), 0.001);
    }

    @Test
    public void test150TabelleUmsatzNachAnmeldung() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        assertEquals("10", valueAt(0, 3));
        assertEquals("9", valueAt(1, 3));
        assertEquals("7", valueAt(2, 3));
        assertEquals("4", valueAt(3, 3));
        Object o = getOnEDT(() -> frame.jTable.getModel().getValueAt(4, 3));
        assertTrue(o == null
                || o.toString().equals("0")
                || o.toString().isEmpty());
    }

    @Test
    public void test160ButtonAB() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");

        runOnEDT(() -> frame.buAb.doClick());
        assertEquals("100", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt1", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(11.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAb.doClick());
        assertEquals("200", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt2", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(12.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAb.doClick());
        assertEquals("300", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt3", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(13.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAb.doClick());
        assertEquals("400", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt4", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(14.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAb.doClick());
        assertEquals("0", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt0", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(10.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);
    }

    @Test
    public void test170ButtonAUF() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");

        runOnEDT(() -> frame.buAuf.doClick());
        assertEquals("400", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt4", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(14.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAuf.doClick());
        assertEquals("300", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt3", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(13.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAuf.doClick());
        assertEquals("200", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt2", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(12.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAuf.doClick());
        assertEquals("100", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt1", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(11.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);

        runOnEDT(() -> frame.buAuf.doClick());
        assertEquals("0", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt0", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(10.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);
    }

    @Test
    public void test180EingabeGueltigeNr() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        runOnEDT(() -> {
            frame.ffNr.setText("200");
            frame.ffNr.postActionEvent();
        });
        assertEquals("200", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt2", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(12.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);
    }

    @Test
    public void test190EingabeUngueltigeNr() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        runOnEDT(() -> {
            frame.ffNr.setText("22");
            frame.ffNr.postActionEvent();
        });
        assertEquals("0", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("Produkt0", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(10.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);
    }

    @Test
    public void test200PreisAendern() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        runOnEDT(() -> {
            frame.ffPreis.setText("12.34");
            frame.buAendern.doClick();
        });
        assertEquals(12.34, Double.parseDouble(valueAt(0, 2).replace(',', '.')), 0.001);

        runOnEDT(() -> {
            frame.ffPreis.setText("10.00");
            frame.buAendern.doClick();
        });
        assertEquals(10.00, Double.parseDouble(valueAt(0, 2).replace(',', '.')), 0.001);
    }

    @Test
    public void test210neuesProduktEinfuegen() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        runOnEDT(() -> frame.buNeu.doClick());
        assertTrue(Integer.parseInt(valueAt(5, 0)) > 40);
        assertEquals("neues Produkt", getOnEDT(() -> frame.tfName.getText()));
        assertEquals(0.00, Double.parseDouble(getOnEDT(() -> frame.ffPreis.getText()).replace(',', '.')), 0.001);
    }
    
    @Test
    public void test215neuesProduktEinfuegen() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        int size = getOnEDT(() -> frame.jTable.getModel().getRowCount());
        runOnEDT(() -> frame.buNeu.doClick());
        assertTrue(size < getOnEDT(() -> frame.jTable.getModel().getRowCount()));
        
        runOnEDT(() -> frame.buAuf.doClick());
        size = getOnEDT(() -> frame.jTable.getModel().getRowCount());
        runOnEDT(() -> frame.buNeu.doClick());
        assertTrue(size < getOnEDT(() -> frame.jTable.getModel().getRowCount()));
    }

    @Test
    public void test220ProduktLoeschen() {
        anmelden("SA", "", "jdbc:hsqldb:hsql://localhost/");
        int size = getOnEDT(() -> frame.jTable.getModel().getRowCount());
        runOnEDT(() -> frame.buLoeschen.doClick());
        assertTrue(size > getOnEDT(() -> frame.jTable.getModel().getRowCount()));
        assertEquals("", getOnEDT(() -> frame.ffNr.getText()));
        assertEquals("", getOnEDT(() -> frame.tfName.getText()));
    }

    //////////////////////////////
    // Interne Testorganisation //
    //////////////////////////////
    private static Produktverwaltung frame;

    private void anmelden(String user, String pwd, String url) {
        runOnEDT(() -> {
            frame.tfLogin.setText(user);
            frame.pfLogin.setText(pwd);
            frame.tfURL.setText(url);
            frame.buAnmelden.doClick();
        });
    }

    private String valueAt(int i, int j) {
        return getOnEDT(() -> frame.jTable.getModel().getValueAt(i, j).toString());
    }

    /**
     * Fuehrt eine GUI-Aktion sicher im EDT aus und wartet, bis auch alle
     * Folge-Events im EDT abgearbeitet sind.
     */
    private static void runOnEDT(Runnable action) {
        try {
            SwingUtilities.invokeAndWait(action);
            flushEDT();
        } catch (Exception ex) {
            throw new AssertionError("Fehler bei EDT-Ausfuehrung: " + ex, ex);
        }
    }

    /**
     * Liest einen Wert aus einer Swing-Komponente sicher im EDT aus.
     */
    private static <T> T getOnEDT(Supplier<T> supplier) {
        AtomicReference<T> result = new AtomicReference<>();
        runOnEDT(() -> result.set(supplier.get()));
        return result.get();
    }

    /**
     * Leert die Swing Event-Queue vollstaendig.
     */
    private static void flushEDT() {
        try {
            SwingUtilities.invokeAndWait(() -> {
            });
            SwingUtilities.invokeAndWait(() -> {
            });
        } catch (Exception ex) {
            throw new AssertionError("Fehler beim Warten auf EDT: " + ex, ex);
        }
    }

    private static String name = "Max Mustermann";

    public ProduktverwaltungTest() {
    }

    @BeforeClass
    public static void setUpClass() {
        String sql = "Verbindungsaufbau";
        try {
            Class.forName("org.hsqldb.jdbcDriver");
        } catch (ClassNotFoundException ex) {
            System.err.println("Datenbanktreiber fehlt!");
        }
        try (Connection con = DriverManager.getConnection(
                "jdbc:hsqldb:hsql://localhost", "SA", "")) {
            Statement st = con.createStatement();

            sql = "DROP TABLE Item IF EXISTS";
            st.executeUpdate(sql);

            sql = "DROP TABLE Invoice IF EXISTS";
            st.executeUpdate(sql);

            sql = "DROP TABLE Customer IF EXISTS";
            st.executeUpdate(sql);

            sql = "DROP TABLE Product IF EXISTS";
            st.executeUpdate(sql);

            sql = "CREATE TABLE Product(\n"
                    + "   Id    INTEGER,\n"
                    + "   Name  VARCHAR(30),\n"
                    + "   Price DOUBLE,\n"
                    + "   PRIMARY KEY( Id)\n"
                    + ")";
            st.executeUpdate(sql);

            sql = "CREATE TABLE Customer(\n"
                    + "   Id        INTEGER,\n"
                    + "   FirstName VARCHAR(30),\n"
                    + "   LastName  VARCHAR(30),\n"
                    + "   Street    VARCHAR(30),\n"
                    + "   City      VARCHAR(30),\n"
                    + "   PRIMARY KEY( Id)\n"
                    + ")";
            st.executeUpdate(sql);

            sql = "CREATE TABLE Invoice(\n"
                    + "   Id         INTEGER,\n"
                    + "   CustomerId INTEGER,\n"
                    + "   Total      DOUBLE,\n"
                    + "   PRIMARY KEY( Id),\n"
                    + "   FOREIGN KEY( CustomerId) REFERENCES Customer\n"
                    + ")";
            st.executeUpdate(sql);

            sql = "CREATE TABLE Item(\n"
                    + "   InvoiceId INTEGER,\n"
                    + "   Item      INTEGER,\n"
                    + "   ProductId INTEGER,\n"
                    + "   Quantity  INTEGER,\n"
                    + "   Cost      DOUBLE,\n"
                    + "   PRIMARY KEY( InvoiceId, Item),\n"
                    + "   FOREIGN KEY( InvoiceId) REFERENCES Invoice,\n"
                    + "   FOREIGN KEY( ProductId) REFERENCES Product\n"
                    + "      ON DELETE CASCADE\n"
                    + ")";
            st.executeUpdate(sql);

            enterDbData(st);
        } catch (Exception e) {
            System.err.println("Fehler " + e + " im Unit-Test fuer Produktverwaltung.\n"
                    + "SQL: " + sql);
        }
    }

    private static final String EOL = System.getProperty("line.separator");
    private static final StringBuilder builder = new StringBuilder();
    private static int numberOfPassedTests = 0;

    @Rule
    public TestWatcher watchman = new TestWatcher() {

        @Override
        protected void failed(Throwable e, Description description) {
            if (description != null) {
                builder.append(description);
            }
            if (e != null) {
                builder.append(' ');
                builder.append(e);
            }
            builder.append(" FAIL");
            builder.append(EOL);
        }

        @Override
        protected void succeeded(Description description) {
            if (description != null) {
                builder.append(description);
            }
            builder.append(" OK");
            builder.append(EOL);
            ++numberOfPassedTests;
        }
    };

    @AfterClass
    public static void tearDownClass() {
        String txt = LocalTime.now() + frame.getName() + " "
                + name + " " + numberOfPassedTests + "\n";
        System.out.println("Tests beendet. " + frame.getName());
        try {
            Files.write(Paths.get(".test.log"), txt.getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    @Before
    public void setUp() {
        // Testdatenbank einrichten
        String sql;
        try {
            Class.forName("org.hsqldb.jdbcDriver");
        } catch (ClassNotFoundException ex) {
            System.err.println("Datenbanktreiber fehlt!");
        }
        try (Connection con = DriverManager.getConnection(
                "jdbc:hsqldb:hsql://localhost", "SA", "")) {
            Statement st = con.createStatement();
            sql = "DELETE FROM Item";
            st.executeUpdate(sql);
            sql = "DELETE FROM Invoice";
            st.executeUpdate(sql);
            sql = "DELETE FROM Product";
            st.executeUpdate(sql);
            sql = "DELETE FROM Customer";
            st.executeUpdate(sql);

            enterDbData(st);
        } catch (SQLException e) {
            System.err.println("Fehler: " + e + " bei der Testvorbereitung");
        }

        // Statische Felder VOR dem Start zuruecksetzen!
        Produktverwaltung.frame = null;
        Produktverwaltung.initDone = false;
        frame = null;

        // GUI zum Testen erzeugen
        Produktverwaltung.main(null);

        // Auf Abschluss der Initialisierung warten (mit Timeout)
        long deadline = System.currentTimeMillis() + 5000;
        while (!Produktverwaltung.initDone || Produktverwaltung.frame == null) {
            if (System.currentTimeMillis() > deadline) {
                fail("Timeout beim Starten der Produktverwaltung-GUI.");
            }
            try {
                Thread.sleep(5);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                fail("Warten auf GUI-Start unterbrochen.");
            }
        }
        frame = Produktverwaltung.frame;
        flushEDT();
    }

    private static void enterDbData(Statement st) throws SQLException {
        String sql;
        for (int i = 0; i < 5; ++i) {
            sql = "INSERT INTO Product VALUES(" + (i * 100)
                    + ",'Produkt" + i
                    + "'," + (10 + i) + ")";
            st.executeUpdate(sql);
            sql = "INSERT INTO Customer( Id, Firstname) VALUES(" + (i * 10)
                    + ",'Customer" + i
                    + "')";
            st.executeUpdate(sql);
            sql = "INSERT INTO Invoice VALUES(" + i
                    + "," + (i * 10)
                    + ", 123.45"
                    + ")";
            st.executeUpdate(sql);
        }
        for (int i = 1; i < 5; ++i) {
            for (int j = 0; j < i; ++j) {
                sql = "INSERT INTO Item VALUES(" + i + ","
                        + j + ","
                        + (j * 100) + ","
                        + i + ","
                        + (10 + j) + ")";
                st.executeUpdate(sql);
            }
        }
    }

    @After
    public void tearDown() {
        if (frame != null) {
            runOnEDT(() -> frame.dispose());
        }
        Produktverwaltung.frame = null;
        Produktverwaltung.initDone = false;
    }
}
