package evp;

import java.math.BigDecimal;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.SwingUtilities;
import org.hsqldb.server.Server;
import org.junit.*;
import org.junit.runners.MethodSorters;
import static org.junit.Assert.*;

/** Rekonstruierte Abnahmetests. Jeder Test beginnt mit der Ausgangsdatenbank. */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ProduktverwaltungTest {
    private static final String LOKAL = "jdbc:hsqldb:hsql://localhost/";
    private static final String IP = "jdbc:hsqldb:hsql://127.0.0.1/";
    private static Server server;
    private Produktverwaltung gui;

    @BeforeClass public static void serverStarten() throws Exception {
        server = Testdatenbank.starten();
    }

    @AfterClass public static void serverStoppen() {
        if (server != null) server.stop();
    }

    @Before public void vorbereiten() throws Exception {
        Testdatenbank.skriptAusfuehren("/testdaten.sql");
        gui = imEdt(Produktverwaltung::new);
        gui.setVisible(true);
    }

    @After public void fensterSchliessen() throws Exception {
        if (gui != null) bediene(gui::dispose);
    }

    private static <T> T imEdt(Callable<T> arbeit) throws Exception {
        var ergebnis = new FutureTask<>(arbeit);
        SwingUtilities.invokeAndWait(ergebnis);
        try {
            return ergebnis.get();
        } catch (java.util.concurrent.ExecutionException ex) {
            if (ex.getCause() instanceof AssertionError fehler) throw fehler;
            throw ex;
        }
    }

    private static void bediene(Runnable arbeit) throws Exception {
        imEdt(() -> { arbeit.run(); return null; });
    }

    private void anmelden(String passwort) {
        gui.tfURL.setText(LOKAL);
        gui.tfUser.setText("SA");
        gui.pfPasswort.setText(passwort);
        gui.buAnmelden.doClick(0);
    }

    private void suche(String nr) {
        gui.ffNr.setText(nr);
        gui.ffNr.postActionEvent();
    }

    private int zeile(int nr) {
        for (int i = 0; i < gui.jTable.getRowCount(); i++) {
            if (zahl(gui.jTable.getValueAt(i, 0)).intValueExact() == nr) return i;
        }
        fail("Produkt " + nr + " fehlt in der Tabelle.");
        return -1;
    }

    private static BigDecimal zahl(Object wert) {
        assertNotNull("Zahlenwert fehlt", wert);
        return new BigDecimal(wert.toString().trim().replace(',', '.'));
    }

    private static void betrag(String erwartet, Object wert) {
        assertEquals("Zahlenwert: " + wert + ", erwartet: " + erwartet,
                0, new BigDecimal(erwartet).compareTo(zahl(wert)));
    }

    private void produkt(int id, String name, String preis) {
        betrag(Integer.toString(id), gui.ffNr.getText());
        assertEquals(name, gui.tfName.getText());
        betrag(preis, gui.ffPreis.getText());
    }

    private void gesperrt() {
        assertFalse("Produktauswahl ausblenden", gui.produktauswahl.isVisible());
        assertEquals("Keine Produktzeilen anzeigen", 0, gui.jTable.getRowCount());
    }

    private List<String> urls() {
        List<String> eintraege = new ArrayList<>();
        for (int i = 0; i < gui.cbURL.getItemCount(); i++) eintraege.add(gui.cbURL.getItemAt(i));
        return eintraege;
    }

    private static String datenbankwert(String abfrage, int nr) throws Exception {
        try (var db = DriverManager.getConnection(IP, "SA", "");
             PreparedStatement sql = db.prepareStatement(abfrage)) {
            sql.setInt(1, nr);
            try (var treffer = sql.executeQuery()) {
                return treffer.next() ? treffer.getString(1) : null;
            }
        }
    }

    @Test public void test010Title() throws Exception {
        bediene(() -> assertTrue("Titel mit Produktverwaltung, Name und Klasse",
                gui.getTitle().matches("Produktverwaltung.+\\S.*,\\s*\\S.*")));
    }

    @Test public void test020URLbeimStart() throws Exception {
        bediene(() -> assertEquals(LOKAL, gui.tfURL.getText()));
    }

    @Test public void test030UserBeimStart() throws Exception {
        bediene(() -> assertEquals("SA", gui.tfUser.getText()));
    }

    @Test public void test040PasswortBeimStart() throws Exception {
        bediene(() -> assertEquals(0, gui.pfPasswort.getPassword().length));
    }

    @Test public void test050ComboBoxBeimStart() throws Exception {
        bediene(() -> assertEquals(List.of(LOKAL, IP), urls()));
    }

    @Test public void test060URLnachAuswahlVonItem1() throws Exception {
        bediene(() -> {
            assertTrue("Zweiter Eintrag fehlt", gui.cbURL.getItemCount() > 1);
            gui.cbURL.setSelectedIndex(1);
            assertEquals(IP, gui.tfURL.getText());
        });
    }

    @Test public void test070ComboboxNachDerAblageEinerURL() throws Exception {
        bediene(() -> {
            String neu = "jdbc:hsqldb:hsql://192.168.78.134/";
            gui.tfURL.setText(neu);
            gui.buURL.doClick(0);
            assertTrue("Neue URL fehlt", urls().contains(neu));
            assertTrue(urls().containsAll(List.of(LOKAL, IP)));
        });
    }

    @Test public void test080ProduktauswahlBeimStart() throws Exception {
        bediene(this::gesperrt);
    }

    @Test public void test090FehlerhafteAnmeldung() throws Exception {
        bediene(() -> {
            gui.taMeldungen.setText("");
            anmelden("falsch");
            gesperrt();
            assertFalse("Fehlermeldung fehlt", gui.taMeldungen.getText().isBlank());
        });
    }

    @Test public void test095FehlerhafteNachErfolgreicherAnmeldung() throws Exception {
        bediene(() -> {
            anmelden("");
            assertEquals(4, gui.jTable.getRowCount());
            gui.taMeldungen.setText("");
            anmelden("falsch");
            gesperrt();
            assertFalse("Fehlermeldung fehlt", gui.taMeldungen.getText().isBlank());
        });
    }

    @Test public void test100KorrekteAnmeldung() throws Exception {
        bediene(() -> { anmelden(""); assertTrue(gui.produktauswahl.isVisible()); assertEquals(4, gui.jTable.getRowCount()); });
    }

    @Test public void test110ProduktAuswahlNachAnmeldung() throws Exception {
        bediene(() -> { anmelden(""); produkt(100, "Produkt1", "11"); });
    }

    @Test public void test120ProduktAuswahlUmsatzNachAnmeldung() throws Exception {
        bediene(() -> { anmelden(""); betrag("31", gui.tfUmsatz.getText()); });
    }

    @Test public void test130TabellenUeberschriftenNachAnmeldung() throws Exception {
        bediene(() -> {
            anmelden("");
            var namen = List.of("Nr.", "Name", "Preis", "Umsatz");
            assertEquals(namen.size(), gui.jTable.getColumnCount());
            for (int i = 0; i < namen.size(); i++) assertEquals(namen.get(i), gui.jTable.getColumnName(i));
        });
    }

    @Test public void test140TabelleNrNamePreisNachAnmeldung() throws Exception {
        bediene(() -> {
            anmelden("");
            assertEquals(4, gui.jTable.getRowCount());
            for (int i = 0; i < 4; i++) {
                assertEquals(i, zeile(100 * (i + 1)));
                assertEquals("Produkt" + (i + 1), gui.jTable.getValueAt(i, 1));
                betrag(Integer.toString(11 + i), gui.jTable.getValueAt(i, 2));
            }
        });
    }

    @Test public void test150TabelleUmsatzNachAnmeldung() throws Exception {
        bediene(() -> {
            anmelden("");
            var umsatz = List.of("31", "36", "25", "0");
            for (int i = 0; i < umsatz.size(); i++) betrag(umsatz.get(i), gui.jTable.getValueAt(zeile(100 * (i + 1)), 3));
        });
    }

    @Test public void test160ButtonAB() throws Exception {
        bediene(() -> { anmelden(""); gui.buAb.doClick(0); produkt(200, "Produkt2", "12"); betrag("36", gui.tfUmsatz.getText()); });
    }

    @Test public void test170ButtonAUF() throws Exception {
        bediene(() -> { anmelden(""); gui.buAb.doClick(0); gui.buAuf.doClick(0); produkt(100, "Produkt1", "11"); });
    }

    @Test public void test180EingabeGueltigeNr() throws Exception {
        bediene(() -> { anmelden(""); suche("300"); produkt(300, "Produkt3", "13"); betrag("25", gui.tfUmsatz.getText()); });
    }

    @Test public void test190EingabeUngueltigeNr() throws Exception {
        bediene(() -> {
            anmelden(""); gui.taMeldungen.setText(""); suche("999");
            produkt(100, "Produkt1", "11");
            assertFalse("Hinweis zur Nummer fehlt", gui.taMeldungen.getText().isBlank());
        });
    }

    @Test public void test200PreisAendern() throws Exception {
        bediene(() -> {
            anmelden(""); suche("200"); gui.ffPreis.setText("15,50"); gui.buAendern.doClick(0);
            betrag("15.50", gui.jTable.getValueAt(zeile(200), 2));
            betrag("36", gui.jTable.getValueAt(zeile(200), 3));
        });
        betrag("15.50", datenbankwert("SELECT PRICE FROM PRODUCT WHERE ID=?", 200));
    }

    private void neu() {
        gui.ffNr.setText("500");
        gui.tfName.setText("Produkt5");
        gui.ffPreis.setText("9,50");
        gui.buNeu.doClick(0);
    }

    @Test public void test210ProduktEinfuegen() throws Exception {
        bediene(() -> {
            anmelden(""); neu(); assertEquals(5, gui.jTable.getRowCount());
            int i = zeile(500);
            assertEquals("Produkt5", gui.jTable.getValueAt(i, 1));
            betrag("9.50", gui.jTable.getValueAt(i, 2)); betrag("0", gui.jTable.getValueAt(i, 3));
        });
        assertEquals("Produkt5", datenbankwert("SELECT NAME FROM PRODUCT WHERE ID=?", 500));
        betrag("9.50", datenbankwert("SELECT PRICE FROM PRODUCT WHERE ID=?", 500));
    }

    @Test public void test220ProduktLoeschen() throws Exception {
        bediene(() -> {
            anmelden(""); suche("400"); produkt(400, "Produkt4", "14"); gui.buLoeschen.doClick(0);
            assertEquals(3, gui.jTable.getRowCount());
            for (int nr : List.of(100, 200, 300)) zeile(nr);
        });
        assertNull(datenbankwert("SELECT ID FROM PRODUCT WHERE ID=?", 400));
    }
}
