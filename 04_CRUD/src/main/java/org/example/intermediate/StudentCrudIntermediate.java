package org.example.intermediate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentCrudIntermediate {

    public void createStudent(int id,String name,String email,int marks){

        String sql = "INSERT INTO Student VALUES (?, ?, ?, ?)";

        try(Connection conn=DbConnection.getConnection();
            PreparedStatement ps =conn.prepareStatement(sql);//also implements autoclosable
        ){

            //WITHOUT STUDENT ENTITY:
//            ps.setInt(1,515);
//            ps.setString(2,"mouli");
//            ps.setString(3,"mouli@gmail.com");
//            ps.setInt(4,90);

            //WITH STUDENT ENTITY:
            Student s=new Student(id,name,email,marks);
            ps.setInt(1,s.getId());
            ps.setString(2,s.getName());
            ps.setString(3,s.getEmail());
            ps.setInt(4,s.getMarks());

            int rowsAffected=ps.executeUpdate();
            if(rowsAffected==1){
                System.out.println("Insertion of Student happened successfully");
            }
            else{
                System.out.println("Failed in inserting Student ");
            }

        } catch (SQLException e) {
            System.out.println("Errror in createStudnet()");
            e.printStackTrace();
        }
    }

    public void updateStudentById(int id,String name,String email,int marks){

        String sql="UPDATE Student SET name=?,email=?,marks=? WHERE id=? ";
        try( Connection conn= DbConnection.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql);
        ){
            //WITHOUT ENTITY:
//            ps.setString(1,"mouli");
//            ps.setInt(2,76)

            //WITH ENTITY:
            ps.setString(1,name);
            ps.setString(2,email);
            ps.setInt(3,marks);
            ps.setInt(4,id);

            int rowsAffteced=ps.executeUpdate();
            if(rowsAffteced==1){
                System.out.println("Student details updated successfully");
            }
            else{
                System.out.println("Updation Failed....(No matched student with the given id) ");
            }
        } catch (SQLException e) {
                System.out.println("Error in updateStudentById()");
                e.printStackTrace();
        }
    }

    public void deleteStudentById(int id){
        String sql="DELETE FROM Student WHERE id= ?";
        try(Connection conn=DbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);)
        {
            ps.setInt(1,id);
            int rowsAffected= ps.executeUpdate();
            if(rowsAffected==1){
                System.out.println("Deleted Student with id Succesfully");
            }
            else{
                System.out.println("Student not found with the given Id");
            }

        }
        catch (SQLException e){
            System.out.println("Error in deleteStudentById()");
            e.printStackTrace();
        }
    }

    public void getAllStudents(){

        System.out.println("ALL Students : ");
        String sql="SELECT * FROM Student ";
        try( Connection conn=DbConnection.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql);) {

            ResultSet rs=ps.executeQuery();
            while (rs.next()){
                Student s=new Student();

                s.setId(rs.getInt(1));
                s.setName(rs.getString(2));
                s.setEmail(rs.getString(3));
                s.setMarks(rs.getInt(4));

                System.out.println(s);//printing object internall execute toString() method so we ovveride the toString of that class a/c to what we want

            }



        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void getStudentById(int id){

        String sql="SELECT * FROM Student WHERE  id= ?";

        try(        Connection conn = DbConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);){

            ps.setInt(1,id);

            ResultSet rs=ps.executeQuery();
            while (rs.next()){
                Student s=new Student();
                s.setId(rs.getInt(1));
                s.setName(rs.getString(2));
                s.setEmail(rs.getString(3));
                s.setMarks(rs.getInt(4));

                System.out.print("Student details witht the given id :");
                System.out.println(s);
            }


        }
        catch (SQLException e){
            System.out.println("Error in getStudentById()");
            e.printStackTrace();
        }


    }


}
