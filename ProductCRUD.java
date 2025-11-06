import java.sql.*;
import java.util.Scanner;

/**
 * Part B: CRUD Operations on Product Table Using JDBC
 * Menu-driven program with transaction handling for Product management.
 */
public class ProductCRUD {
    // Database connection parameters
    private static final String URL = "jdbc:mysql://localhost:3306/your_database";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    
    private static Connection connection;
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        try {
            // Load JDBC driver and establish connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to Product database successfully!");
            
            // Main menu loop
            while (true) {
                displayMenu();
                int choice = getMenuChoice();
                
                switch (choice) {
                    case 1:
                        createProduct();
                        break;
                    case 2:
                        readProducts();
                        break;
                    case 3:
                        updateProduct();
                        break;
                    case 4:
                        deleteProduct();
                        break;
                    case 5:
                        System.out.println("Exiting application...");
                        return;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            }
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n=== Product Management System ===");
        System.out.println("1. Create - Add new product");
        System.out.println("2. Read - Display all products");
        System.out.println("3. Update - Modify product details");
        System.out.println("4. Delete - Remove product");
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
    
    private static void createProduct() {
        String sql = "INSERT INTO Product (ProductID, ProductName, Price, Quantity) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            System.out.println("\n--- Add New Product ---");
            
            System.out.print("Enter Product ID: ");
            int productId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Enter Product Name: ");
            String productName = scanner.nextLine().trim();
            
            System.out.print("Enter Price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Enter Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());
            
            // Set parameters
            pstmt.setInt(1, productId);
            pstmt.setString(2, productName);
            pstmt.setDouble(3, price);
            pstmt.setInt(4, quantity);
            
            // Execute with transaction handling
            connection.setAutoCommit(false);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                connection.commit();
                System.out.println("Product added successfully!");
            } else {
                connection.rollback();
                System.out.println("Failed to add product.");
            }
            
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Rollback failed: " + ex.getMessage());
            }
            System.err.println("Error adding product: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid input format. Please enter valid numbers.");
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    private static void readProducts() {
        String sql = "SELECT * FROM Product";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("\n--- All Products ---");
            System.out.printf("%-12s %-25s %-10s %-10s%n", "ProductID", "ProductName", "Price", "Quantity");
            System.out.println("---------------------------------------------------------------");
            
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                int productId = rs.getInt("ProductID");
                String productName = rs.getString("ProductName");
                double price = rs.getDouble("Price");
                int quantity = rs.getInt("Quantity");
                
                System.out.printf("%-12d %-25s %-10.2f %-10d%n", productId, productName, price, quantity);
            }
            
            if (!hasRecords) {
                System.out.println("No products found in the database.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error reading products: " + e.getMessage());
        }
    }
    
    private static void updateProduct() {
        String sql = "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            System.out.println("\n--- Update Product ---");
            
            System.out.print("Enter Product ID to update: ");
            int productId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Enter new Product Name: ");
            String productName = scanner.nextLine().trim();
            
            System.out.print("Enter new Price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Enter new Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());
            
            // Set parameters
            pstmt.setString(1, productName);
            pstmt.setDouble(2, price);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, productId);
            
            // Execute with transaction handling
            connection.setAutoCommit(false);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                connection.commit();
                System.out.println("Product updated successfully!");
            } else {
                connection.rollback();
                System.out.println("No product found with ID: " + productId);
            }
            
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Rollback failed: " + ex.getMessage());
            }
            System.err.println("Error updating product: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid input format. Please enter valid numbers.");
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    private static void deleteProduct() {
        String sql = "DELETE FROM Product WHERE ProductID=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            System.out.println("\n--- Delete Product ---");
            
            System.out.print("Enter Product ID to delete: ");
            int productId = Integer.parseInt(scanner.nextLine().trim());
            
            // Set parameter
            pstmt.setInt(1, productId);
            
            // Execute with transaction handling
            connection.setAutoCommit(false);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                connection.commit();
                System.out.println("Product deleted successfully!");
            } else {
                connection.rollback();
                System.out.println("No product found with ID: " + productId);
            }
            
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Rollback failed: " + ex.getMessage());
            }
            System.err.println("Error deleting product: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid input format. Please enter a valid number.");
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    private static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
