package org.example.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {

    static String url="jdbc:mysql://localhost:3306/mydb";
    static String user=System.getenv("DB_USER");
    static String password=System.getenv("DB_PASSWORD");

    // WITH HIKARI CP(Connection pool)
    private static final HikariDataSource dataSource;

    static{
        HikariConfig config=new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        dataSource=new HikariDataSource(config);
    }


    //NOTE: Methods are declared as STATIC so we can call them using ClassName instead of creating object

    public static Connection getConnection() throws SQLException {

        // WITHOUT HIKARICP
        //return DriverManager.getConnection(url,user,password);

        //WITH HIKARICP
        return dataSource.getConnection();

    }

    public static HikariPoolMXBean getPoolStats() {
        return dataSource.getHikariPoolMXBean();
    }

    //con.close() return the connection to connnection pool
    //closes the datasource(connection pool) before exiting application
    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

}
