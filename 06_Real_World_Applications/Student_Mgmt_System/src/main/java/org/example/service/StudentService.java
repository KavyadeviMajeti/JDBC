package org.example.service;

import org.example.dao.EnrollDAO;
import org.example.dao.StudentDao;
import org.example.model.Student;
import org.example.util.DbConnection;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class StudentService {

    private final StudentDao studentDao;
    private final EnrollDAO enrollDAO;

    public StudentService() {

        this.studentDao = new StudentDao();
        this.enrollDAO=new EnrollDAO();
    }

    public int addStudent(Student s) throws  SQLException {

//        if(s==null){
//            throw new IllegalArgumentException("Student cannot not be null");
//        }
//
//        if(s.getName()==null ||s.getName().isBlank()){
//            throw new IllegalArgumentException("Name cannot not be Null or Blank");
//        }
//
//        if(s.getEmail()==null||s.getEmail().isBlank() || !s.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")){
//            throw new IllegalArgumentException("Email cannot be Null or Enter a valid email");
//        }
//
//        if(s.getAge()<=0){
//            throw new IllegalArgumentException("Age must be positive");
//        }
//
//        if(s.getCourse()==null||s.getCourse().isBlank()){
//            throw new IllegalArgumentException("Course cannot be null");
//        }

        validateStudent(s);

        return studentDao.addStudent(s);


    }

    public boolean updateStudent(Student s) throws SQLException {

//        if(s==null){
//            throw new IllegalArgumentException("Student cannot not be null");
//        }
//
//        if(s.getName()==null ||s.getName().isBlank()){
//            throw new IllegalArgumentException("Name cannot not be Null or Blank");
//        }
//
//        if (s.getEmail() == null || s.getEmail().isBlank()
//                || !s.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
//            throw new IllegalArgumentException("Enter a valid email");
//        }
//        if(s.getAge()<=0){
//            throw new IllegalArgumentException("Age must be positive");
//        }
//
//        if(s.getCourse()==null||s.getCourse().isBlank()){
//            throw new IllegalArgumentException("Course cannot be null");
//        }
//
        if(s.getId()<=0){
            throw new IllegalArgumentException("Id must be positive");
        }

        validateStudent(s);

        //Validating whether Student with given id is there or not before calling the dao update() method
        Optional<Student> existingStudent=studentDao.getStudentById(s.getId());

  //      if(existingStudent==null){
//            throw new IllegalArgumentException("Dao returned NULL");
//        }
        if(existingStudent.isEmpty()){
            throw new IllegalArgumentException("Student with given Id is not foudn");
        }
        return studentDao.updateStudent(s);


    }

    public boolean deleteStudent(int id) throws SQLException {

        if(id<=0){
            throw new IllegalArgumentException("Id must be positive");
        }

        //Validating whether Student with given id is there or not before calling the dao update() method

        Optional<Student> existingStudent=studentDao.getStudentById(id);

//        if(existingStudent==null){
//            throw new IllegalArgumentException("Dao returned NULL");
//        }

        if(existingStudent.isEmpty()){
            throw new IllegalArgumentException("Student with given Id is not found");
        }

        return studentDao.deleteStudent(id);
    }


    public Student getStudentById(int id) throws SQLException {

        if(id<=0){
            throw new IllegalArgumentException("Id must be positive");
        }
        Optional<Student> student= studentDao.getStudentById(id);

        if(student==null){
            throw new IllegalArgumentException("DAO returned NULL");
        }

//        if(student.isPresent()){
//            return student.get();
//        }
//        else{//ie student.isEmpty()
//            throw new NoSuchElementException("Student with the given id is not found");
//        }

        return student.orElseThrow(
                () -> new NoSuchElementException("Student with the given id is not found")
        );

    }

    public List<Student> getAllStudents() throws SQLException {

        List<Student> students=studentDao.getAllStudents();
        //studentDao.getAllStudents()->returns empty list but not null
        // so students==null ->WRONG  , students.isEmpty() -> CORRECT(checking whether empty list or not)
//        if(students.isEmpty()){
//            throw new IllegalArgumentException("No Students found");
//        }

        //returns studetns  main decide what to display
        return students;
    }


    // If validation succeeds → returns true.
    //  If validation fails → throws IllegalArgumentException.
    private void validateStudent(Student s){

        if(s==null){
            throw new IllegalArgumentException("Student cannot not be null");
        }

        if(s.getName()==null ||s.getName().isBlank()){
            throw new IllegalArgumentException("Name cannot not be Null or Blank");
        }

        if(s.getEmail()==null||s.getEmail().isBlank() || !s.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")){
            throw new IllegalArgumentException("Email cannot be Null or Enter a valid email");
        }

        if(s.getAge()<=0){
            throw new IllegalArgumentException("Age must be positive");
        }

        if(s.getCourse()==null||s.getCourse().isBlank()){
            throw new IllegalArgumentException("Course cannot be null");
        }


    }

    public int[] addStudentBatch(List<Student> students) throws SQLException {

        //Without this,if we directly iterate on Students then we will get NULL Poniter Exception
        if (students == null || students.isEmpty()) {
            throw new IllegalArgumentException("Student list cannot be null or empty");
        }

        //Note: For each Student we have to do VALIDATION (ie name,email,age,course)
        //so created a reusable method to validate Student
        // Your validateStudent() method has only two possible outcomes:
        //  1. Returns true when validation succeeds.
        // 2. Throws IllegalArgumentException when validation fails
        //NOTE : no need to write if(validateStuent(s)){continue} else{ throw xxx}
        //becuz  It never returns false.Therefore, the else block is unreachable.
        for(Student s:students){
            validateStudent(s);
        }

        //if all Students validation successful then call
        return studentDao.addStudentsBatch(students);

    }


    //TRANSACTION MANAGEMENT
    public int insertStudent(Connection conn, Student s) throws SQLException {

//        if(s==null){
//            throw new IllegalArgumentException("Student cannot not be null");
//        }
//
//        if(s.getName()==null ||s.getName().isBlank()){
//            throw new IllegalArgumentException("Name cannot not be Null or Blank");
//        }
//
//        if(s.getEmail()==null||s.getEmail().isBlank() || !s.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")){
//            throw new IllegalArgumentException("Email cannot be Null or Enter a valid email");
//        }
//
//        if(s.getAge()<=0){
//            throw new IllegalArgumentException("Age must be positive");
//        }
//
//        if(s.getCourse()==null||s.getCourse().isBlank()){
//            throw new IllegalArgumentException("Course cannot be null");
//        }

        validateStudent(s);
        return studentDao.insertStudent(conn,s);
    }

    public int enrollStudent(Connection conn, int student_id,String course) throws SQLException {

        if(student_id<=0){
            throw new IllegalArgumentException("Id must be positive");
        }

        if(course==null||course.isBlank()){
            throw new IllegalArgumentException("Course cannot be null");
        }

        return enrollDAO.enrollStudent(conn,student_id,course);
    }

    // since Transaction is Business logic we write it in Service
    // 1. Insert student using StudentDAO.
    // 2. Insert enrollment using EnrollmentDAO.
    //The Service layer coordinates both operations.
    public int[] insertAndEnrollStudent(Student s) throws SQLException {

        int studentId;
        int enrollId;

        //Validating the Student
        validateStudent(s);

        try(Connection conn= DbConnection.getConnection();
        ){

            //Start of Transaction
            conn.setAutoCommit(false);

            try{

               studentId=  studentDao.insertStudent(conn,s);
               enrollId=enrollDAO.enrollStudent(conn,studentId,s.getCourse());

              conn.commit();

              System.out.println("Student registered successfully!");

            }
            catch (SQLException | RuntimeException e){

                // Undo both operations if anything fails
                try {
                    conn.rollback();
                }
                catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }


        }
        //return generated ids
        return new int[]{studentId,enrollId};
    }

    public List<Student> getStudentsByPage(int pageNumber,int pageSize) throws SQLException {

        if(pageNumber<=0 ||pageSize <=0){
            throw new IllegalArgumentException("Invalid page details");
        }

        return studentDao.getStudentsByPage(pageNumber, pageSize);

    }


    public int totalNoOfPages(int pageSize) throws SQLException {

        if(pageSize<=0){
            throw new IllegalArgumentException("Invalid pagesize");
        }

        long totalStudents=studentDao.getTotalStudents();

        //4 types to calculate total no of pages(in notion)
        long totalNoOfPages=totalStudents/pageSize;

        //ex: 12%5 =>remainder=2 !=0 ie pageSize++
        if(totalStudents%pageSize!=0){
            totalNoOfPages++;
        }

        return Math.toIntExact(totalNoOfPages);

    }


    public List<Student> searchAndFilterUsingDynamicSql(String name,String course,int minAge,int maxAge) throws SQLException {

        if (minAge <= 0) {
            throw new IllegalArgumentException(
                    "Minimum age must be greater than zero"
            );
        }

        if ( maxAge <= 0) {
            throw new IllegalArgumentException(
                    "Maximum age must be greater than zero"
            );
        }

        if (minAge > maxAge) {
            throw new IllegalArgumentException(
                    "Minimum age cannot exceed maximum age"
            );
        }

        return studentDao.searchAndFilterUsingDynamicSql(
                name, course, minAge, maxAge
        );

    }


    public Optional<Student> getStudentByIdUsingCallableStatAndStoredProcedure(int id) throws SQLException {

        //MISTAKE : id<0 wrong id<=0
        if(id<=0){
            throw new IllegalArgumentException("Id must be greater than zero");
        }

        return studentDao.getStudentByIdUsingCallableStatAndStoredProcedure(id);

    }

    public int getStudentTotalCount() throws SQLException {
       return  studentDao.getStudentCount();

    }




}