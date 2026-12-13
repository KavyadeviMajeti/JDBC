package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database_Connection_Advanced {

    //CHANGES:

    //1. TRY WITH RESOURCE: Used to manage resources automatically.Closes multiple resources in reverse declaration order.
    //2. USING SYSTEM VARIABLES : so credentials are not exposed when pushed to github,other wise misuse of our credentials happen, we can modify them without changeing the code


    public void createDatabaseConneciton()  {

        String url="jdbc:mysql://localhost:3306/java";
        String db_username=System.getenv("DB_USER");
        String db_password=System.getenv("DB_PASSWORD");



        try(Connection connection= DriverManager.getConnection(url,db_username,db_password);
        ) {
            System.out.println("Connection established Successfully");

        } catch (SQLException e) {
            System.out.println("Error in establishing the connection between the java application and mysql database");
            e.printStackTrace();
        }

    }
}
