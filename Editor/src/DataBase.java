/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import java.sql.*;

/**
 *
 * @author info
 */
public class DataBase implements AutoCloseable {

    public String driver = "org.hsqldb.jdbc.JDBCDriver";
    public String url = "jdbc:hsqldb:hsql://";
    public String user = "";
    public String passwd = "";

    private Connection con;
    private final String connectionUrl;

    public DataBase(String user, String passwd, String dbHost) {
        this.user = user;
        this.passwd = passwd;
        this.connectionUrl = url + dbHost;

        // Treiber laden wenn erforderlich
        try { // kann unter JDK 8 entfallen
            Class.forName(driver);
            con = DriverManager.getConnection(connectionUrl, this.user, passwd);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Fehler: " + e + " beim Verbindungsaufbau.");
        }
    }

    public Connection getConnection() {
        try {
            if (con == null || !con.isValid(0)) {
                con = DriverManager.getConnection(connectionUrl, user, passwd);
            }
        } catch (SQLException e) {
            System.err.println("Fehler: " + e + " beim Verbindungsaufbau.");
        }

        return con;
    }

    @Override
    public void close() {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("Fehler: " + e + " beim Schliessen der Verbindung.");
            } finally {
                con = null;
            }
        }
    }
}

