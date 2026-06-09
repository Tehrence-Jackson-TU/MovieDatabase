import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class CustomerDAO {

    public static void addCustomer() {

        try {
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter first name: ");
            String firstName = scanner.nextLine();

            System.out.print("Enter last name: ");
            String lastName = scanner.nextLine();

            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            System.out.print("Enter phone number: ");
            String phoneNumber = scanner.nextLine();

            System.out.print("Enter date of birth (YYYY-MM-DD): ");
            String dateOfBirth = scanner.nextLine();

            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                INSERT INTO customers
                (first_name, last_name, email, phone_number, date_of_birth)
                VALUES (?, ?, ?, ?, ?)
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, phoneNumber);
            stmt.setString(5, dateOfBirth);

            stmt.executeUpdate();

            System.out.println("Customer added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void viewCustomers() {

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                SELECT customer_id, first_name, last_name, email, phone_number, date_of_birth
                FROM customers
                ORDER BY customer_id
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== Customers ===");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("customer_id") + " | " +
                    rs.getString("first_name") + " " +
                    rs.getString("last_name") + " | " +
                    rs.getString("email") + " | " +
                    rs.getString("phone_number") + " | " +
                    rs.getDate("date_of_birth")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}