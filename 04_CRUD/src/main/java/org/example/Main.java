package org.example;

import org.example.basic.StudentCrudBasic;
import org.example.intermediate.StudentCrudIntermediate;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

//
//        StudentCrudBasic s=new StudentCrudBasic();
//        s.createStudent();
//
//        s.updateStudent();
//
//        s.deleteStudent();
//
//        s.getAllStudetns();
//
//        s.getStudentById();


        System.out.println( "-------INTERMEDIATE-----");
        //CHANGES DONE:
        //1.Added a class for DB connection
        //2.Used PreparedStatement to prevent sql injection
        //3.Used Student Entity class for structured (since we want to Student details in DB ,entity=Student

           StudentCrudIntermediate st=new StudentCrudIntermediate();
//        st.createStudent(578,"nag","nag@gmail.com",90);
//
//        st.updateStudentById(515,"mnl","mnl@gmail.com",34);

//         st.deleteStudentById(578);

        st.getAllStudents();
        st.getStudentById(501);

    }

}
