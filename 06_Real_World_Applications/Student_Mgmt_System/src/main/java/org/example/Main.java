package org.example;

import com.zaxxer.hikari.HikariPoolMXBean;
import org.example.dao.StudentDao;
import org.example.model.Student;
import org.example.service.StudentService;
import org.example.util.DbConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private final StudentService studentService;
    private Scanner sc;
    private static final Logger logger=  LoggerFactory.getLogger(Main.class);

    public Main() {
        this.studentService = new StudentService();
        this.sc = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Main app=new Main();
        // app.start();

       try {
           Connection conn1 = DbConnection.getConnection();

           System.out.println("Connection 1: " + conn1);
           conn1.close();  // Returns connection to pool

           Connection conn2 = DbConnection.getConnection();

           System.out.println("Connection 2: " + conn2);
           System.out.println("Valid: " + conn2.isValid(2));

           conn2.close();
       }
       catch (SQLException e){
           System.out.println("Error in connections");
       }

//        try {
//            app.start();
//        } finally {
//            DbConnection.closeDataSource();
//        }
//

    }


    public void start(){

        boolean running=true;

        while(running){

            displayMenu();

            //int choice=sc.nextInt();
            // sc.nextLine();

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid menu number!");
                continue;
            }

            switch(choice){
                case 1:
                    addStudent();
                    break;
                case 2:
                    getAllStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateStudent();
                    break;
                case 5:
                    deleteStudent();
                    break;

                case 6:
                    addStudentBatch();
                    break;
                case 7:
                    insertAndEnrollStudent();
                    break;
                case 8:
                    poolStats();
                    break;
                case 9:
                    displayStudentsByPage();
                    break;
                case 10:
                    running=false;
                    System.out.println("Exiting from the application....!");
                    break;

                default:
                    System.out.println("Invalid choice");

            }

        }

        sc.close();


    }




    private void displayMenu(){
        System.out.println("\n===== STUDENT MANAGEMENT =====");
        System.out.println("1. Add Student");
        System.out.println("2. Display All Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Add Student Batch");
        System.out.println("7. Register Student with Enrollment");
        System.out.println("8. Exit");
        System.out.print("Enter your choice: ");
    }

    //NOTE: NO VALIDATION HERE ,ONLY INPUT RELATED THINGS HERE
    //VALIDATION related are in SERVICE LAYER

    //CRUD

    private void addStudent()  {

        try{
            // 1. Accept student details
            System.out.println("Enter student name:");
            String name=sc.nextLine();
            System.out.println("Enter email:");
            String email=sc.nextLine();
            // int age=sc.nextInt();
            // sc.nextLine();
            //or
            System.out.println("Enter age:");
            int age=Integer.parseInt(sc.nextLine());
            System.out.println("Enter course:");
            String course=sc.nextLine();

            //2. Create Student object
            Student s=new Student(name,email,age,course);

            //3. Call studentService.addStudent()
            int id=studentService.addStudent(s);

            //4. Display result
            System.out.println("Successfully inserted the Student");
            System.out.println("Generetated Id :"+id );
        }
        catch (NumberFormatException e) {
            System.out.println("Invalid age! Please enter a number.");
        }
        catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());

        }
        catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Duplicate email or database constraint violation!");
        }
        catch (SQLException e) {
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("Unable to Register /Insert /Add Student Message: " + e.getMessage());
        }

    }

    private void getAllStudents() {

        try{
            //1.Call studentService.getAllStudents()
            List<Student> students=studentService.getAllStudents();

            //2.validation
            if (students.isEmpty()) {
                System.out.println("No students found.");
            }
            else {
                System.out.println("Student details:");

                for (Student s : students) {
                    System.out.println(s);
                }
            }

        }
        catch (SQLException e) {
            System.out.println("Error in Displaying all Students :"+e.getMessage());
        }


    }

    private void searchStudent() {

        try {

            //1. Accept student ID
            System.out.println("Enter the id of the Student :");
                //  int id=sc.nextInt();
                // sc.nextLine();
            int id=Integer.parseInt(sc.nextLine());

            //2. Call studentService.getStudentById()
                Student s= studentService.getStudentById(id);

                //3. Printing Student details
            if (s == null) {
                System.out.println("Student not found!");
            } else {
                System.out.println(s);
            }

        }
        catch (NumberFormatException e){
            System.out.println("Invalid Number Entered...!");
        }
        catch (SQLException e) {
            System.out.println("Error in searching student:"+e.getMessage());
        }


    }

    private void updateStudent() {

        try {
            // Accept student ID and updated details
            System.out.println("Enter the id of the Student to update :");
            int id = Integer.parseInt(sc.nextLine());

            System.out.println("Enter the name to update:");
            String name = sc.nextLine();

            System.out.println("Enter the email to update :");
            String email = sc.nextLine();

            System.out.println("Enter the age to update:");
            int age = Integer.parseInt(sc.nextLine());

            System.out.println("Enter the updated course name:");
            String course = sc.nextLine();

            // Create Student object
            Student s = new Student(id, name, email, age, course);

            // Call studentService.updateStudent()
            boolean updated = studentService.updateStudent(s);

            // Display result
            if (updated) {
                System.out.println("Successfully updated student details");
            } else {
                System.out.println("Student update failed");
            }
        }
        catch (NumberFormatException e){
            System.out.println("Invalid number entered");
        }
        catch(IllegalArgumentException e){
//            System.out.println("Student not found with the id");
            System.out.println(e.getMessage());
        }
        catch(SQLException e){
            System.out.println("Error in updating Student....");
        }

    }

    private void deleteStudent() {

        try {

            // Accept student ID and updated details
            System.out.println("Enter the id of the Student to update :");
            int id = Integer.parseInt(sc.nextLine());

            // Call studentService.updateStudent()
            boolean deleted = studentService.deleteStudent(id);

            // Display result
            if (deleted) {
                System.out.println("Successfully deleted student");
            } else {
                System.out.println("Student deletion failed");
            }

        }
        catch (NumberFormatException e){
            System.out.println("Invalid number entered");
        }
        catch(IllegalArgumentException e){
            System.out.println("Student not found with the id");
        }
        catch(SQLException e){
            System.out.println("Error in deleting Student....");
        }


    }


    //BATCH PROCESSING
    private void addStudentBatch() {

        try {
            List<Student> students = new ArrayList<>();

            System.out.println("Enter the number of Students:");
            int n = Integer.parseInt(sc.nextLine());

            if (n <= 0) {
                throw new IllegalArgumentException(
                        "Number of students must be greater than zero"
                );
            }

            for (int i = 1; i <= n; i++) {
                System.out.println("Enter Student Name:");
                String name = sc.nextLine();

                System.out.println("Enter Student Email:");
                String email = sc.nextLine();

                System.out.println("Enter Student Age:");
                int age = Integer.parseInt(sc.nextLine());

                System.out.println("Enter Student Course:");
                String course = sc.nextLine();

                students.add(new Student(name, email, age, course));
            }

            int[] results = studentService.addStudentBatch(students);

            System.out.println("Batch added successfully!");

            for (int i = 0; i < results.length; i++) {
                System.out.println("Student " + (i + 1) +
                        " result: " + results[i]);
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered!");

        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }


    //TRANSCATIONS

    private void insertAndEnrollStudent()  {

        try{
            // 1. Accept student details
            System.out.println("Enter student name:");
            String name=sc.nextLine();
            System.out.println("Enter email:");
            String email=sc.nextLine();
            // int age=sc.nextInt();
            // sc.nextLine();
            //or
            System.out.println("Enter age:");
            int age=Integer.parseInt(sc.nextLine());
            System.out.println("Enter course:");
            String course=sc.nextLine();

            //2. Create Student object
            Student s=new Student(name,email,age,course);

            //3. Call studentService.addStudent()
            int[] id=studentService.insertAndEnrollStudent(s);



            //4. Display result
            System.out.print("Successfully inserted the Student");
            System.out.println("Generetated Student Id :"+id[0] );

            System.out.print("Successfully enrolled the Student");
            System.out.println("Generetated Enrollment Id :"+id[1] );
        }
        catch (NumberFormatException e) {
            System.out.println("Invalid age! Please enter a number.");
        }
        catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());

        }
        catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Duplicate email or database constraint violation!");
        }
        catch (SQLException e) {
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("Unable to Register /Insert /Add Student Message: " + e.getMessage());
        }

    }

    //
    private void poolStats(){

        HikariPoolMXBean pool = DbConnection.getPoolStats();

        System.out.println("Total: " + pool.getTotalConnections());
        System.out.println("Active: " + pool.getActiveConnections());
        System.out.println("Idle: " + pool.getIdleConnections());
        System.out.println("Waiting: " + pool.getThreadsAwaitingConnection());

    }


    // PAGINATION

    private void displayStudentsByPage() {

        // int pageNumber=sc.nextInt();
        //sc.nextLine();

        try{
            System.out.println("Enter the page Number :");
            int pageNumber=Integer.parseInt(sc.nextLine());
            System.out.println("Enter the page Size :");
            int pageSize=Integer.parseInt(sc.nextLine());

            List<Student>students=studentService.getStudentsByPage(pageNumber,pageSize);

            //Note: No null handling is necessary becux it always returns List ,even if no records were there
            if(students.isEmpty()){
                System.out.println("No records found on this page");
                return;
            }


            System.out.println("Page Number: " + pageNumber);
            System.out.println("Records retrieved: " + students.size());

            for(Student s:students){
                System.out.println(s);
            }
        }
        //NumverFormatException ->improper converison of String to number by Integer.parseInt(string)
        catch (NumberFormatException e) {
            System.out.println("Please enter valid integer values.");

        }
        //IllegalArgumentException ->thrown by service class,must be handled
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());

        }
        //thrown by service class,must be handled
        catch (SQLException e) {
            System.out.println("Exception in displayStudentsByPage :"+e.getMessage());
        }


    }

    private void totalNoOfPages(){

        System.out.println("Enter Page Size:");
        int pageSize=Integer.parseInt(sc.nextLine());

        try {
            int totalNoOfPages=studentService.totalNoOfPages(pageSize);
            System.out.println("Total Number of Pages :"+ totalNoOfPages);
        }
        catch (SQLException e) {
            System.out.println("error in totalNoofPages() :"+e.getMessage());
        }

    }

    private void displayStudentsPageWise(){

        System.out.println("Enter Page Size:");
        int pageSize=Integer.parseInt(sc.nextLine());

        int pageNumber=1;

        try {
            int totalPages=studentService.totalNoOfPages(pageSize);

            while(pageNumber<=totalPages){
                List<Student> students=studentService.getStudentsByPage(pageNumber,pageSize);

                if(students.isEmpty()){
                    throw new RuntimeException("Students not on this page");
                }

                System.out.println("Page :"+pageNumber +"/"+totalPages);

                for(Student s:students){
                    System.out.println(s);
                }

                System.out.println("1. Next Page");
                System.out.println("2. Previous Page");
                System.out.println("3. Exit");

                int choice=sc.nextInt();

                switch (choice){
                    case 1:
                        if(pageNumber<totalPages){
                            pageNumber++;
                        }
                        else{
                            System.out.println("You are on last Page...no more Next Pages are available");
                        }
                        break;
                    case 2:
                        if(pageNumber>1){
                            pageNumber--;
                        }
                        else{
                            System.out.println("You are on first Page...no more Previous Pages are available");

                        }
                        break;
                    case 3:
                        return;
                    default:
                        System.out.println("Invalid choice ....");
                }


            }
        }
        catch (NumberFormatException e){
            System.out.println("Error in converting to int in displayStudentsPAgeWise()");
        }
        catch (SQLException e) {
            System.out.println("Error in displayStudentsPAgeWise()"+e.getMessage());
        }


    }


    //SEARCHING AND FILTERING USING DYNAMIC SQL
    private void searchAndFilterUsingDynamicSql(){

        System.out.println("Enter name :");
        String name=sc.nextLine();

        System.out.println("Enter course :");
        String course=sc.nextLine();

        System.out.println("Enter Minimum Age :");
        int minAge=Integer.parseInt(sc.nextLine());

        System.out.println("Enter Maximum Age :");
        int maxAge=Integer.parseInt(sc.nextLine());

        try {
            List<Student> students=studentService.searchAndFilterUsingDynamicSql(name,course,minAge,maxAge);

            if(students.isEmpty()){
                System.out.println("No students found...");
            }
            else{
                //similar to iteration each student and printing using methodReferences
                students.forEach(System.out::println);
            }


        } catch (SQLException e) {
            System.out.println("Error in searchAndFilterUsingdynamicSql():"+e.getMessage());
        }


    }


    //LOGGING
    private void logging(){

        System.out.println("Enter the no of rows Affected:");

        int rows = 0;
        try{
             rows=Integer.parseInt(sc.nextLine());

        }
        catch (NumberFormatException e){
            logger.error("Error in logging()" ,e);
        }

        //default ga LOGGING LEVEL=INFO  so info and its next types are applied
        //if we want to change the level in root tag
        //so that level,and its next levels are printed
        logger.trace("Trace log");
        logger.debug("Debug log");
        logger.info("Info log");
        logger.warn("Warn log");
        logger.error("Error log");

        //Parametrize logging (contains placeholders{}) inorder to dynamically print data)
        logger.info("Student inserted successfully. Rows affected: {}", rows);

        logger.info("No of rows :"+rows);

    }


    //CALLABLE STATEMENT

    //IN parameter example
    private void getStudentByIdUsingCallableStateAndStoredProcedure(){

        try{

            System.out.println("Enter the id of the Student to search :");
            int id=Integer.parseInt(sc.nextLine());

            //NOTE: we are not storing in Optional<Student>
            //if present stored in student else thro execption

            //2 ways to handle Optional
            //1. orElseThrow

           Student student=studentService.getStudentByIdUsingCallableStatAndStoredProcedure(id)
                   .orElseThrow(()-> new IllegalArgumentException("Student not found"));

           //2. using present() and get()
            // if(student.isPresent())studnet.get() or

        }
        catch (NumberFormatException e){
            System.out.println("Unable to convert string to int");
        }
        catch (SQLException e) {
            System.out.println("error in getStudentByIdUsingCallableStateAndStoredProcedure() :"+e.getMessage());

        }

    }

    //OUT parmetre example
    private void getStudentsCount(){
        try {
            int count=studentService.getStudentTotalCount();
            System.out.println("Total No of Students :"+count);

        } catch (SQLException e) {

            //MISTAKE: Forgetting printing the exact error message
            System.out.println("Error in getStudentCount().."+e.getMessage());
        }
    }






}
