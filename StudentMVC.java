import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Part C: Student Management Application Using JDBC and MVC Architecture
 * Complete MVC implementation with Model, View, and Controller components.
 */

// Model Class - Student
class Student {
    private int studentID;
    private String name;
    private String department;
    private double marks;
    
    // Constructors
    public Student() {}
    
    public Student(int studentID, String name, String department, double marks) {
        this.studentID = studentID;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }
    
    // Getters and Setters
    public int getStudentID() { return studentID; }
    public void setStudentID(int studentID) { this.studentID = studentID; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }
    
    @Override
    public String toString() {
        return String.format("Student{ID=%d, Name='%s', Department='%s', Marks=%.2f}", 
                           studentID, name, department, marks);
    }
}

// Controller Class - StudentDAO (Database Access Object)
class StudentDAO {
    private Connection connection;
    
    public StudentDAO(Connection connection) {
        this.connection = connection;
    }
    
    // Create - Add new student
    public boolean addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO Student (StudentID, Name, Department, Marks) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, student.getStudentID());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getDepartment());
            pstmt.setDouble(4, student.getMarks());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // Read - Get all students
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM Student";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Student student = new Student(
                    rs.getInt("StudentID"),
                    rs.getString("Name"),
                    rs.getString("Department"),
                    rs.getDouble("Marks")
                );
                students.add(student);
            }
        }
        return students;
    }
    
    // Read - Get student by ID
    public Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT * FROM Student WHERE StudentID = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                        rs.getInt("StudentID"),
                        rs.getString("Name"),
                        rs.getString("Department"),
                        rs.getDouble("Marks")
                    );
                }
            }
        }
        return null;
    }
    
    // Update - Modify student details
    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE Student SET Name=?, Department=?, Marks=? WHERE StudentID=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setDouble(3, student.getMarks());
            pstmt.setInt(4, student.getStudentID());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // Delete - Remove student by ID
    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM Student WHERE StudentID=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            return pstmt.executeUpdate() > 0;
        }
    }
}

// View Class - Main Application
public class StudentMVC {
    // Database connection parameters
    private static final String URL = "jdbc:mysql://localhost:3306/your_database";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    
    private static Connection connection;
    private static StudentDAO studentDAO;
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        try {
            // Initialize database connection
            initializeDatabase();
            
            // Main application loop
            while (true) {
                displayMenu();
                int choice = getMenuChoice();
                
                switch (choice) {
                    case 1:
                        addNewStudent();
                        break;
                    case 2:
                        viewAllStudents();
                        break;
                    case 3:
                        updateStudentDetails();
                        break;
                    case 4:
                        deleteStudentRecord();
                        break;
                    case 5:
                        System.out.println("Exiting Student Management System...");
                        return;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            }
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeDatabase();
        }
    }
    
    private static void initializeDatabase() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
        studentDAO = new StudentDAO(connection);
        System.out.println("Connected to Student database successfully!");
    }
    
    private static void displayMenu() {
        System.out.println("\n=== Student Management System ===");
        System.out.println("1. Add New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Update Student Details");
        System.out.println("4. Delete Student Record");
        System.out.println("5. Exit");
        System.out.print("Choose an option (1-5): ");
    }
    
    private static int getMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private static void addNewStudent() {
        try {
            System.out.println("\n--- Add New Student ---");
            
            System.out.print("Enter Student ID: ");
            int studentId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Enter Student Name: ");
            String name = scanner.nextLine().trim();
            
            System.out.print("Enter Department: ");
            String department = scanner.nextLine().trim();
            
            System.out.print("Enter Marks: ");
            double marks = Double.parseDouble(scanner.nextLine().trim());
            
            Student student = new Student(studentId, name, department, marks);
            
            if (studentDAO.addStudent(student)) {
                System.out.println("Student added successfully!");
            } else {
                System.out.println("Failed to add student.");
            }
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid input format. Please enter valid numbers.");
        }
    }
    
    private static void viewAllStudents() {
        try {
            List<Student> students = studentDAO.getAllStudents();
            
            System.out.println("\n--- All Students ---");
            
            if (students.isEmpty()) {
                System.out.println("No students found in the database.");
                return;
            }
            
            System.out.printf("%-12s %-25s %-20s %-10s%n", "StudentID", "Name", "Department", "Marks");
            System.out.println("--------------------------------------------------------------------");
            
            for (Student student : students) {
                System.out.printf("%-12d %-25s %-20s %-10.2f%n",
                    student.getStudentID(),
                    student.getName(),
                    student.getDepartment(),
                    student.getMarks());
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving students: " + e.getMessage());
        }
    }
    
    private static void updateStudentDetails() {
        try {
            System.out.println("\n--- Update Student Details ---");
            
            System.out.print("Enter Student ID to update: ");
            int studentId = Integer.parseInt(scanner.nextLine().trim());
            
            // Check if student exists
            Student existingStudent = studentDAO.getStudentById(studentId);
            if (existingStudent == null) {
                System.out.println("No student found with ID: " + studentId);
                return;
            }
            
            System.out.println("Current details: " + existingStudent);
            
            System.out.print("Enter new Name: ");
            String name = scanner.nextLine().trim();
            
            System.out.print("Enter new Department: ");
            String department = scanner.nextLine().trim();
            
            System.out.print("Enter new Marks: ");
            double marks = Double.parseDouble(scanner.nextLine().trim());
            
            Student updatedStudent = new Student(studentId, name, department, marks);
            
            if (studentDAO.updateStudent(updatedStudent)) {
                System.out.println("Student updated successfully!");
            } else {
                System.out.println("Failed to update student.");
            }
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid input format. Please enter valid numbers.");
        }
    }
    
    private static void deleteStudentRecord() {
        try {
            System.out.println("\n--- Delete Student Record ---");
            
            System.out.print("Enter Student ID to delete: ");
            int studentId = Integer.parseInt(scanner.nextLine().trim());
            
            // Check if student exists
            Student existingStudent = studentDAO.getStudentById(studentId);
            if (existingStudent == null) {
                System.out.println("No student found with ID: " + studentId);
                return;
            }
            
            System.out.println("Student to delete: " + existingStudent);
            System.out.print("Are you sure you want to delete this student? (y/n): ");
            String confirmation = scanner.nextLine().trim().toLowerCase();
            
            if (confirmation.equals("y") || confirmation.equals("yes")) {
                if (studentDAO.deleteStudent(studentId)) {
                    System.out.println("Student deleted successfully!");
                } else {
                    System.out.println("Failed to delete student.");
                }
            } else {
                System.out.println("Delete operation cancelled.");
            }
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid input format. Please enter a valid number.");
        }
    }
    
    private static void closeDatabase() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
