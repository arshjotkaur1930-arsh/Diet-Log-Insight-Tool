
package com.dietlog.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/diet_log_db";

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    private DBConnection() {
        // Prevent object creation
    }

    public static Connection getConnection() throws SQLException {

        if (USER == null || PASSWORD == null) {
            throw new SQLException(
                "Database credentials are not configured."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
