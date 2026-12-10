import org.apache.commons.dbcp2.BasicDataSource;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {

        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        Scanner scanner = new Scanner(System.in);

        displayCategories(dataSource);

        System.out.print("Enter a category id: ");
        String input = scanner.nextLine().trim();

        try {
            int categoryId = Integer.parseInt(input);
            displayProductsByCategory(dataSource, categoryId);
        } catch (NumberFormatException e) {
            System.out.println("Invalid category ID input. Please enter a valid number.");
        }
    }

    private static void displayCategories(BasicDataSource dataSource) {
        String sql = "SELECT CategoryID, CategoryName FROM Categories ORDER BY CategoryID";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            System.out.println("=== Categories ===");
            while (results.next()) {
                int categoryID = results.getInt("CategoryID");
                String categoryName = results.getString("CategoryName");
                System.out.println(categoryID + " - " + categoryName);
            }
        } catch (SQLException e) {
            System.out.println("An error happened");
        }
    }

    private static void displayProductsByCategory(BasicDataSource dataSource, int categoryId) {
        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock " + "FROM Products " + "WHERE CategoryID = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);

            try (ResultSet results = statement.executeQuery()) {
                boolean hasProducts = false;
                System.out.println("\n=== Products (CategoryID: " + categoryId + ") ===");

                while (results.next()) {
                    hasProducts = true;
                    int productID = results.getInt("ProductID");
                    String productName = results.getString("ProductName");
                    BigDecimal unitPrice = results.getBigDecimal("UnitPrice");
                    int unitsInStock = results.getInt("UnitsInStock");
                    System.out.printf("ProductID: %d | Product Name: %s | Price: %s | Stock: %d%n",
                            productID, productName, unitPrice, unitsInStock);
                }
                if (!hasProducts) {
                    System.out.println("Error no products found for category id " + categoryId + ".");
                }
            }

        } catch (SQLException e) {
            System.out.println("An error occurred");
        }
    }
}
