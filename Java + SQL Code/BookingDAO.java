import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Scanner;

public class BookingDAO {

    public static void viewShowtimes() {

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                SELECT 
                    s.showtime_id,
                    m.title,
                    s.show_date,
                    s.start_time,
                    s.format_type,
                    s.base_ticket_price
                FROM showtimes s
                JOIN movies m ON s.movie_id = m.movie_id
                ORDER BY s.show_date, s.start_time
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n=== Showtimes ===");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("showtime_id") + " | " +
                    rs.getString("title") + " | " +
                    rs.getDate("show_date") + " | " +
                    rs.getTime("start_time") + " | " +
                    rs.getString("format_type") + " | $" +
                    rs.getDouble("base_ticket_price")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void viewAvailableSeats(int showtimeId) {

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                SELECT seat_id, seat_row, seat_number, seat_type
                FROM seats
                WHERE auditorium_id = (
                    SELECT auditorium_id
                    FROM showtimes
                    WHERE showtime_id = ?
                )
                AND seat_id NOT IN (
                    SELECT seat_id
                    FROM tickets
                    WHERE showtime_id = ?
                )
                ORDER BY seat_row, seat_number
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, showtimeId);
            stmt.setInt(2, showtimeId);

            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== Available Seats ===");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("seat_id") + " | Row " +
                    rs.getString("seat_row") + " Seat " +
                    rs.getInt("seat_number") + " | " +
                    rs.getString("seat_type")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void bookTicket() {

        Connection conn = null;

        try {
            Scanner scanner = new Scanner(System.in);
            conn = DatabaseConnection.getConnection();

            viewShowtimes();

            System.out.print("\nEnter customer ID: ");
            int customerId = scanner.nextInt();

            System.out.print("Enter showtime ID: ");
            int showtimeId = scanner.nextInt();

            viewAvailableSeats(showtimeId);

            System.out.print("\nEnter seat ID: ");
            int seatId = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Enter payment method: ");
            String paymentMethod = scanner.nextLine();

            double ticketPrice = getTicketPrice(conn, showtimeId);

            conn.setAutoCommit(false);

            String bookingSql = """
                INSERT INTO online_bookings
                (customer_id, showtime_id, promotion_id, booking_status, total_amount)
                VALUES (?, ?, NULL, 'Confirmed', ?)
            """;

            PreparedStatement bookingStmt = conn.prepareStatement(
                bookingSql,
                Statement.RETURN_GENERATED_KEYS
            );

            bookingStmt.setInt(1, customerId);
            bookingStmt.setInt(2, showtimeId);
            bookingStmt.setDouble(3, ticketPrice);
            bookingStmt.executeUpdate();

            ResultSet bookingKeys = bookingStmt.getGeneratedKeys();
            bookingKeys.next();
            int bookingId = bookingKeys.getInt(1);

            String ticketSql = """
                INSERT INTO tickets
                (showtime_id, seat_id, customer_id, booking_id, promotion_id, ticket_price, ticket_status)
                VALUES (?, ?, ?, ?, NULL, ?, 'Valid')
            """;

            PreparedStatement ticketStmt = conn.prepareStatement(ticketSql);
            ticketStmt.setInt(1, showtimeId);
            ticketStmt.setInt(2, seatId);
            ticketStmt.setInt(3, customerId);
            ticketStmt.setInt(4, bookingId);
            ticketStmt.setDouble(5, ticketPrice);
            ticketStmt.executeUpdate();

            String paymentSql = """
                INSERT INTO payments
                (customer_id, booking_id, ticket_id, concession_order_id, payment_method, amount, payment_status, transaction_reference)
                VALUES (?, ?, NULL, NULL, ?, ?, 'Paid', ?)
            """;

            PreparedStatement paymentStmt = conn.prepareStatement(paymentSql);
            paymentStmt.setInt(1, customerId);
            paymentStmt.setInt(2, bookingId);
            paymentStmt.setString(3, paymentMethod);
            paymentStmt.setDouble(4, ticketPrice);
            paymentStmt.setString(5, "TXN-BOOK-" + bookingId);
            paymentStmt.executeUpdate();

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("\nTicket booked successfully!");
            System.out.println("Booking ID: " + bookingId);
            System.out.println("Amount Paid: $" + ticketPrice);

        } catch (Exception e) {

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (Exception rollbackError) {
                rollbackError.printStackTrace();
            }

            e.printStackTrace();
        }
    }

    public static void viewBookings() {

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                SELECT 
                    b.booking_id,
                    c.first_name,
                    c.last_name,
                    m.title,
                    s.show_date,
                    s.start_time,
                    b.booking_status,
                    b.total_amount
                FROM online_bookings b
                JOIN customers c ON b.customer_id = c.customer_id
                JOIN showtimes s ON b.showtime_id = s.showtime_id
                JOIN movies m ON s.movie_id = m.movie_id
                ORDER BY b.booking_id
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== Bookings ===");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("booking_id") + " | " +
                    rs.getString("first_name") + " " +
                    rs.getString("last_name") + " | " +
                    rs.getString("title") + " | " +
                    rs.getDate("show_date") + " | " +
                    rs.getTime("start_time") + " | " +
                    rs.getString("booking_status") + " | $" +
                    rs.getDouble("total_amount")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double getTicketPrice(Connection conn, int showtimeId) throws SQLException {

        String sql = "SELECT base_ticket_price FROM showtimes WHERE showtime_id = ?";

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, showtimeId);

        ResultSet rs = stmt.executeQuery();
        rs.next();

        return rs.getDouble("base_ticket_price");
    }
}
