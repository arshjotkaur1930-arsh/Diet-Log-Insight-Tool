package com.dietlog;

import java.sql.Connection;
import com.dietlog.util.DBConnection;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection()) {

            if (connection != null) {
                System.out.println("MySQL Connection Successful!");
                System.out.println("Database: "
                        + connection.getCatalog());
            }

        } catch (Exception e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}