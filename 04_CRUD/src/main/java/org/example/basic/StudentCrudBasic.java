package org.example.basic;

//Need to store the details of the student
//so first create a Student table in database

import java.sql.*;

public class StudentCrudBasic {

        private String url = "jdbc:mysql://localhost:3306/java";
        private String user = System.getenv("DB_USER");
        private String password = System.getenv("DB_PASSWORD");


        //Note : ikkada we are hardcoding values,in database fields have unquie,so >! execute chesthe Duplicate error
        //so each time you want to execute change the values


        //createStudnte ->menas InsertStudent with execute
        public void createStudent() {

                String sql = "INSERT INTO Student"
                        + " VALUES(509,'vyshu','vyshu@gmail.com',56)";

                //Note: If you use double quotes around SQL text values, Java thinks the String has ended, resulting in compilation errors.
                //so java strings ="" sql query lo text value '', inside kuda "" pedhithe  java think string terminated there
                //string ->""  char ->'' in java so outside '' is not accepted

                try (Connection conn = DriverManager.getConnection(url, user, password);) {

                        Statement st = conn.createStatement();
                        int rowsAffected = st.executeUpdate(sql);
                        //inseting 1 student so 1 rowAffected so used rowsAffected==1
                        //1->1 row inserted ,0 ->No row inserted ,>1 many rows inserted
                        if (rowsAffected == 1) {
                                System.out.println("Succesfully inserted student");
                        } else {
                                System.out.println("Insertion Failed");
                        }

                } catch (SQLException e) {
                        System.out.println("Error occured in createStudeent()");
                        e.printStackTrace();

                }


        }

        public void updateStudent() {

                String sql = "UPDATE Student SET name='Vyshnavi'"
                        + " WHERE name='vyshu'";
                try (Connection conn = DriverManager.getConnection(url, user, password);
                ) {
                        Statement st = conn.createStatement();
                        int rowsAffected = st.executeUpdate(sql);
                        //becux there can we many people with name vyshu since name is not unique field
                        // therefore many updated rows are possible
                        if (rowsAffected != 0) {
                                System.out.println("Updated Successfully......");
                        } else {
                                System.out.println("No matched Values to update");
                        }

                } catch (SQLException e) {
                        System.out.println("Error in updating student ");
                        e.printStackTrace();

                }
        }

        public void deleteStudent() {
                String sql = "DELETE FROM Student WHERE id=509";

                try (Connection conn = DriverManager.getConnection(url, user, password);
                ) {
                        Statement st = conn.createStatement();
                        int rowsAffected = st.executeUpdate(sql);
                        //Since deletion based on id(unqiue) so atmost 1(<1) entry of that value will ve
                        // so if 1 row affected then deleted successfully else 0 row affected no such id to delete_
                        if (rowsAffected == 1) {
                                System.out.println("Deleted Successfully");
                        } else {
                                System.out.println("No such student with that id to delete");
                        }


                } catch (SQLException e) {
                        System.out.println("Error in deleting student ");
                        e.printStackTrace();

                }
        }

        //getStudent=>selectStudent ie Read Student
        public void getAllStudetns() {
                String sql = "SELECT * FROM Student";

                try (Connection conn = DriverManager.getConnection(url, user, password);
                ) {
                        System.out.println("List of all students");
                        Statement st = conn.createStatement();
                        ResultSet rs = st.executeQuery(sql);
                        while (rs.next()) {
                                System.out.println(rs.getInt(1) + "- " +
                                        rs.getString(2) + " - " +
                                        rs.getString(3) + " - " +
                                        rs.getString(4) + " - "
                                );
                        }
                } catch (SQLException e) {
                        System.out.println("Error in retriving  getAllStudents");
                        e.printStackTrace();

                }

        }

        public void getStudentById() {
                String sql = "SELECT * FROM Student" +
                        " WHERE id=501";

                try (Connection conn = DriverManager.getConnection(url, user, password);
                ) {
                        //inorder to apply last() method resultSet must be of type scroll insensitive instead of forwared only
                        Statement st = conn.createStatement(
                                ResultSet.TYPE_SCROLL_INSENSITIVE,
                                ResultSet.CONCUR_UPDATABLE);

                        ResultSet rs = st.executeQuery(sql);

                        rs.last();
                        int noofRows = rs.getRow();

                        if (noofRows == 1) {
                                System.out.print("Student details with the specified id is :");
                                System.out.println(rs.getInt(1) + "- " +
                                        rs.getString(2) + " - " +
                                        rs.getString(3) + " - " +
                                        rs.getString(4) + " - "
                                );
                        } else {
                                System.out.println("No Student with the specified id");
                        }


                } catch (SQLException e) {
                        System.out.println("Error in getstudentbyid ");
                        e.printStackTrace();

                }
        }


        //we did DDL,DML ->using excuteUpdate
        //DQL->using executeQuery

        //execute()->works with both DML,DQL =>returns type Boolean
        //if true -> return type is RESULT SET ie query is DQL
        //if false ->return type is INT ie query is DDL/DML

        //boolean result =st.execute(sql);

        //FOR DML:
        //if(!result){
        // System.out.println("Inserting/deleting/updating happend sucessufllu");
        //}

        //FOR DQL:
        //if result is true then obtained type is ResultSet
//        if(result){
//                while(rs.next()){
//                        sysout
//                }
//        }



}
