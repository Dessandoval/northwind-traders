import org.apache.commons.dbcp2.BasicDataSource;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class App {
    public static void main(String[] args) {

        String password = System.getenv("DB_PASSWORD");

        if (password == null) {
            System.out.println("DB_PASSWORD is not set.");
        } else {
            System.out.println("DB_PASSWORD is set (" + password.length() + " characters).");
        }

        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        String sql = "SELECT ProductName, UnitPrice FROM products";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String name = resultSet.getString("ProductName");
                BigDecimal price = resultSet.getBigDecimal("UnitPrice");
                System.out.printf("%s: $%.2f%n", name, price);
            }
        } catch (SQLException e) {
            System.out.println("Error Data Base could not be read");
//            e.printStackTrace();
        }
    }
}
