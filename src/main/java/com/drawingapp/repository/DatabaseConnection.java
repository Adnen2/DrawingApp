package com.drawingapp.repository;

import java.sql.*;

public class DatabaseConnection {

    private static final String URL  = "jdbc:mysql://localhost:3306/drawing_app" +
            "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&autoReconnect=true";
    private static final String USER = "root";
    private static final String PASS = "";

    // Retourne une NOUVELLE connexion à chaque appel
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL introuvable", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}