package com.example.pantallas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:1433/";
        String user = "AnelizCx";
        String password = "12345678";
        return DriverManager.getConnection(url, user, password);
    }

    public static Connection getConexion() {
            return null;
    }
}