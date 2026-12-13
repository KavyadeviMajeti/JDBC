package org.example;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database_Connection_Basic {


    public void createDatabaseConnection() {


        Connection con=null;//finally block kuda acess cheyyali kabatti wrote outside instead od in try block

        try{
           con= DriverManager.getConnection("jdbc:mysql://localhost:3306/java","root","Kavyadevi@502");
            System.out.println("Connection established Successfully");
        }
        catch (SQLException e){
            System.out.println("Error in establishing the connection between the java application and mysql database");
            e.printStackTrace();
        }
        finally {

            //close method also throws sql exception (we can see it by ctrl+click on mehtod we can see its method signature)
            //we can handle it by using try catch or throws

            try {
                con.close();
            }
            catch (SQLException e) {
                System.out.println("error in closing connection");
                e.printStackTrace();
            }

        }
    }
}
