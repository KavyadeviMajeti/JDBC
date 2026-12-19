# Student Management System – Project Structure

## Class Responsibilities

| Class | Responsibility |
|---|---|
| `Main.java` | Accept user input and display output. |
| `Student.java` | Store student data (ID, name, email, etc.). |
| `StudentDAO.java` | Perform database operations (INSERT, UPDATE, DELETE, SELECT). |
| `StudentService.java` | Implement business logic and validation. |
| `DBConnection.java` | Establish database connections. |

## Application Flow

`Main.java` → `StudentService.java` → `StudentDAO.java` → `DBConnection.java` → `Database`

`Student.java` acts as the data model passed between the layers.

Table Creation

Creates a table named Stud to store student information.

CREATE TABLE Stud (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100),
    age INT,
    course VARCHAR(100)
);