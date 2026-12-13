package org.example.intermediate;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {

    static String url = "jdbc:mysql://localhost:3306/java";
    static String user = System.getenv("DB_USER");
    static String password = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url,user,password);//static lo static variables access directly
    }

}
