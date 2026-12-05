package com.parkcontrol.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Modifica estos datos según la configuración de PostgreSQL de tu computador.
    private static final String URL = "jdbc:postgresql://localhost:5432/parkcontrol";
    private static final String USER = "postgres";
    private static final String PASSWORD = "TU_CLAVE_POSTGRES";

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
