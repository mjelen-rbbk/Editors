
import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Vollständige GUI-Tests für MiniCalc gemäß Spezifikation.
 */
public class MiniCalcTest {

    private static final double DELTA = 1e-9;
    private static final String[] EXPECTED_OPERATIONS = {
        "+", "-", "*", "/", "1/x", "x<->y"
    };

    private static Robot robot;
    private MiniCalc gui;

    @BeforeClass
    public static void setUpClass() throws AWTException {
        robot = new Robot();
        robot.setAutoDelay(10);
    }

    @Before
    public void setUp() throws Exception {
        MiniCalc.gui = null;
        MiniCalc.initDone = false;

        MiniCalc.main(null);
        while (!MiniCalc.initDone || (gui = MiniCalc.gui) == null) {
            Thread.yield();
        }

        onEdt(() -> {
            gui.toFront();
            gui.requestFocus();
        });
        pause();
    }

    @After
    public void tearDown() throws Exception {
        if (gui != null) {
            onEdt(() -> {
                gui.setVisible(false);
                gui.dispose();
            });
        }
        MiniCalc.gui = null;
        MiniCalc.initDone = false;
    }

    // -------------------------------------------------------------------------
    // Hilfsmethoden
    // -------------------------------------------------------------------------
    /**
     * Wartet kurz und synchronisiert mit der AWT-Ereigniswarteschlange, damit
     * zuvor ausgelöste UI- und Tastaturereignisse vollständig verarbeitet sind.
     */
    private static void pause() {
        try {
            Thread.sleep(60);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        robot.waitForIdle();
    }

    /**
     * Führt eine Aktion synchron auf dem Swing Event Dispatch Thread (EDT) aus.
     *
     * @param action die auszuführende Aktion
     * @throws Exception falls der Thread unterbrochen wird oder in der Aktion
     * eine Ausnahme auftritt
     */
    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    /**
     * Ermittelt einen Wert synchron auf dem Swing Event Dispatch Thread (EDT).
     *
     * @param <T> Typ des Rückgabewerts
     * @param supplier Funktion, die den gewünschten Wert aus der GUI liest
     * @return der auf dem EDT ermittelte Wert
     * @throws Exception falls der Thread unterbrochen wird oder beim Auslesen
     * eine Ausnahme auftritt
     */
    private static <T> T getOnEdt(Supplier<T> supplier) throws Exception {
        final Object[] holder = new Object[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T result = (T) holder[0];
        return result;
    }

    /**
     * Trägt die beiden Argumente ein, wählt optional die gewünschte Operation
     * in der ComboBox aus und löst die Berechnung über den Berechnen-Button
     * aus.
     *
     * @param arg1 Text für das erste Eingabefeld
     * @param op auszuwählende Operation (bei {@code null} bleibt die aktuelle
     * Auswahl unverändert)
     * @param arg2 Text für das zweite Eingabefeld
     * @throws Exception falls beim Zugriff auf den EDT eine Ausnahme auftritt
     */
    private void calc(String arg1, String op, String arg2) throws Exception {
        onEdt(() -> {
            gui.tfArg1.setText(arg1);
            gui.tfArg2.setText(arg2);
            if (op != null) {
                gui.cbOperation.setSelectedItem(op);
            }
            gui.buCalc.doClick();
        });
        pause();
    }

    /**
     * Liest den aktuellen Text des Ergebnisfelds auf dem EDT aus und parst ihn
     * als Fließkommazahl. Ein Komma als Dezimaltrennzeichen wird dabei in einen
     * Punkt umgewandelt.
     *
     * @return das geparste Ergebnis als {@code double}
     * @throws Exception falls der EDT-Zugriff fehlschlägt oder der Text keine
     * gültige Zahl darstellt
     */
    private double getResultAsDouble() throws Exception {
        String text = getOnEdt(() -> gui.tfResult.getText()).trim().replace(',', '.');
        return Double.parseDouble(text);
    }

    /**
     * Simuliert das Drücken und Loslassen einer einzelnen Taste über den
     * {@link Robot} und wartet anschließend auf die Verarbeitung des
     * Ereignisses.
     *
     * @param keyCode Tastencode gemäß {@link KeyEvent} (z. B.
     * {@link KeyEvent#VK_ENTER})
     */
    private void pressKey(int keyCode) {
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
        pause();
    }

    /**
     * Simuliert das Auslösen eines {@link KeyStroke} (einschließlich
     * zugehöriger Modifier-Tasten wie Strg, Alt, Shift oder Meta) über den
     * {@link Robot}. Alle gedrückten Modifier-Tasten werden im
     * {@code finally}-Block garantiert wieder losgelassen.
     *
     * @param ks der auszulösende {@code KeyStroke} (darf nicht {@code null}
     * sein)
     */
    private void pressKeyStroke(KeyStroke ks) {
        assertNotNull("KeyStroke darf nicht null sein", ks);
        int modifiers = ks.getModifiers();
        int keyCode = ks.getKeyCode();
        if (keyCode == KeyEvent.VK_UNDEFINED) {
            keyCode = KeyEvent.getExtendedKeyCodeForChar(ks.getKeyChar());
        }

        boolean ctrl = (modifiers & (InputEvent.CTRL_DOWN_MASK | InputEvent.CTRL_MASK)) != 0;
        boolean alt = (modifiers & (InputEvent.ALT_DOWN_MASK | InputEvent.ALT_MASK)) != 0;
        boolean shift = (modifiers & (InputEvent.SHIFT_DOWN_MASK | InputEvent.SHIFT_MASK)) != 0;
        boolean meta = (modifiers & (InputEvent.META_DOWN_MASK | InputEvent.META_MASK)) != 0;

        try {
            if (ctrl) {
                robot.keyPress(KeyEvent.VK_CONTROL);
            }
            if (alt) {
                robot.keyPress(KeyEvent.VK_ALT);
            }
            if (shift) {
                robot.keyPress(KeyEvent.VK_SHIFT);
            }
            if (meta) {
                robot.keyPress(KeyEvent.VK_META);
            }

            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        } finally {
            if (meta) {
                robot.keyRelease(KeyEvent.VK_META);
            }
            if (shift) {
                robot.keyRelease(KeyEvent.VK_SHIFT);
            }
            if (alt) {
                robot.keyRelease(KeyEvent.VK_ALT);
            }
            if (ctrl) {
                robot.keyRelease(KeyEvent.VK_CONTROL);
            }
        }
        pause();
    }

    /**
     * Sammelt alle einfachen Menüeinträge ({@link JMenuItem}) einer
     * {@link JMenuBar} rekursiv über alle Menüs und Untermenüs hinweg ein.
     *
     * @param menuBar die zu durchsuchende Menüleiste (darf {@code null} sein)
     * @return Liste aller gefundenen Menüeinträge; leer, falls {@code menuBar}
     * {@code null} ist oder keine Einträge enthält
     */
    private List<JMenuItem> getAllMenuItems(JMenuBar menuBar) {
        List<JMenuItem> items = new ArrayList<>();
        if (menuBar == null) {
            return items;
        }
        for (int i = 0; i < menuBar.getMenuCount(); i++) {
            JMenu menu = menuBar.getMenu(i);
            if (menu != null) {
                collectMenuItems(menu, items);
            }
        }
        return items;
    }

    /**
     * Rekursive Hilfsmethode zum Durchlaufen eines {@link JMenu} und Hinzufügen
     * aller enthaltenen Blatt-Menüeinträge zur Zielliste.
     *
     * @param menu das zu durchsuchende Menü
     * @param target Zielliste für die gefundenen {@link JMenuItem}-Instanzen
     */
    private void collectMenuItems(JMenu menu, List<JMenuItem> target) {
        for (int i = 0; i < menu.getItemCount(); i++) {
            JMenuItem item = menu.getItem(i);
            if (item instanceof JMenu) {
                collectMenuItems((JMenu) item, target);
            } else if (item != null) {
                target.add(item);
            }
        }
    }

    /**
     * Sucht in der Menüleiste der GUI nach dem {@link JMenuItem}, das zu der
     * angegebenen Operation gehört. Prüft zuerst auf exakte Übereinstimmung mit
     * Menütext oder ActionCommand und nutzt anschließend eine Teilstring-Suche
     * im Menütext als Fallback.
     *
     * @param op Bezeichnung der gesuchten Operation (z. B.
     * {@code "+"}, {@code "1/x"})
     * @return das passende {@link JMenuItem} oder {@code null}, falls kein
     * Eintrag gefunden wurde
     * @throws Exception falls beim Zugriff auf den EDT eine Ausnahme auftritt
     */
    private JMenuItem findMenuItemForOperation(String op) throws Exception {
        return getOnEdt(() -> {
            List<JMenuItem> allItems = getAllMenuItems(gui.getJMenuBar());
            // Zuerst exakter Treffer auf Text oder ActionCommand
            for (JMenuItem item : allItems) {
                if (op.equals(item.getText()) || op.equals(item.getActionCommand())) {
                    return item;
                }
            }
            // Fallback: Operation im Menütext enthalten (z. B. "Addieren (+)")
            for (JMenuItem item : allItems) {
                if (item.getText() != null && item.getText().contains(op)) {
                    return item;
                }
            }
            return null;
        });
    }

    // -------------------------------------------------------------------------
    // 1. Grundeigenschaften & verfügbare Operationen
    // -------------------------------------------------------------------------
    @Test
    public void test11Title() throws Exception {
        assertEquals("MiniCalc", getOnEdt(() -> gui.getTitle()));
    }

    @Test
    public void test12AllOperationsAvailableInComboBox() throws Exception {
        List<String> items = getOnEdt(() -> {
            List<String> list = new ArrayList<>();
            for (int i = 0; i < gui.cbOperation.getItemCount(); i++) {
                list.add(gui.cbOperation.getItemAt(i));
            }
            return list;
        });

        for (String op : EXPECTED_OPERATIONS) {
            assertTrue("Operation fehlt in ComboBox: " + op, items.contains(op));
        }
    }

    // -------------------------------------------------------------------------
    // 2. Rechenoperationen: +, -, *, /, 1/x, x<->y
    // -------------------------------------------------------------------------
    @Test
    public void test21OperationPlus() throws Exception {
        calc("1", "+", "2");
        assertEquals(3.0, getResultAsDouble(), DELTA);

        calc("1,2", "+", "3,4"); // Komma als Dezimaltrenner
        assertEquals(4.6, getResultAsDouble(), DELTA);
    }

    @Test
    public void test22OperationMinus() throws Exception {
        calc("1", "-", "2");
        assertEquals(-1.0, getResultAsDouble(), DELTA);

        calc("1.2", "-", "3.4");
        assertEquals(-2.2, getResultAsDouble(), DELTA);
    }

    @Test
    public void test23OperationMultiply() throws Exception {
        calc("3", "*", "4");
        assertEquals(12.0, getResultAsDouble(), DELTA);

        calc("-2.5", "*", "4");
        assertEquals(-10.0, getResultAsDouble(), DELTA);
    }

    @Test
    public void test24OperationDivide() throws Exception {
        calc("10", "/", "4");
        assertEquals(2.5, getResultAsDouble(), DELTA);

        calc("1", "/", "0");
        assertTrue("Division durch 0 sollte Infinity liefern",
                Double.isInfinite(getResultAsDouble()));
    }

    @Test
    public void test25OperationReciprocal() throws Exception {
        calc("4", "1/x", "99");
        assertEquals(0.25, getResultAsDouble(), DELTA);

        calc("-2", "1/x", "0");
        assertEquals(-0.5, getResultAsDouble(), DELTA);
    }

    @Test
    public void test26OperationSwap() throws Exception {
        calc("12.5", "x<->y", "34.5");

        double arg1After = Double.parseDouble(
                getOnEdt(() -> gui.tfArg1.getText()).trim().replace(',', '.'));
        double arg2After = Double.parseDouble(
                getOnEdt(() -> gui.tfArg2.getText()).trim().replace(',', '.'));

        assertEquals("Erstes Feld muss ehemaligen Wert des zweiten Feldes enthalten",
                34.5, arg1After, DELTA);
        assertEquals("Zweites Feld muss ehemaligen Wert des ersten Feldes enthalten",
                12.5, arg2After, DELTA);
    }

    // -------------------------------------------------------------------------
    // 3. Accelerators für alle Operationen
    // -------------------------------------------------------------------------
    @Test
    public void test31AllOperationsHaveAccelerators() throws Exception {
        assertNotNull("Für Accelerators muss eine JMenuBar vorhanden sein",
                getOnEdt(() -> gui.getJMenuBar()));

        for (String op : EXPECTED_OPERATIONS) {
            JMenuItem item = findMenuItemForOperation(op);
            assertNotNull("Menüeintrag für Operation '" + op + "' nicht gefunden",
                    item);
            KeyStroke accelerator = getOnEdt(item::getAccelerator);
            assertNotNull("Kein Accelerator für Operation '" + op + "' definiert",
                    accelerator);
        }
    }

    @Test
    public void test32AcceleratorsExecuteOperations() throws Exception {
        verifyAcceleratorCalc("+", "6", "3", 9.0);
        verifyAcceleratorCalc("-", "6", "3", 3.0);
        verifyAcceleratorCalc("*", "6", "3", 18.0);
        verifyAcceleratorCalc("/", "6", "3", 2.0);
        verifyAcceleratorCalc("1/x", "4", "3", 0.25);

        // Accelerator für x<->y
        JMenuItem swapItem = findMenuItemForOperation("x<->y");
        assertNotNull("Menüeintrag für 'x<->y' nicht gefunden", swapItem);
        KeyStroke swapKs = getOnEdt(swapItem::getAccelerator);
        assertNotNull("Kein Accelerator für 'x<->y' definiert", swapKs);

        onEdt(() -> {
            gui.tfArg1.setText("11");
            gui.tfArg2.setText("22");
            gui.tfArg1.requestFocusInWindow();
        });
        pause();

        pressKeyStroke(swapKs);

        double arg1After = Double.parseDouble(
                getOnEdt(() -> gui.tfArg1.getText()).trim().replace(',', '.'));
        double arg2After = Double.parseDouble(
                getOnEdt(() -> gui.tfArg2.getText()).trim().replace(',', '.'));
        assertEquals("Accelerator x<->y hat tfArg1 nicht getauscht",
                22.0, arg1After, DELTA);
        assertEquals("Accelerator x<->y hat tfArg2 nicht getauscht",
                11.0, arg2After, DELTA);
    }

    private void verifyAcceleratorCalc(String op, String arg1, String arg2,
            double expected) throws Exception {
        JMenuItem item = findMenuItemForOperation(op);
        assertNotNull("Menüeintrag für '" + op + "' nicht gefunden", item);
        KeyStroke ks = getOnEdt(item::getAccelerator);
        assertNotNull("Kein Accelerator für '" + op + "' definiert", ks);

        onEdt(() -> {
            gui.tfArg1.setText(arg1);
            gui.tfArg2.setText(arg2);
            gui.tfResult.setText("");
            gui.tfArg1.requestFocusInWindow();
        });
        pause();

        pressKeyStroke(ks);
        assertEquals("Accelerator für '" + op + "' lieferte falsches Ergebnis",
                expected, getResultAsDouble(), DELTA);
    }

    // -------------------------------------------------------------------------
    // 4. Fokus-Reihenfolge & Enter-Übernahme aus Ergebnisfeld
    // -------------------------------------------------------------------------
    @Test
    public void test41FocusFromArg1ToArg2Enter() throws Exception {
        onEdt(() -> {
            gui.tfArg1.setText("5");
            gui.tfArg1.requestFocusInWindow();
        });
        pause();
        assertTrue("Vorbedingung: tfArg1 muss Fokus haben",
                getOnEdt(() -> gui.tfArg1.isFocusOwner()));

        pressKey(KeyEvent.VK_ENTER);

        assertTrue("Nach Enter in tfArg1 muss der Fokus auf tfArg2 liegen",
                getOnEdt(() -> gui.tfArg2.isFocusOwner()));
    }

    @Test
    public void test42FocusFromArg2ToComboBoxOnEnter() throws Exception {
        onEdt(() -> {
            gui.tfArg2.setText("7");
            gui.tfArg2.requestFocusInWindow();
        });
        pause();
        assertTrue("Vorbedingung: tfArg2 muss Fokus haben",
                getOnEdt(() -> gui.tfArg2.isFocusOwner()));

        pressKey(KeyEvent.VK_ENTER);

        assertTrue("Nach Enter in tfArg2 muss der Fokus auf cbOperation liegen",
                getOnEdt(() -> gui.cbOperation.isFocusOwner()));
    }

    @Test
    public void test43FocusFromComboBoxToButtonOnSelection() throws Exception {
        onEdt(() -> {
            gui.cbOperation.requestFocusInWindow();
            gui.cbOperation.setSelectedItem("-");
        });
        pause();

        assertTrue("Nach Auswahl in cbOperation muss der Fokus auf buCalc liegen",
                getOnEdt(() -> gui.buCalc.isFocusOwner()));
    }

    @Test
    public void test44FocusFromButtonToResultOnClick() throws Exception {
        calc("1", "+", "2");

        assertTrue("Nach Betätigung von buCalc muss der Fokus auf tfResult liegen",
                getOnEdt(() -> gui.tfResult.isFocusOwner()));
    }

    @Test
    public void test45EnterInResultTransfersValueToArg1() throws Exception {
        calc("2.5", "+", "3.5"); // Ergebnis: 6.0, Fokus liegt auf tfResult
        assertTrue("Vorbedingung: tfResult muss Fokus haben",
                getOnEdt(() -> gui.tfResult.isFocusOwner()));

        pressKey(KeyEvent.VK_ENTER);

        double arg1Value = Double.parseDouble(
                getOnEdt(() -> gui.tfArg1.getText()).trim().replace(',', '.'));
        assertEquals("Enter in tfResult muss Ergebnis in tfArg1 übertragen",
                6.0, arg1Value, DELTA);
    }

    @Test
    public void test46CompleteFocusAndCalculationWorkflow() throws Exception {
        // 1. Eingabe in tfArg1 + Enter -> Fokus auf tfArg2
        onEdt(() -> {
            gui.tfArg1.setText("10");
            gui.tfArg1.requestFocusInWindow();
        });
        pause();
        pressKey(KeyEvent.VK_ENTER);
        assertTrue("Schritt 1: Fokus sollte auf tfArg2 liegen",
                getOnEdt(() -> gui.tfArg2.isFocusOwner()));

        // 2. Eingabe in tfArg2 + Enter -> Fokus auf cbOperation
        onEdt(() -> gui.tfArg2.setText("4"));
        pause();
        pressKey(KeyEvent.VK_ENTER);
        assertTrue("Schritt 2: Fokus sollte auf cbOperation liegen",
                getOnEdt(() -> gui.cbOperation.isFocusOwner()));

        // 3. Auswahl in cbOperation -> Fokus auf buCalc
        onEdt(() -> gui.cbOperation.setSelectedItem("*"));
        pause();
        assertTrue("Schritt 3: Fokus sollte auf buCalc liegen",
                getOnEdt(() -> gui.buCalc.isFocusOwner()));

        // 4. Button betätigen -> Ergebnis 40.0 & Fokus auf tfResult
        onEdt(() -> gui.buCalc.doClick());
        pause();
        assertEquals(40.0, getResultAsDouble(), DELTA);
        assertTrue("Schritt 4: Fokus sollte auf tfResult liegen",
                getOnEdt(() -> gui.tfResult.isFocusOwner()));

        // 5. Enter in tfResult -> Ergebnis 40.0 wird in tfArg1 übertragen
        pressKey(KeyEvent.VK_ENTER);
        double arg1Value = Double.parseDouble(
                getOnEdt(() -> gui.tfArg1.getText()).trim().replace(',', '.'));
        assertEquals("Schritt 5: Ergebnis sollte in tfArg1 stehen",
                40.0, arg1Value, DELTA);
    }
}