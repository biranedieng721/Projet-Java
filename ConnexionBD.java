package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/projet_cultures";
    private static final String UTILISATEUR = "root";       // à adapter
    private static final String MOT_DE_PASSE = "motdepasse"; // à adapter

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
