package evp;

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

    public final String driver = "org.hsqldb.jdbc.JDBCDriver";
    public final String url;
    public final String usr;
    public final String passwd;

    private Connection con;

    public DataBase(String url, String user, String password) throws SQLException {
        this.url = url;
        this.usr = user;
        this.passwd = password;
        
        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, usr, passwd);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Fehler: " + e + " beim Verbindungsaufbau.");
            throw new SQLException("Error whilst connecting to database!", e);
        }
    }

    public Connection getConnection() throws SQLException {
        try {
            if (con == null || !con.isValid(0)) {
                con = DriverManager.getConnection(url, usr, passwd);
            }
        } catch (SQLException e) {
            System.err.println("Fehler: " + e + " beim Verbindungsaufbau.");
            throw new SQLException("Error whilst connecting to database!", e);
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

