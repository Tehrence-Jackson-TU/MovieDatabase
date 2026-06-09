import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PaymentDAO {

    public static void viewPayments() {

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                SELECT 
                    p.payment_id,
                    c.first_name,
                    c.last_name,
                    p.payment_method,
                    p.amount,
                    p.payment_status,
                    p.transaction_reference
                FROM payments p
                JOIN customers c ON p.customer_id = c.customer_id
                ORDER BY p.payment_id
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== Payments ===");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("payment_id") + " | " +
                    rs.getString("first_name") + " " +
                    rs.getString("last_name") + " | " +
                    rs.getString("payment_method") + " | $" +
                    rs.getDouble("amount") + " | " +
                    rs.getString("payment_status") + " | " +
                    rs.getString("transaction_reference")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}