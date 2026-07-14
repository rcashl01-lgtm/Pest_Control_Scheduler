package com.pestcontrol.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Information for database authentication
public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/pestcontroldb";
    private static final String USER = "root";
    private static final String PASSWORD = "YourPasswordHere";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}