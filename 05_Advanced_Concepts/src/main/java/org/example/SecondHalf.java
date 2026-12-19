package org.example;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetFactory;
import javax.sql.rowset.RowSetProvider;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public class SecondHalf {

    //1. using PreparedStatement and preventing SQL injection

    //2. Bacth processing
    // if 1000 queries instead executing 1000 queries,each one time  -> 1000 time execute() is called
    //it collects all queries and perform execute at one           -> 1 time execute() is called

    //3. Transaction Mangemet ,ACID PROPERTIES , Problems of CONCURRENT transactions ,isolation levels notes is given in Notion

    //4,5,6,7 commit() ,rollback(),savepoint() ,autocommit(false)


    //8. JDBC Exception Handling (types of SQL exceptions are mentioned in notion)
    public void exceptionHandling(){

        String sql="SELECT * FROM employees";

        try(Connection conn=DbConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();) {

            ps.setQueryTimeout(5);
            System.out.println();

        }
        catch (SQLTimeoutException e){
            System.out.println("Time out to execute the sql query");
        }
        catch (SQLException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getErrorCode());
            System.out.println(e.getSQLState());
        }
    }


    //9. Try with Resource
    //Resources ->objects that match resources
    //Resources must be close else resource leakage happens
    //Inorder to close the resource again it may require expection handling using  try&catch or throws ,and also NULL CHECKING also
    //if we write resource in try ,then they are autoclosed
    //Inorder to be autoclosed that classes must implement autoclosable/closable
    //closing of resource happen in the reverse order of opening the resource
    // opening : con -> statement ->resultset
    //closing : resultset ->statement ->con

    //10. Connection Pool ->collection of REUSABLE CONNECTIONS to database
    //docs: https://blogs.oracle.com/developers/hikaricp-best-practices-for-oracle-database-and-spring-boot
    public void connectionPool(){
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/java");
        config.setUsername(System.getenv("DB_USER"));
        config.setPassword(System.getenv("DB_PASSWORD"));
        config.setMinimumIdle(1);
        config.setMaximumPoolSize(4);

        HikariDataSource datasource = new HikariDataSource(config);

        String sql="SELECT * FROM employees";
        try(Connection conn=datasource.getConnection();
           PreparedStatement ps= conn.prepareStatement(sql);
           ResultSet rs=ps.executeQuery();
        ){
            while(rs.next()){
                System.out.println("EmpName :"+rs.getString(2));
            }


        } catch (Exception e) {
            System.out.println("Error in connectionPool()");
            e.printStackTrace();
        }

    }


    //11. CachedRowSet
    //ResultSet ->holds the table obtained for executing query when we are connected to database ie Connection still open
    //RowSet ->stores the copy of resultset records(obtained by quering) and work even with disconnected with database ie connection closed
    //documentation link: https://docs.oracle.com/javase/tutorial/jdbc/basics/cachedrowset.html
    //just search for CachedRowSet documentaion ->gothrough oracle one

    public  void cachedRowSet() throws SQLException {

        String sql="SELECT * FROM employees";

        RowSetFactory factory = RowSetProvider.newFactory();
        CachedRowSet crs = factory.createCachedRowSet(); //crs stores cached row set

        try(Connection conn=DbConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery();
        ) {

            crs.populate(rs);

        } catch (Exception e) {
            System.out.println("Error in cachedRowset()");
            e.printStackTrace();
        }
        //here connection is close try wiht resource know,but still we can fetch the resultset rows from cached row set copy values
        while(crs.next()){
            System.out.println("EmpName : "+ crs.getString(2) +"\t"+"EmpExperiece: "+crs.getInt(3));
        }

    }






    //12. SCROLLABLE( we navigate to any of the row in resultset) ,CONCUR_UPDATABLE ->resultset can be updated
    public void scrollableUpdatableResultSet(int experience) {

        String sql = "SELECT * FROM employees";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql,
                     ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_UPDATABLE);
        ) {

            ResultSet rs = ps.executeQuery();

            //When rs.last() executes, it performs these operations:
            //1. Checks whether the ResultSet contains any rows.
            //2. If rows exist, moves the cursor directly to the last row.
            //3. Returns true if the cursor successfully moves to the last row.
            //4. If no rows exist, returns false.

            if (rs.last()) {
                System.out.println("Last Employee name :"+ rs.getString("name"));
            }

            rs.updateInt(3,experience);
            //used to update current row ,since current row is last row ,so last employee experinece is updated

            rs.updateRow();
            System.out.println("Successfully updated result set");

        } catch (Exception e) {
            System.out.println("Error in scrollavleupdatebleResulset() ");
            e.printStackTrace();
        }
    }


        //13. GeneratedKeys
    //AUTOINCREEMENT valla generate ayina data values retrive cheyyadaniki
    // PreparedStateemtn ps = conn.prepareStatemetnt(sql, Statemet.get

    public void GeneratedKeys(String empName,int experience){

        String sql = "INSERT INTO employees (name, experience) VALUES (?, ?)";

        try(Connection conn=DbConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            ps.setString(1,empName);
            ps.setInt(2,experience);

            int rowsAffected=ps.executeUpdate();
            if(rowsAffected>0){
                System.out.println("Successfully inserted employee");

                ResultSet rs=ps.getGeneratedKeys();
                while(rs.next()){
                    System.out.println("Generated Id :"+rs.getInt(1));
                }

            }


        } catch (Exception e) {
            System.out.println("Error in GeneratedKeys() method");
            e.printStackTrace();
        }
    }



    //14. BLOB, CLOB
    //path->creates path class object for given path
    //newInputStream(path)->read bytes  newOutputStream(path)->wirtebytes
    //reader -> for reading characres ,writer->for writing characters , StringReader->read data from String
    //IN DATABASE:
    // we use LONGBLOB for file_data ie image (BLOB becux image is binary data)
    // & LONGTEXT for file file_des ->since it is character
    //to get BLOB datain JDBC we use .getBinaryStream() , CLOB data in JDBC we use .getCharacterStream()
    //Note :intial ga image is at input.png ,and output.png file contains nothing ,after the cbLobRetriveFromDB then output.png gets the input.png image copied
    public void  cbLobInsertToDB(){
        String file_path="src/main/java/org/example/input.png";
        //relative Path a/c to wroking direction ie 5 /src/main/java/org/eample
        //only input.png isthe it finds like 5/input.png but it acuall
        String file_name="input.png";
        String file_desc="A Colurful image of a woman eye ";
        String sql="INSERT INTO document VALUES(?,?,?)";

        try(Connection conn=DbConnection.getConnection();
            InputStream inputStream=Files.newInputStream(Path.of(file_path));
            Reader r=new StringReader(file_desc);
            PreparedStatement ps=conn.prepareStatement(sql)
        ){

            ps.setString(1,file_name);
            ps.setCharacterStream(2,r);
            ps.setBinaryStream(3,inputStream);

            int rowsAffected=ps.executeUpdate();
            if(rowsAffected>0){
                System.out.println("Inserted in documents has benn succesfull");
            }
            else{
                System.out.println("Failed in inserting ");
            }

        }

        catch (Exception e) {
            System.out.println("Error in Inserting data into database ie cbLobInsetIntoDB");
            System.out.println(e.getMessage());
            e.printStackTrace();

        }

    }

    public void cbLobRetriveFromDB(){

        String sql="SELECT * FROM document";
        String input_file_path="src/main/java/org/example/input.png";
        String output_file_path="src/main/java/org/example/output.png";

        try(Connection conn= DbConnection.getConnection();
            PreparedStatement ps= conn.prepareStatement(sql);
            OutputStream outputStream=Files.newOutputStream(Path.of(output_file_path));
            InputStream inputStream=Files.newInputStream(Path.of(input_file_path));
        ){
            System.out.println("Documents present in document table are:");
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {

                System.out.println("File name :" + rs.getString("file_name") + "\t" +
                        "File desc:" + rs.getString("file_des") + "\t"

                );

                byte[] bytearr = new byte[1024];//1024 bytes=1KB
                int bytesRead;
                while ((bytesRead = inputStream.read(bytearr)) != -1) {
                    outputStream.write(bytearr, 0, bytesRead);
                }
                System.out.println("Image saved at: " + output_file_path);

            }


        } catch (Exception e) {

            System.out.println("Erron in retriving data form database ie cbLobRetriveFromDB()");
            System.out.println(e.getMessage());
            System.out.println();

        }

    }







}
