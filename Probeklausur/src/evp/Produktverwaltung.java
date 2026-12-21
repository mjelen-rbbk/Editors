package evp;

import javax.swing.table.DefaultTableModel;

public class Produktverwaltung extends javax.swing.JFrame {
    final DefaultTableModel modell = new DefaultTableModel() {
        @Override public boolean isCellEditable(int zeile, int spalte) { return false; }
    };

    public Produktverwaltung() {
        initComponents();
        jTable.setModel(modell);
        startwerteSetzen();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        anmeldung = new javax.swing.JPanel();
        urlZeile = new javax.swing.JPanel();
        cbURL = new javax.swing.JComboBox<>();
        tfURL = new javax.swing.JTextField();
        buURL = new javax.swing.JButton();
        loginZeile = new javax.swing.JPanel();
        lbltfUser = new javax.swing.JLabel();
        tfUser = new javax.swing.JTextField();
        lblpfPasswort = new javax.swing.JLabel();
        pfPasswort = new javax.swing.JPasswordField();
        buAnmelden = new javax.swing.JButton();
        tabScroll = new javax.swing.JScrollPane();
        jTable = new javax.swing.JTable();
        seite = new javax.swing.JPanel();
        produktauswahl = new javax.swing.JPanel();
        lblAuswahl = new javax.swing.JLabel();
        felder = new javax.swing.JPanel();
        lblffNr = new javax.swing.JLabel();
        ffNr = new javax.swing.JFormattedTextField();
        lbltfName = new javax.swing.JLabel();
        tfName = new javax.swing.JTextField();
        lblffPreis = new javax.swing.JLabel();
        ffPreis = new javax.swing.JFormattedTextField();
        lbltfUmsatz = new javax.swing.JLabel();
        tfUmsatz = new javax.swing.JTextField();
        tasten = new javax.swing.JPanel();
        buAuf = new javax.swing.JButton();
        buAb = new javax.swing.JButton();
        buAendern = new javax.swing.JButton();
        buNeu = new javax.swing.JButton();
        buLoeschen = new javax.swing.JButton();
        meldungen = new javax.swing.JPanel();
        lblMeldungen = new javax.swing.JLabel();
        meldScroll = new javax.swing.JScrollPane();
        taMeldungen = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        anmeldung.setLayout(new java.awt.GridLayout(2, 1));

        urlZeile.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        cbURL.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbURLActionPerformed(evt);
            }
        });
        urlZeile.add(cbURL);

        tfURL.setColumns(26);
        urlZeile.add(tfURL);

        buURL.setText("URL speichern");
        buURL.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buURLActionPerformed(evt);
            }
        });
        urlZeile.add(buURL);

        anmeldung.add(urlZeile);

        loginZeile.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lbltfUser.setText("Login");
        loginZeile.add(lbltfUser);

        tfUser.setColumns(8);
        loginZeile.add(tfUser);

        lblpfPasswort.setText("Passwort");
        loginZeile.add(lblpfPasswort);

        pfPasswort.setColumns(8);
        loginZeile.add(pfPasswort);

        buAnmelden.setText("Anmelden");
        buAnmelden.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buAnmeldenActionPerformed(evt);
            }
        });
        loginZeile.add(buAnmelden);

        anmeldung.add(loginZeile);

        getContentPane().add(anmeldung, java.awt.BorderLayout.NORTH);

        tabScroll.setViewportView(jTable);

        getContentPane().add(tabScroll, java.awt.BorderLayout.CENTER);

        seite.setLayout(new java.awt.BorderLayout());

        produktauswahl.setLayout(new java.awt.BorderLayout());

        lblAuswahl.setText("Produktauswahl");
        produktauswahl.add(lblAuswahl, java.awt.BorderLayout.NORTH);

        felder.setLayout(new java.awt.GridLayout(4, 2));

        lblffNr.setText("Nr.");
        felder.add(lblffNr);

        ffNr.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ffNrActionPerformed(evt);
            }
        });
        felder.add(ffNr);

        lbltfName.setText("Name");
        felder.add(lbltfName);
        felder.add(tfName);

        lblffPreis.setText("Preis");
        felder.add(lblffPreis);
        felder.add(ffPreis);

        lbltfUmsatz.setText("Umsatz");
        felder.add(lbltfUmsatz);

        tfUmsatz.setEditable(false);
        felder.add(tfUmsatz);

        produktauswahl.add(felder, java.awt.BorderLayout.CENTER);

        tasten.setLayout(new java.awt.GridLayout(2, 3));

        buAuf.setText("Auf");
        buAuf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buAufActionPerformed(evt);
            }
        });
        tasten.add(buAuf);

        buAb.setText("Ab");
        buAb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buAbActionPerformed(evt);
            }
        });
        tasten.add(buAb);

        buAendern.setText("Preis ändern");
        buAendern.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buAendernActionPerformed(evt);
            }
        });
        tasten.add(buAendern);

        buNeu.setText("Neu");
        buNeu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buNeuActionPerformed(evt);
            }
        });
        tasten.add(buNeu);

        buLoeschen.setText("Löschen");
        buLoeschen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buLoeschenActionPerformed(evt);
            }
        });
        tasten.add(buLoeschen);

        produktauswahl.add(tasten, java.awt.BorderLayout.SOUTH);

        seite.add(produktauswahl, java.awt.BorderLayout.NORTH);

        meldungen.setLayout(new java.awt.BorderLayout());

        lblMeldungen.setText("Meldungen");
        meldungen.add(lblMeldungen, java.awt.BorderLayout.NORTH);

        taMeldungen.setRows(5);
        taMeldungen.setColumns(25);
        taMeldungen.setEditable(false);
        meldScroll.setViewportView(taMeldungen);

        meldungen.add(meldScroll, java.awt.BorderLayout.CENTER);

        seite.add(meldungen, java.awt.BorderLayout.SOUTH);

        getContentPane().add(seite, java.awt.BorderLayout.EAST);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbURLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbURLActionPerformed
        urlAuswaehlen();
    }//GEN-LAST:event_cbURLActionPerformed

    private void buURLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buURLActionPerformed
        urlSpeichern();
    }//GEN-LAST:event_buURLActionPerformed

    private void buAnmeldenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buAnmeldenActionPerformed
        anmelden();
    }//GEN-LAST:event_buAnmeldenActionPerformed

    private void ffNrActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ffNrActionPerformed
        nummerSuchen();
    }//GEN-LAST:event_ffNrActionPerformed

    private void buAufActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buAufActionPerformed
        navigieren(-1);
    }//GEN-LAST:event_buAufActionPerformed

    private void buAbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buAbActionPerformed
        navigieren(1);
    }//GEN-LAST:event_buAbActionPerformed

    private void buAendernActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buAendernActionPerformed
        preisAendern();
    }//GEN-LAST:event_buAendernActionPerformed

    private void buNeuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buNeuActionPerformed
        produktEinfuegen();
    }//GEN-LAST:event_buNeuActionPerformed

    private void buLoeschenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buLoeschenActionPerformed
        produktLoeschen();
    }//GEN-LAST:event_buLoeschenActionPerformed

    private void startwerteSetzen() {
        // TODO Aufgaben 1 und 2: Titel, Standardverbindungen und Startzustand.
    }

    private void urlAuswaehlen() {
        // TODO Aufgabe 1: Ausgewählte URL in das Textfeld übernehmen.
    }

    private void urlSpeichern() {
        // TODO Aufgabe 1: Eingegebene URL in die Auswahlliste aufnehmen.
    }

    private void anmelden() {
        // TODO Aufgaben 2 und 3: JDBC-Anmeldung, Fehlerbehandlung und Datenanzeige.
    }

    private void navigieren(int richtung) {
        // TODO Aufgabe 4: Zum benachbarten Produkt wechseln.
    }

    private void nummerSuchen() {
        // TODO Aufgabe 4: Die eingegebene Nummer nach Enter auswerten.
    }

    private void preisAendern() {
        // TODO Aufgabe 5: Den Preis des gewählten Produkts ändern.
    }

    private void produktEinfuegen() {
        // TODO Aufgabe 5: Ein Produkt mit den eingegebenen Felddaten anlegen.
    }

    private void produktLoeschen() {
        // TODO Aufgabe 5: Das gewählte Produkt löschen.
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JPanel anmeldung;
    javax.swing.JButton buAb;
    javax.swing.JButton buAendern;
    javax.swing.JButton buAnmelden;
    javax.swing.JButton buAuf;
    javax.swing.JButton buLoeschen;
    javax.swing.JButton buNeu;
    javax.swing.JButton buURL;
    javax.swing.JComboBox<String> cbURL;
    javax.swing.JPanel felder;
    javax.swing.JFormattedTextField ffNr;
    javax.swing.JFormattedTextField ffPreis;
    javax.swing.JTable jTable;
    javax.swing.JLabel lblAuswahl;
    javax.swing.JLabel lblMeldungen;
    javax.swing.JLabel lblffNr;
    javax.swing.JLabel lblffPreis;
    javax.swing.JLabel lblpfPasswort;
    javax.swing.JLabel lbltfName;
    javax.swing.JLabel lbltfUmsatz;
    javax.swing.JLabel lbltfUser;
    javax.swing.JPanel loginZeile;
    javax.swing.JScrollPane meldScroll;
    javax.swing.JPanel meldungen;
    javax.swing.JPasswordField pfPasswort;
    javax.swing.JPanel produktauswahl;
    javax.swing.JPanel seite;
    javax.swing.JTextArea taMeldungen;
    javax.swing.JScrollPane tabScroll;
    javax.swing.JPanel tasten;
    javax.swing.JTextField tfName;
    javax.swing.JTextField tfURL;
    javax.swing.JTextField tfUmsatz;
    javax.swing.JTextField tfUser;
    javax.swing.JPanel urlZeile;
    // End of variables declaration//GEN-END:variables
}
