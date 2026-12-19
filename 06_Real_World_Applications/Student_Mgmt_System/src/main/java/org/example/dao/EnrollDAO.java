package org.example.dao;

import org.example.model.Student;

import java.sql.*;

public class EnrollDAO {

  public int enrollStudent(Connection conn,int Student_id,String course) throws SQLException {

      String sql="INSERT INTO enrollments (student_id,course) VALUES (?,?)";

      try(PreparedStatement ps=conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){

          ps.setInt(1,Student_id);
          ps.setString(2,course);

          int rowsAffected=ps.executeUpdate();
          if(rowsAffected==0){
              throw new SQLException("Failed in enrolling Student");
          }

          try(ResultSet rs = ps.getGeneratedKeys()){

              if(rs.next()){
                  return rs.getInt(1);
              }

              throw new SQLDataException("Failed to retrive the Generated Ids");

          }

      }

  }



}
