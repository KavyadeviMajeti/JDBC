package org.example;

import com.mysql.cj.jdbc.Driver;
import com.mysql.cj.xdevapi.Type;

import java.sql.*;
import java.util.Enumeration;

public class Methods {

    String url = "jdbc:mysql://localhost:3306/java";
    String user = System.getenv("DB_USER");
    String password = System.getenv("DB_PASSWORD");

    Connection conn = null;

    //1. DriverManage Class Methods
    public void driverManagerMethods() {

        try {
            Driver driver = new com.mysql.cj.jdbc.Driver();
            DriverManager.registerDriver(driver);
            System.out.println("Driver Registered");

        } catch (SQLException e) {
            System.out.println("Error in Registering driver manager");
        }

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("SucessFully connected to the database");

            //1. getConnection() ->establish the connection with suitable driver and return connection object

            //2.registerDriver()->reigsters the driver class provided by the particular database driverwith driver Manger
            //so from now that driver is responsible for handling the jdbc requests

            //3.getDriver()->retuns the sauitable driver for the url
            //getClass()	Returns runtime class information
            //getName()	Returns fully qualified class name
            java.sql.Driver driver = DriverManager.getDriver(url);
            System.out.println(driver);//printing object tostring work and give the name +hashcode
            System.out.println(driver.getClass());
            System.out.println("Driver Name :" + driver.getClass().getName());


            //4.deregisterDriver()->remove the registerd driver
            DriverManager.deregisterDriver(driver);
            System.out.println("Driver DeRegistered ");


            //5.getDrivers()=>Returns an Enumeration of the JDBC drivers currently registered and visible to the calling code.
            Enumeration<java.sql.Driver> drivers = DriverManager.getDrivers();

            while (drivers.hasMoreElements()) {
                java.sql.Driver d = drivers.nextElement();
                System.out.println(d.getClass().getName());
            }


        } catch (SQLException e) {
            System.out.println("Error in connecting to database(in connection Methdos) ");
            e.printStackTrace();
        }
    }


    //2. Conection Interface Methods
    public void connectionMethods() {

        System.out.println("------2. Conection Interface Methods--------");

        try {
            conn = DriverManager.getConnection(url, user, password);
            System.out.println("SucessFully connected to the database");

            //1. createStatement()->creates a statement for exeuting the query in java application in database
            Statement st = conn.createStatement();

            ResultSet count = st.executeQuery(
                    "SELECT COUNT(*) FROM Student"
            );

            if (count.next()) {
                System.out.println("Total Records: " + count.getInt(1));
            }

            ResultSet rs = st.executeQuery("SELECT * FROM Student");//Note: workbench query ni execute chesthe result els vastadho that is stroed in ResultSet

            while (rs.next()) {
                System.out.println(rs.getInt("id") + "- " + rs.getString("name") + " -" + rs.getString("email") + " -" + rs.getInt("marks"));
            }

            //2. PreparedStatement ->use placeholders,so we can set the values later,we can give Dynamic Values now
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Student WHERE id= ?");
            ps.setInt(1, 501);

            ResultSet rs1 = ps.executeQuery();
            while (rs1.next()) {
                System.out.println(rs1.getInt("id") + "- " + rs1.getString("name") + " -" + rs1.getString("email") + " -" + rs1.getInt("marks"));

            }


            //3. Autocommit
            System.out.println(conn.getAutoCommit());

            //4.checks the status of the autocommit
            System.out.println("AutoCommit Status :" + conn.getAutoCommit());

            conn.setAutoCommit(false);//disabling auto commit
            System.out.println("AutoCommit Status :" + conn.getAutoCommit());


            try {
                st.execute("UPDATE Student SET marks=marks-10 WHERE id=501");
                st.execute("UPDATE Student SET marks=marks+5 WHERE id=501");
                //4.Permanently commits all changes made during the current transaction.
                conn.commit();
                System.out.println("changes saved succesfully");
            } catch (SQLException e) {
                //5.rollback()->Reverses the changes made in the current uncommitted transaction.
                conn.rollback();
                System.out.println("Transaction Failed");
            }

            //5. conn.getMetaData ->returns DataBaseMetada disussed in 02_DatabaseMetadata


            //6.prepareCall()->creates CallabelStatement Object,usign this we can execute the Stored Procedure(Group of sql statements stored with a name)
            //instead of executing same queries multiple times we call this procedure and statements execute

            CallableStatement cs = conn.prepareCall("{call  GetStudentCount(?)}");
            cs.registerOutParameter(1, Types.INTEGER);
            cs.execute(); //output is stored in cs variable only,output is same as how we execute the stored procedure in workbench
            int total = cs.getInt(1);
            System.out.println("Total Students :" + total);

        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            e.printStackTrace();
        } finally {
            try {

                // close()->used to close the connection
                conn.close();
                // used to check whether the connection is close or nto
                System.out.println(conn.isClosed());

            } catch (SQLException e) {
                System.out.println("Error in clossing connection");
            }
        }
    }


    //3.Statement Interface Methods
    public void StatementMethods() {
        System.out.println("-----3. Statement Interface Methods-----");
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("SucessFully connected to the database");

            Statement st = conn.createStatement();
            //1. executeQuey() ->used to execute SELECT (ie read->DQL) commands , return type is  ResultSet
            //2. executeUpdate()->use for executing INSERT,DELETE,UPDATE,CREATE,DELETE(ie DML,DDL) commands ,return type is Int
            //3. execute() ->returns boolean, execute both DQL(return type resulset),DML (return type int), so excute returns true->DQL resultset ,fasle->DML int


            //4. .getUpdatedCount()->retuns the no of rows affected by most recent execut() method,and when result is updated count
            st.execute("UPDATE Student SET marks=100 WHERE id=501");
            int count = st.getUpdateCount();
            System.out.println("No of rows updated :" + count);


            //6.  .setMaxRows(int value ex: 5) ->so even the query result >5 rows but result set have only 5 rows ie it allows  ATMOST INT VALUE NO OF ROWS IN THE RESULTSET
            st.setMaxRows(5);

            //5. .getResultSet()->Retrieves the current ResultSet produced by the execution of a Statement.
            boolean result = st.execute("SELECT * FROM Student");
            if (result) {
                ResultSet rs = st.getResultSet();
                while (rs.next()) {
                    System.out.println(rs.getString("name"));
                }
            }

            //7.  .setQueryTimeout(sec)->driver wait to execture query only for specified sec,if resutl not prodcued withitng time then SQLTimeoutException occurs
            try {
                st.setQueryTimeout(5);
            } catch (SQLTimeoutException e) {
                System.out.println("Time exceed to execute query");
            }


            //8. getConneciton()->retrives the connection object associated with the statement
            Connection c = st.getConnection();
            System.out.println("conn==c :" + conn == c.toString());

            //9. close()->closes the statement
            st.close();
            //10. isClosed()->used to check whether statement is closed or not
            System.out.println("Statement Closed Status:" + st.isClosed());


        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            e.printStackTrace();
        }
    }


    //4. PreparedStatement Interface Methods
    public void preparedStatementMethods() {
        System.out.println("---4.Prepared Statement---");
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("SucessFully connected to the database");

            //1. execute()
            //2. executeQuery()
            //3. executeUpdate()
            //4. and all Statement Interface inherited methods also available
            //ie .close(),isClosed(),getResultSet(),getUpdateCount(),setMaxRows(),setQueryTimeout(),getConnection()


            //5. add Batch() -> adds current set of parameters to batch of sql operations
            PreparedStatement ps = conn.prepareStatement("INSERT INTO Student VALUES (?,?,?,?) ");

            ps.setInt(1, 502);
            ps.setString(2, "Jaswanth");
            ps.setString(3, "jas@gmail.com");
            ps.setInt(4, 50);

            ps.addBatch();

            ps.setInt(1, 505);
            ps.setString(2, "srinu");
            ps.setString(3, "srinu@gmail.com");
            ps.setInt(4, 57);

            ps.addBatch();

            int res[] = ps.executeBatch();
            System.out.println(res[0] + "--" + res[1]);


            //6. clearParameters()->clear the assigned parameter values
            PreparedStatement ps1 = conn.prepareStatement("SELECT * FROM Student WHERE id=?");
            ps1.setInt(1, 502);
            ps1.clearParameters();
            ps1.setInt(1, 501);
            ResultSet rs = ps1.executeQuery();
            while (rs.next()) {
                System.out.println(rs.getString("name"));
            }

            //7.clearBatch()->clears the batches which are not execute
            //Note: does not clears the batches which are execute
            //used before executeBatch()


        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            e.printStackTrace();
        }
    }

    //Note: while executing change the values,becux in databbase they fields are kept unqiue,if duplicates then error


    //5. CallableStatement ->used to execute stored procedures in a database
    public void callableStatementMethods() {

        System.out.println("---5. Callable Statement Methods---");

        try (Connection conn = DriverManager.getConnection(url, user, password);
        ) {
            System.out.println("SucessFully connected to the database");

            CallableStatement cs = conn.prepareCall("{CALL getStudName(?,?)}");
            cs.setInt(1, 501);
            cs.registerOutParameter(2, Types.VARCHAR);//Note": not Types.STRING
            cs.execute();
            String name = cs.getString(2);
            System.out.println("Student Name with id 501 is :" + name);

        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            e.printStackTrace();
        }
    }

    //6.ResultSet ->Interface that holds the Table obtained by executing sql query
    public void resultSetMethods() {

        System.out.println("---6.ResultSet---");

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("SucessFully connected to the database");

            String sql="SELECT * FROM Student";
            Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery(sql);
            while(rs.next()){
                System.out.println(rs.getString("name"));
            }
            System.out.println("default result type (forward only):"+rs.getType());
            //Default ga  resultSet is TYPE_FORWARD_ONLY so next(),previous(),first(),last(),absolute(n) ->wont wok
//            rs.previous();
//            System.out.println(rs.getString("name"));

            Statement st1=conn.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );
            ResultSet rs1=st1.executeQuery(sql);
            while(rs1.next()){
                System.out.println(rs1.getString("name"));
            }
            System.out.println(" result type :"+rs1.getType());

            System.out.print("Previous(last) Element:");
            rs1.previous();
            System.out.println(rs1.getString("name"));

            System.out.print("First Element:");
            rs1.first();
            System.out.println(rs1.getString("name"));

            System.out.print("Last Element:");
            rs1.last();
            System.out.println(rs1.getString("name"));

            if(rs1.absolute(2)){
                System.out.println("2nd Element is:"+rs1.getString("name"));
            }

            if(rs1.relative(1)){
                System.out.println("3rd element is:"+ rs1.getString("name") );
            }

            System.out.println("Get the row number :"+rs.getRow());


            rs1.moveToInsertRow();

            rs1.updateInt("id",104);
            rs1.updateString("name","gruha");
            rs1.updateString("email","gruha@gmail.com");
            rs1.updateInt("marks",56);
            rs1.insertRow();
            rs1.moveToCurrentRow();
            System.out.println("Successfully inserted new row");

            rs1.beforeFirst();
            while(rs1.next()){
                if(rs1.getInt("id")==104){
                    rs1.deleteRow();
                    System.out.println("Successfully deleted new row");

                }
            }

            //retuns the index of that particular column name
            int index=rs1.findColumn("name");
            System.out.println("Index of name columns is:"+index);

            //rs.getMetaData ->retuns the metada ,from it we can get more info ,see in next method


        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            e.printStackTrace();
        }
    }



    //7.ResultSetMetaData

    public void resultSetMetadataMethods(){
        System.out.println("----7.ResultSetMetadata----");
        try {
            Connection conn=DriverManager.getConnection(url,user,password);
            System.out.println("SucessFully connected to the database");

            Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery("SELECT * FROM Student");
            ResultSetMetaData rsmd=rs.getMetaData();

            int count=rsmd.getColumnCount();
            System.out.println("No of columns: "+count);

            System.out.println("Column name of 3rd column is:"+rsmd.getColumnName(3));

            // .getColumnType returns int ,that can be observer by ctrl+click the method we are navigate to its declareation
            //Types matches each datatype with Integer so we used it to match
            if(rsmd.getColumnType(3)==Types.INTEGER){
                System.out.println("Type of 3rd Column is Integer" );
            }

            //gives the type name in String
            System.out.println("Type of 3rd column is:"+rsmd.getColumnTypeName(3));


            // getColumnClassName
            System.out.println("Class name of 3rd columns"+ rsmd.getColumnClassName(3));

            System.out.println(rsmd.isNullable(2));//0->no nulls 1->nulls allowed 2->intlllj unknow column nullable

            System.out.println("does id column have auto inreeement or not:"+rsmd.isAutoIncrement(1));

            //marks Decimal(6,2) =>Decimal type column ki
            //6=precision ->rsmd.getPrecision(4) , 2=scale->rsmd.getScale(4)
            //preciison->no of digits to store before decimal
            //scale-> no of digits to store after decimal

            System.out.println("To get Column Size of a 2nd Column "+rsmd.getColumnDisplaySize(2));

            System.out.println("Table name :"+rsmd.getTableName(1));
            System.out.println("Catalog name :"+rsmd.getCatalogName(1));
            System.out.println("Schema name:"+rsmd.getSchemaName(1));
            System.out.println("Is Column read only:"+ rsmd.isReadOnly(1));
            System.out.println("Is Column writable:"+ rsmd.isWritable(1));
            System.out.println("Is Column definitely Writable:"+ rsmd.isDefinitelyWritable(1));
            System.out.println("Is Column Suppors Signed Values(+ve and -ve):"+ rsmd.isSigned(1));




        } catch (SQLException e) {
            System.out.println("Error in connecting to database");
            int errorCode = e.getErrorCode();
            System.out.println("Error code is"+errorCode);
        }
    }


}
