package evp;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Start {
    private Start() {}

    public static void main(String[] args) {
        try {
            var server = Testdatenbank.starten();
            Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
            SwingUtilities.invokeLater(() -> {
                var fenster = new Produktverwaltung();
                fenster.setLocationByPlatform(true);
                fenster.setVisible(true);
            });
        } catch (Exception fehler) {
            fehler.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Die Übungsdatenbank konnte nicht starten.\n" + fehler.getMessage()
                    + "\nDetails stehen in der NetBeans-Ausgabe.",
                    "Startfehler", JOptionPane.ERROR_MESSAGE);
        }
    }
}
