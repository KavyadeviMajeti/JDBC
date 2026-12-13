package org.example;

import java.sql.*;

public class Db_Metadata {


    public void info() {

        String url="jdbc:mysql://localhost:3306/java";
        String user=System.getenv("DB_USER");
        String password=System.getenv("DB_PASSWORD");


        //Ctrl+B on Connection navigates to its declearation in it if it implements Closeable and AutoClosable
        // then resource can be automatically closed by try with resource

        try(Connection conn= DriverManager.getConnection(url,user,password);
        ) {

            System.out.println("Connection Established Successfully");
            DatabaseMetaData metaData= conn.getMetaData();
            System.out.println("Metadata :"+metaData);
            System.out.println();



            System.out.println("---1. DATABASE INFORMATION METHODS---");
            System.out.println("Database Product name:"+ metaData.getDatabaseProductName());
            System.out.println("Database Product version"+metaData.getDatabaseProductVersion());
            System.out.println("Database Major version"+metaData.getDatabaseMajorVersion());
            System.out.println("Database Minor version"+metaData.getDatabaseMinorVersion());
            System.out.println();


            System.out.println("---2. DRIVER INFORMATION METHODS");
            System.out.println("Database Driver name :"+ metaData.getDriverName());
            System.out.println("Database Driver version :"+ metaData.getDriverVersion());
            System.out.println("Database Driver major version :"+ metaData.getDriverMajorVersion());
            System.out.println("Database Driver minor version :"+ metaData.getDriverMinorVersion());
            System.out.println();

            System.out.println("---3. TABLES INFORMATION----");

            //https://docs.oracle.com/javase/8/docs/api/java/sql/DatabaseMetaData.html#getTableTypes-- =>search for the getTables method using ctrl+F(find the return type ,parmas)

            String types[]=new String[]{"TABLE"};//TABLE is the object type that we want to retrive form the database
            ResultSet resultset1= metaData.getTables("java",null,"%",types);
            System.out.println("ResultSet1 : "+ resultset1);

            System.out.println("Table Names present in the database are :");
            while(resultset1.next()){
                String tablename=resultset1.getString("TABLE_NAME");
                System.out.println(tablename);
            }
            System.out.println();



            System.out.println("---4. DATABASE CAPABILITIES---");
            System.out.println();
            System.out.println("Database supports Transcations :"+ metaData.supportsTransactions());
            System.out.println("Database supports Batch Updates :"+metaData.supportsBatchUpdates());
            System.out.println("Database supports Outer Joins: "+metaData.supportsOuterJoins());
            System.out.println("Database supports Save points: "+metaData.supportsSavepoints());
            System.out.println("Database supports Stored Procedures: "+metaData.supportsStoredProcedures());
            System.out.println();


            System.out.println("---5. COLUMNS INFORMATION OF THE PARTICULAR TABLE(ie Student here)---");
            System.out.println();

            //DatabaseMetada api ->ctrl+f->getColumns()->click on that method it will navigate to its more detailed explanation of that method
            //link is: https://docs.oracle.com/javase/8/docs/api/java/sql/DatabaseMetaData.html#getColumns-java.lang.String-java.lang.String-java.lang.String-java.lang.String-
            //it contains getColumns() method's resultSet contains which columns ,columns type ,type of info stored in each column

            ResultSet resultSet2=metaData.getColumns("java",null,"Student","%");
            System.out.println("Resultset2 :"+resultSet2);
            while(resultSet2.next()) {
                System.out.println(
                        resultSet2.getString("COLUMN_NAME") + " - " +
                                resultSet2.getString("TYPE_NAME") + " - " +
                                resultSet2.getInt("DATA_TYPE") + " - " +
                                resultSet2.getInt("NULLABLE") + " - " +
                                resultSet2.getString("IS_AUTOINCREMENT")
                );
            }




            System.out.println("---6. PRIMARY KEY COLUMNS INFORMATION ---");
            System.out.println();

            ResultSet resultSet3 = metaData.getPrimaryKeys("java", null, "Student");
            while(resultSet3.next()){
                System.out.println(resultSet3.getString("COLUMN_NAME"));
            }




        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }


    }
}
