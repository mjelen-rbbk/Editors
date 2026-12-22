package evp;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Vector;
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
        setTitle("Produktverwaltung (c) 2026 mjelen rbbk, ITO11");

        anmeldung.setLayout(new java.awt.GridLayout(2, 1));

        urlZeile.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        cbURL.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "jdbc:hsqldb:hsql://localhost/", "jdbc:hsqldb:hsql://127.0.0.1/" }));
        cbURL.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbURLActionPerformed(evt);
            }
        });
        urlZeile.add(cbURL);

        tfURL.setColumns(26);
        tfURL.setText("jdbc:hsqldb:hsql://localhost/");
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
        tfUser.setText("SA");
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

        jTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nr.", "Name", "Preis", "Umsatz"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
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
        produktauswahl.setVisible(false);
        
        var defaultTableModel = new DefaultTableModel(new String[]{"Nr.", "Name", "Preis", "Umsatz"}, 0);
        jTable.setModel(defaultTableModel);
    }

    private void urlAuswaehlen() {
        // TODO Aufgabe 1: Ausgewählte URL in das Textfeld übernehmen.
        tfURL.setText(cbURL.getItemAt(cbURL.getSelectedIndex()));
    }

    private void urlSpeichern() {
        // TODO Aufgabe 1: Eingegebene URL in die Auswahlliste aufnehmen.
        cbURL.addItem(tfURL.getText());
    }

    private void anmelden() {
        // TODO Aufgaben 2 und 3: JDBC-Anmeldung, Fehlerbehandlung und Datenanzeige.
        
        try {
            db = new DataBase(tfURL.getText(), tfUser.getText(), pfPasswort.getText());
            taMeldungen.setText("");
            produktauswahl.setVisible(true);
            
            ladeDatenAusDB();
            
            zeileSelektieren(0);
        } catch (SQLException e) {
            taMeldungen.setText("Falsche Anmeldedaten");
            produktauswahl.setVisible(false);
            
            var defaultTableModel = new DefaultTableModel(new String[]{"Nr.", "Name", "Preis", "Umsatz"}, 0);
            jTable.setModel(defaultTableModel);
        }
    }
    
    private void ladeDatenAusDB() {
        
        try (var con = db.getConnection()) {
            var ps = con.prepareStatement("SELECT * FROM Product");
            var rs = ps.executeQuery();
            
            var defaultTableModel = new DefaultTableModel(new String[]{"Nr.", "Name", "Preis", "Umsatz"}, 0);
            
            while (rs.next()) {
                var row = new Vector<String>();

                for (int i = 1; i < 4; i++) {
                    String cellData = rs.getString(i);

                    row.add(cellData);
                }

                defaultTableModel.addRow(row);
            }
            
            jTable.setModel(ladeUndBerechneUmsaetze(defaultTableModel));
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    private DefaultTableModel ladeUndBerechneUmsaetze(DefaultTableModel tableModel) {
        var productReveneueMap = new HashMap<String, Double>();
        
        try (var con = db.getConnection()) {
            var ps = con.prepareStatement("SELECT * FROM Item");
            var rs = ps.executeQuery();

            while (rs.next()) {
                String product = rs.getString("PRODUCTID");
                int quantity = rs.getInt("QUANTITY");
                double cost = rs.getDouble("COST");
                
                double reveneue = quantity * cost;
                
                double oldReveneue = productReveneueMap.getOrDefault(product, 0d);
                productReveneueMap.put(product, oldReveneue + reveneue);
            }
            
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String product = (String) tableModel.getValueAt(i, 0);
            double reveneue = productReveneueMap.getOrDefault(product, 0d);
            
            tableModel.setValueAt(reveneue, i, 3);
        }
        
        return tableModel;
    }
    
    private void zeileSelektieren(int row) {
        jTable.changeSelection(row, 0, false, false);
        for (int i = 0; i <= 3; i++) {
            var cellData = String.valueOf(jTable.getModel().getValueAt(row, i));
            switch (i) {
                case 0 -> ffNr.setText(cellData);
                case 1 -> tfName.setText(cellData);
                case 2 -> ffPreis.setText(cellData);
                case 3 -> tfUmsatz.setText(cellData);
                default -> throw new RuntimeException("Not implemented yet!");
            }
        }
    }

    private void navigieren(int richtung) {
        // TODO Aufgabe 4: Zum benachbarten Produkt wechseln.
        int currentlySelectedRow = jTable.getSelectedRow();
        int newlySelectedRow = currentlySelectedRow + richtung;
        if (newlySelectedRow < 0) {
            newlySelectedRow = 0;
        } else if (newlySelectedRow > jTable.getRowCount() - 1) {
            newlySelectedRow = jTable.getRowCount() - 1;
        }
        
        zeileSelektieren(newlySelectedRow);
    }

    private void nummerSuchen() {
        // TODO Aufgabe 4: Die eingegebene Nummer nach Enter auswerten.
        var searchProduct = ffNr.getText();
        for (int i = 0; i < jTable.getRowCount(); i ++) {
            if (jTable.getValueAt(i, 0).equals(searchProduct)) {
                zeileSelektieren(i);
                taMeldungen.setText("");
                return;
            }
        }
        
        zeileSelektieren(0);
        taMeldungen.setText("Ungültige Produktnummer!");
    }

    private void preisAendern() {
        // TODO Aufgabe 5: Den Preis des gewählten Produkts ändern.
        var selectedProduct = ffNr.getText();
        var enteredPrice = Double.parseDouble(ffPreis.getText().replace(',', '.'));
        
        try (var con = db.getConnection()) {
            var ps = con.prepareStatement("UPDATE Product SET Price = ? WHERE ID = ?");
            ps.setDouble(1, enteredPrice);
            ps.setString(2, selectedProduct);
            
            ps.execute();
            ladeDatenAusDB();
            ffNr.setText(selectedProduct);
            nummerSuchen();
            
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    private void produktEinfuegen() {
        // TODO Aufgabe 5: Ein Produkt mit den eingegebenen Felddaten anlegen.
        var product = ffNr.getText();
        var name = tfName.getText();
        var price = Double.parseDouble(ffPreis.getText().replace(',', '.'));
        
        try (var con = db.getConnection()) {
            var ps = con.prepareStatement("INSERT INTO Product VALUES(?,?,?)");
            ps.setString(1, product);
            ps.setString(2, name);
            ps.setDouble(3, price);
            
            ps.execute();
            ladeDatenAusDB();
            ffNr.setText(product);
            nummerSuchen();
            
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    private void produktLoeschen() {
        // TODO Aufgabe 5: Das gewählte Produkt löschen.
        var product = ffNr.getText();
        
        try (var con = db.getConnection()) {
            var ps = con.prepareStatement("DELETE FROM Product WHERE ID = ?");
            ps.setString(1, product);
            
            ps.execute();
            ladeDatenAusDB();
            
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    private DataBase db;
    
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
