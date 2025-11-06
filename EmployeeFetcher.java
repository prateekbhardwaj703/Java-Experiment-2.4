import java.sql.*;

/**
 * Part A: Connecting to MySQL and Fetching Data from Employee Table
 * This program demonstrates basic JDBC connectivity to retrieve data from a single table.
 */
public class EmployeeFetcher {
    // Database connection parameters
    private static final String URL = "jdbc:mysql://localhost:3306/your_database";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    
    public static void main(String[] args) {
        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;
        
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection to database
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
            
            // Create SQL query to fetch all employee records
            String sqlQuery = "SELECT EmpID, Name, Salary FROM Employee";
            
            // Create statement and execute query
            statement = connection.createStatement();
            resultSet = statement.executeQuery(sqlQuery);
            
            // Display header
            System.out.println("\n--- Employee Records ---");
            System.out.printf("%-10s %-20s %-10s%n", "EmpID", "Name", "Salary");
            System.out.println("----------------------------------------");
            
            // Process and display results
            while (resultSet.next()) {
                int empId = resultSet.getInt("EmpID");
                String name = resultSet.getString("Name");
                double salary = resultSet.getDouble("Salary");
                
                System.out.printf("%-10d %-20s %-10.2f%n", empId, name, salary);
            }
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } finally {
            // Clean up resources
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
                System.out.println("\nDatabase connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
}
