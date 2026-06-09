import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class WebServer {

    private static final String BUSINESS_NAME = "Starlight Circuit Cinemas";

    public static void startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

            server.createContext("/", WebServer::homePage);
            server.createContext("/locations", WebServer::locationsPage);
            server.createContext("/movies", WebServer::moviesPage);
            server.createContext("/showtimes", WebServer::showtimesPage);
            server.createContext("/book", WebServer::bookPage);

            // Old manager path now uses the new role login.
            server.createContext("/manager", WebServer::staffLoginPage);

            // New staff role routes.
            server.createContext("/staff-login", WebServer::staffLoginPage);
            server.createContext("/staff-menu", WebServer::staffMenuPage);
            server.createContext("/staff-customers", WebServer::staffCustomersPage);
            server.createContext("/staff-bookings", WebServer::staffBookingsPage);
            server.createContext("/staff-payments", WebServer::staffPaymentsPage);
            server.createContext("/staff-projectors", WebServer::staffProjectorsPage);
            server.createContext("/staff-resupply", WebServer::staffResupplyPage);

            server.setExecutor(null);
            server.start();

            System.out.println(BUSINESS_NAME + " web server started.");
            System.out.println("Open: http://127.0.0.1:8080/");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Connection conn() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    private static String layout(String title, String body) {
        return """
            <html>
            <head>
                <title>%s</title>
                <style>
                    body {
                        margin: 0;
                        font-family: Arial;
                        background: #111;
                        color: white;
                    }

                    header {
                        background: linear-gradient(90deg, #ff9800, #e91e63);
                        padding: 28px;
                        text-align: center;
                    }

                    nav {
                        background: #222;
                        padding: 14px;
                        text-align: center;
                    }

                    nav a {
                        color: white;
                        background: #444;
                        padding: 10px 16px;
                        margin: 5px;
                        text-decoration: none;
                        border-radius: 8px;
                        display: inline-block;
                    }

                    nav a:hover {
                        background: #ff9800;
                        color: #111;
                    }

                    .box {
                        margin: 25px auto;
                        padding: 25px;
                        max-width: 1150px;
                        background: #1d1d1d;
                        border-radius: 12px;
                        box-shadow: 0 0 15px #000;
                    }

                    table {
                        width: 100%%;
                        border-collapse: collapse;
                        background: #222;
                    }

                    th, td {
                        border: 1px solid #555;
                        padding: 10px;
                        text-align: left;
                    }

                    th {
                        background: #ff9800;
                        color: #111;
                    }

                    input, select {
                        width: 100%%;
                        padding: 10px;
                        margin: 6px 0;
                        border-radius: 6px;
                        border: 0;
                    }

                    button, .button {
                        padding: 12px 20px;
                        background: #ff9800;
                        color: black;
                        border: 0;
                        border-radius: 8px;
                        font-weight: bold;
                        cursor: pointer;
                        text-decoration: none;
                        display: inline-block;
                        margin: 4px;
                    }

                    .grid {
                        display: grid;
                        grid-template-columns: repeat(2, 1fr);
                        gap: 16px;
                    }

                    .card {
                        background: #282828;
                        padding: 16px;
                        border-radius: 10px;
                    }

                    .ok {
                        color: #7CFC00;
                    }

                    .bad {
                        color: #ff7777;
                    }
                </style>
            </head>

            <body>
                <header>
                    <h1>Starlight Circuit Cinemas</h1>
                    <p>Movies, tickets, locations, and cinema experiences</p>
                </header>

                <nav>
                    <a href="/">Home</a>
                    <a href="/locations">Start Booking</a>
                    <a href="/staff-login">Staff Login</a>
                </nav>

                <div class="box">
                    %s
                </div>
            </body>
            </html>
        """.formatted(title, body);
    }

    private static void homePage(HttpExchange ex) {
        String body = """
            <h2>Welcome</h2>
            <p>Start by choosing a theater location, then select a movie, showtime, seat, and payment method.</p>

            <div class="grid">
                <div class="card">
                    <h3>Book a Movie Ticket</h3>
                    <p>Choose where you want to watch, then pick your movie and showtime.</p>
                    <a class="button" href="/locations">Start Booking</a>
                </div>

                <div class="card">
                    <h3>Theater Experience</h3>
                    <p>Enjoy current showtimes, multiple locations, comfortable seating, and concession support.</p>
                </div>
            </div>
        """;

        send(ex, layout("Home", body));
    }

    private static void locationsPage(HttpExchange ex) {
        StringBuilder body = new StringBuilder();

        body.append("<h2>Step 1: Choose Location</h2>");
        body.append("<div class='grid'>");

        try {
            String sql = """
                SELECT theater_id, theater_name, street_address, city, state, zip_code, phone_number
                FROM theaters
                WHERE status = 'Active'
                ORDER BY theater_name
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int theaterId = rs.getInt("theater_id");

                body.append("""
                    <div class="card">
                        <h3>%s</h3>
                        <p>%s<br>%s, %s %s</p>
                        <p>Phone: %s</p>
                        <a class="button" href="/movies?theaterId=%d">Choose This Location</a>
                    </div>
                """.formatted(
                    esc(rs.getString("theater_name")),
                    esc(rs.getString("street_address")),
                    esc(rs.getString("city")),
                    esc(rs.getString("state")),
                    esc(rs.getString("zip_code")),
                    esc(rs.getString("phone_number")),
                    theaterId
                ));
            }

        } catch (Exception e) {
            body.append("<p class='bad'>Error loading locations.</p>");
            e.printStackTrace();
        }

        body.append("</div>");

        send(ex, layout("Locations", body.toString()));
    }

    private static void moviesPage(HttpExchange ex) {
        int theaterId = intParam(ex, "theaterId", 0);
        StringBuilder body = new StringBuilder();

        body.append("<h2>Step 2: Choose Movie</h2>");

        if (theaterId <= 0) {
            body.append("<p class='bad'>No location selected.</p>");
            body.append("<a class='button' href='/locations'>Go Back</a>");
            send(ex, layout("Movies", body.toString()));
            return;
        }

        body.append("<div class='grid'>");

        try {
            String sql = """
                SELECT DISTINCT m.movie_id, m.title, m.rating, m.runtime_minutes, m.description
                FROM movies m
                JOIN showtimes s ON m.movie_id = s.movie_id
                JOIN auditoriums a ON s.auditorium_id = a.auditorium_id
                WHERE a.theater_id = ?
                  AND s.show_date >= CURDATE()
                  AND s.available_status = 'Scheduled'
                ORDER BY m.title
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            stmt.setInt(1, theaterId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int movieId = rs.getInt("movie_id");

                body.append("""
                    <div class="card">
                        <h3>%s</h3>
                        <p>Rating: %s</p>
                        <p>Runtime: %d minutes</p>
                        <p>%s</p>
                        <a class="button" href="/showtimes?theaterId=%d&movieId=%d">Choose Movie</a>
                    </div>
                """.formatted(
                    esc(rs.getString("title")),
                    esc(rs.getString("rating")),
                    rs.getInt("runtime_minutes"),
                    esc(shortText(rs.getString("description"), 140)),
                    theaterId,
                    movieId
                ));
            }

        } catch (Exception e) {
            body.append("<p class='bad'>Error loading movies.</p>");
            e.printStackTrace();
        }

        body.append("</div>");
        send(ex, layout("Movies", body.toString()));
    }

    private static void showtimesPage(HttpExchange ex) {
        int theaterId = intParam(ex, "theaterId", 0);
        int movieId = intParam(ex, "movieId", 0);

        StringBuilder body = new StringBuilder();
        body.append("<h2>Step 3: Choose Showtime</h2>");

        if (theaterId <= 0 || movieId <= 0) {
            body.append("<p class='bad'>Missing location or movie.</p>");
            body.append("<a class='button' href='/locations'>Start Over</a>");
            send(ex, layout("Showtimes", body.toString()));
            return;
        }

        body.append("""
            <table>
                <tr>
                    <th>Location</th>
                    <th>Movie</th>
                    <th>Auditorium</th>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Format</th>
                    <th>Price</th>
                    <th>Action</th>
                </tr>
        """);

        try {
            String sql = """
                SELECT s.showtime_id, t.theater_name, m.title, a.auditorium_name,
                       s.show_date, s.start_time, s.format_type, s.base_ticket_price
                FROM showtimes s
                JOIN movies m ON s.movie_id = m.movie_id
                JOIN auditoriums a ON s.auditorium_id = a.auditorium_id
                JOIN theaters t ON a.theater_id = t.theater_id
                WHERE a.theater_id = ?
                  AND s.movie_id = ?
                  AND s.show_date >= CURDATE()
                  AND s.available_status = 'Scheduled'
                ORDER BY s.show_date, s.start_time
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            stmt.setInt(1, theaterId);
            stmt.setInt(2, movieId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int showtimeId = rs.getInt("showtime_id");

                body.append("""
                    <tr>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>$%.2f</td>
                        <td><a class="button" href="/book?showtimeId=%d">Book</a></td>
                    </tr>
                """.formatted(
                    esc(rs.getString("theater_name")),
                    esc(rs.getString("title")),
                    esc(rs.getString("auditorium_name")),
                    rs.getDate("show_date"),
                    rs.getTime("start_time"),
                    esc(rs.getString("format_type")),
                    rs.getDouble("base_ticket_price"),
                    showtimeId
                ));
            }

        } catch (Exception e) {
            body.append("<tr><td colspan='8' class='bad'>Error loading showtimes.</td></tr>");
            e.printStackTrace();
        }

        body.append("</table>");
        send(ex, layout("Showtimes", body.toString()));
    }

    private static void bookPage(HttpExchange ex) {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            handleBookingPost(ex);
            return;
        }

        int showtimeId = intParam(ex, "showtimeId", 0);
        StringBuilder body = new StringBuilder();

        body.append("<h2>Step 4: Book Ticket</h2>");
        body.append("<p>Enter your information. Booking ID, ticket ID, and payment ID are generated automatically.</p>");

        if (showtimeId <= 0) {
            body.append("<p class='bad'>No showtime selected.</p>");
            body.append("<a class='button' href='/locations'>Start Over</a>");
            send(ex, layout("Book Ticket", body.toString()));
            return;
        }

        try {
            String infoSql = """
                SELECT t.theater_name, m.title, s.show_date, s.start_time,
                       s.format_type, s.base_ticket_price
                FROM showtimes s
                JOIN movies m ON s.movie_id = m.movie_id
                JOIN auditoriums a ON s.auditorium_id = a.auditorium_id
                JOIN theaters t ON a.theater_id = t.theater_id
                WHERE s.showtime_id = ?
            """;

            PreparedStatement infoStmt = conn().prepareStatement(infoSql);
            infoStmt.setInt(1, showtimeId);
            ResultSet info = infoStmt.executeQuery();

            if (info.next()) {
                body.append("""
                    <div class="card">
                        <h3>%s</h3>
                        <p>%s</p>
                        <p>%s at %s</p>
                        <p>%s | $%.2f</p>
                    </div>
                """.formatted(
                    esc(info.getString("theater_name")),
                    esc(info.getString("title")),
                    info.getDate("show_date"),
                    info.getTime("start_time"),
                    esc(info.getString("format_type")),
                    info.getDouble("base_ticket_price")
                ));
            }

            body.append("""
                <form method="post">
                    <input type="hidden" name="showtimeId" value="%d">

                    <h3>Customer Information</h3>

                    <label>First Name</label>
                    <input type="text" name="firstName" required>

                    <label>Last Name</label>
                    <input type="text" name="lastName" required>

                    <label>Email</label>
                    <input type="email" name="email" required>

                    <label>Phone Number</label>
                    <input type="text" name="phoneNumber" required>

                    <label>Date of Birth</label>
                    <input type="date" name="dateOfBirth" required>

                    <h3>Seat and Payment</h3>

                    <label>Available Seat</label>
                    <select name="seatId" required>
            """.formatted(showtimeId));

            String seatSql = """
                SELECT se.seat_id, se.seat_row, se.seat_number, se.seat_type
                FROM seats se
                JOIN showtimes s ON se.auditorium_id = s.auditorium_id
                WHERE s.showtime_id = ?
                  AND se.seat_id NOT IN (
                      SELECT seat_id
                      FROM tickets
                      WHERE showtime_id = ?
                  )
                ORDER BY se.seat_row, se.seat_number
            """;

            PreparedStatement seatStmt = conn().prepareStatement(seatSql);
            seatStmt.setInt(1, showtimeId);
            seatStmt.setInt(2, showtimeId);
            ResultSet seats = seatStmt.executeQuery();

            while (seats.next()) {
                body.append("""
                    <option value="%d">Row %s Seat %d - %s</option>
                """.formatted(
                    seats.getInt("seat_id"),
                    esc(seats.getString("seat_row")),
                    seats.getInt("seat_number"),
                    esc(seats.getString("seat_type"))
                ));
            }

            body.append("""
                    </select>

                    <label>Payment Method</label>
                    <select name="paymentMethod" required>
                        <option>Credit Card</option>
                        <option>Debit Card</option>
                        <option>Cash</option>
                        <option>Mobile Pay</option>
                    </select>

                    <br><br>
                    <button type="submit">Book Ticket</button>
                </form>
            """);

        } catch (Exception e) {
            body.append("<p class='bad'>Error loading booking form.</p>");
            e.printStackTrace();
        }

        send(ex, layout("Book Ticket", body.toString()));
    }

    private static void handleBookingPost(HttpExchange ex) {
        Map<String, String> form = readForm(ex);
        Connection c = null;

        try {
            int showtimeId = Integer.parseInt(form.get("showtimeId"));
            int seatId = Integer.parseInt(form.get("seatId"));

            String firstName = form.get("firstName");
            String lastName = form.get("lastName");
            String email = form.get("email");
            String phoneNumber = form.get("phoneNumber");
            String dateOfBirth = form.get("dateOfBirth");
            String paymentMethod = form.get("paymentMethod");

            c = conn();
            c.setAutoCommit(false);

            int customerId = findOrCreateCustomer(c, firstName, lastName, email, phoneNumber, dateOfBirth);

            String detailSql = """
                SELECT s.base_ticket_price, a.theater_id
                FROM showtimes s
                JOIN auditoriums a ON s.auditorium_id = a.auditorium_id
                WHERE s.showtime_id = ?
            """;

            PreparedStatement detailStmt = c.prepareStatement(detailSql);
            detailStmt.setInt(1, showtimeId);

            ResultSet details = detailStmt.executeQuery();
            details.next();

            double price = details.getDouble("base_ticket_price");
            int theaterId = details.getInt("theater_id");

            String bookingSql = """
                INSERT INTO online_bookings
                (customer_id, showtime_id, theater_id, promotion_id, booking_status, total_amount)
                VALUES (?, ?, ?, NULL, 'Confirmed', ?)
            """;

            PreparedStatement bookingStmt = c.prepareStatement(bookingSql, Statement.RETURN_GENERATED_KEYS);
            bookingStmt.setInt(1, customerId);
            bookingStmt.setInt(2, showtimeId);
            bookingStmt.setInt(3, theaterId);
            bookingStmt.setDouble(4, price);
            bookingStmt.executeUpdate();

            ResultSet bookingKeys = bookingStmt.getGeneratedKeys();
            bookingKeys.next();
            int bookingId = bookingKeys.getInt(1);

            String ticketSql = """
                INSERT INTO tickets
                (showtime_id, seat_id, customer_id, booking_id, promotion_id, ticket_price, ticket_status)
                VALUES (?, ?, ?, ?, NULL, ?, 'Valid')
            """;

            PreparedStatement ticketStmt = c.prepareStatement(ticketSql);
            ticketStmt.setInt(1, showtimeId);
            ticketStmt.setInt(2, seatId);
            ticketStmt.setInt(3, customerId);
            ticketStmt.setInt(4, bookingId);
            ticketStmt.setDouble(5, price);
            ticketStmt.executeUpdate();

            String paymentSql = """
                INSERT INTO payments
                (customer_id, booking_id, ticket_id, concession_order_id, payment_method, amount, payment_status, transaction_reference)
                VALUES (?, ?, NULL, NULL, ?, ?, 'Paid', ?)
            """;

            PreparedStatement paymentStmt = c.prepareStatement(paymentSql);
            paymentStmt.setInt(1, customerId);
            paymentStmt.setInt(2, bookingId);
            paymentStmt.setString(3, paymentMethod);
            paymentStmt.setDouble(4, price);
            paymentStmt.setString(5, "TXN-BOOK-" + bookingId);
            paymentStmt.executeUpdate();

            c.commit();

            String body = """
                <h2 class="ok">Ticket Booked Successfully!</h2>
                <p>Your booking was created automatically.</p>
                <p><b>Booking ID:</b> %d</p>
                <p><b>Amount Paid:</b> $%.2f</p>
                <a class="button" href="/locations">Book Another Ticket</a>
            """.formatted(bookingId, price);

            send(ex, layout("Booking Complete", body));

        } catch (Exception e) {
            try {
                if (c != null) {
                    c.rollback();
                }
            } catch (Exception ignored) {
            }

            e.printStackTrace();

            String body = """
                <h2 class="bad">Booking Failed</h2>
                <p>The seat may already be taken, or the booking data may be invalid.</p>
                <a class="button" href="/locations">Try Again</a>
            """;

            send(ex, layout("Booking Error", body));
        }
    }

    private static int findOrCreateCustomer(
            Connection c,
            String firstName,
            String lastName,
            String email,
            String phoneNumber,
            String dateOfBirth
    ) throws SQLException {

        String findSql = """
            SELECT customer_id
            FROM customers
            WHERE email = ?
            LIMIT 1
        """;

        PreparedStatement findStmt = c.prepareStatement(findSql);
        findStmt.setString(1, email);

        ResultSet found = findStmt.executeQuery();

        if (found.next()) {
            int customerId = found.getInt("customer_id");

            String updateSql = """
                UPDATE customers
                SET first_name = ?, last_name = ?, phone_number = ?, date_of_birth = ?
                WHERE customer_id = ?
            """;

            PreparedStatement updateStmt = c.prepareStatement(updateSql);
            updateStmt.setString(1, firstName);
            updateStmt.setString(2, lastName);
            updateStmt.setString(3, phoneNumber);
            updateStmt.setString(4, dateOfBirth);
            updateStmt.setInt(5, customerId);
            updateStmt.executeUpdate();

            return customerId;
        }

        String insertSql = """
            INSERT INTO customers
            (first_name, last_name, email, phone_number, date_of_birth)
            VALUES (?, ?, ?, ?, ?)
        """;

        PreparedStatement insertStmt = c.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
        insertStmt.setString(1, firstName);
        insertStmt.setString(2, lastName);
        insertStmt.setString(3, email);
        insertStmt.setString(4, phoneNumber);
        insertStmt.setString(5, dateOfBirth);
        insertStmt.executeUpdate();

        ResultSet keys = insertStmt.getGeneratedKeys();
        keys.next();

        return keys.getInt(1);
    }

    private static void staffLoginPage(HttpExchange ex) {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = readForm(ex);

            String username = form.getOrDefault("username", "");
            String password = form.getOrDefault("password", "");

            String role = Auth.login(username, password);

            if (role != null) {
                redirect(ex, "/staff-menu?role=" + role);
                return;
            }

            send(ex, layout("Staff Login", """
                <h2 class="bad">Login Failed</h2>
                <p>Use one of these logins:</p>
                <p><b>Manager:</b> manager / manager123</p>
                <p><b>Employee:</b> employee / employee123</p>
                <a class="button" href="/staff-login">Try Again</a>
            """));
            return;
        }

        String body = """
            <h2>Staff Login</h2>
            <p>Managers and employees sign in here.</p>
            <p><b>Manager:</b> manager / manager123</p>
            <p><b>Employee:</b> employee / employee123</p>

            <form method="post">
                <label>Username</label>
                <input type="text" name="username" required>

                <label>Password</label>
                <input type="password" name="password" required>

                <br><br>
                <button type="submit">Login</button>
            </form>
        """;

        send(ex, layout("Staff Login", body));
    }

    private static void staffMenuPage(HttpExchange ex) {
        String role = roleParam(ex);

        if (role == null) {
            notLoggedIn(ex);
            return;
        }

        String resupplyArea;

        if (Auth.isManager(role)) {
            resupplyArea = "<a class='button' href='/staff-resupply?role=manager'>Schedule Resupply</a>";
        } else {
            resupplyArea = "<p class='bad'>Employees cannot schedule resupplies.</p>";
        }

        String body = """
            <h2>%s Menu</h2>
            <p>You are logged in as: <b>%s</b></p>

            <div class="grid">
                <div class="card">
                    <h3>Customer Accounts</h3>
                    <p>View customer information and spending history.</p>
                    <a class="button" href="/staff-customers?role=%s">View Customers</a>
                </div>

                <div class="card">
                    <h3>Bookings</h3>
                    <p>View location-based ticket bookings.</p>
                    <a class="button" href="/staff-bookings?role=%s">View Bookings</a>
                </div>

                <div class="card">
                    <h3>Payments</h3>
                    <p>View payment records.</p>
                    <a class="button" href="/staff-payments?role=%s">View Payments</a>
                </div>

                <div class="card">
                    <h3>Projectors</h3>
                    <p>View projector condition and status.</p>
                    <a class="button" href="/staff-projectors?role=%s">View Projectors</a>
                </div>

                <div class="card">
                    <h3>Resupply</h3>
                    <p>Only managers can schedule concession resupply.</p>
                    %s
                </div>
            </div>
        """.formatted(
            Auth.displayRole(role),
            Auth.displayRole(role),
            role,
            role,
            role,
            role,
            resupplyArea
        );

        send(ex, layout("Staff Menu", body));
    }

    private static void staffCustomersPage(HttpExchange ex) {
        String role = roleParam(ex);

        if (role == null) {
            notLoggedIn(ex);
            return;
        }

        StringBuilder body = new StringBuilder();

        body.append("""
            <h2>Customer Accounts</h2>
            <p>Logged in as: <b>%s</b></p>
            <a class="button" href="/staff-menu?role=%s">Back to Staff Menu</a>

            <table>
                <tr>
                    <th>Customer ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Date of Birth</th>
                    <th>Total Bookings</th>
                    <th>Total Spent</th>
                </tr>
        """.formatted(Auth.displayRole(role), role));

        try {
            String sql = """
                SELECT c.customer_id,
                       c.first_name,
                       c.last_name,
                       c.email,
                       c.phone_number,
                       c.date_of_birth,
                       COUNT(b.booking_id) AS total_bookings,
                       COALESCE(SUM(b.total_amount), 0) AS total_spent
                FROM customers c
                LEFT JOIN online_bookings b ON c.customer_id = b.customer_id
                GROUP BY c.customer_id, c.first_name, c.last_name, c.email, c.phone_number, c.date_of_birth
                ORDER BY c.customer_id DESC
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                body.append("""
                    <tr>
                        <td>%d</td>
                        <td>%s %s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%d</td>
                        <td>$%.2f</td>
                    </tr>
                """.formatted(
                    rs.getInt("customer_id"),
                    esc(rs.getString("first_name")),
                    esc(rs.getString("last_name")),
                    esc(rs.getString("email")),
                    esc(rs.getString("phone_number")),
                    rs.getDate("date_of_birth"),
                    rs.getInt("total_bookings"),
                    rs.getDouble("total_spent")
                ));
            }

        } catch (Exception e) {
            body.append("<tr><td colspan='7' class='bad'>Error loading customers.</td></tr>");
            e.printStackTrace();
        }

        body.append("</table>");
        send(ex, layout("Customers", body.toString()));
    }

    private static void staffBookingsPage(HttpExchange ex) {
        String role = roleParam(ex);

        if (role == null) {
            notLoggedIn(ex);
            return;
        }

        StringBuilder body = new StringBuilder();

        body.append("""
            <h2>Bookings by Location</h2>
            <p>Logged in as: <b>%s</b></p>
            <a class="button" href="/staff-menu?role=%s">Back to Staff Menu</a>

            <table>
                <tr>
                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Location</th>
                    <th>Movie</th>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Status</th>
                    <th>Total</th>
                </tr>
        """.formatted(Auth.displayRole(role), role));

        try {
            String sql = """
                SELECT b.booking_id,
                       c.first_name,
                       c.last_name,
                       t.theater_name,
                       m.title,
                       s.show_date,
                       s.start_time,
                       b.booking_status,
                       b.total_amount
                FROM online_bookings b
                JOIN customers c ON b.customer_id = c.customer_id
                JOIN showtimes s ON b.showtime_id = s.showtime_id
                JOIN movies m ON s.movie_id = m.movie_id
                JOIN theaters t ON b.theater_id = t.theater_id
                ORDER BY b.booking_id DESC
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                body.append("""
                    <tr>
                        <td>%d</td>
                        <td>%s %s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>$%.2f</td>
                    </tr>
                """.formatted(
                    rs.getInt("booking_id"),
                    esc(rs.getString("first_name")),
                    esc(rs.getString("last_name")),
                    esc(rs.getString("theater_name")),
                    esc(rs.getString("title")),
                    rs.getDate("show_date"),
                    rs.getTime("start_time"),
                    esc(rs.getString("booking_status")),
                    rs.getDouble("total_amount")
                ));
            }

        } catch (Exception e) {
            body.append("<tr><td colspan='8' class='bad'>Error loading bookings.</td></tr>");
            e.printStackTrace();
        }

        body.append("</table>");
        send(ex, layout("Bookings", body.toString()));
    }

    private static void staffPaymentsPage(HttpExchange ex) {
        String role = roleParam(ex);

        if (role == null) {
            notLoggedIn(ex);
            return;
        }

        StringBuilder body = new StringBuilder();

        body.append("""
            <h2>Payments</h2>
            <p>Logged in as: <b>%s</b></p>
            <a class="button" href="/staff-menu?role=%s">Back to Staff Menu</a>

            <table>
                <tr>
                    <th>Payment ID</th>
                    <th>Customer</th>
                    <th>Method</th>
                    <th>Amount</th>
                    <th>Status</th>
                    <th>Transaction Ref</th>
                </tr>
        """.formatted(Auth.displayRole(role), role));

        try {
            String sql = """
                SELECT p.payment_id,
                       c.first_name,
                       c.last_name,
                       p.payment_method,
                       p.amount,
                       p.payment_status,
                       p.transaction_reference
                FROM payments p
                JOIN customers c ON p.customer_id = c.customer_id
                ORDER BY p.payment_id DESC
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                body.append("""
                    <tr>
                        <td>%d</td>
                        <td>%s %s</td>
                        <td>%s</td>
                        <td>$%.2f</td>
                        <td>%s</td>
                        <td>%s</td>
                    </tr>
                """.formatted(
                    rs.getInt("payment_id"),
                    esc(rs.getString("first_name")),
                    esc(rs.getString("last_name")),
                    esc(rs.getString("payment_method")),
                    rs.getDouble("amount"),
                    esc(rs.getString("payment_status")),
                    esc(rs.getString("transaction_reference"))
                ));
            }

        } catch (Exception e) {
            body.append("<tr><td colspan='6' class='bad'>Error loading payments.</td></tr>");
            e.printStackTrace();
        }

        body.append("</table>");
        send(ex, layout("Payments", body.toString()));
    }

    private static void staffProjectorsPage(HttpExchange ex) {
        String role = roleParam(ex);

        if (role == null) {
            notLoggedIn(ex);
            return;
        }

        StringBuilder body = new StringBuilder();

        body.append("""
            <h2>Projector Status</h2>
            <p>Logged in as: <b>%s</b></p>
            <a class="button" href="/staff-menu?role=%s">Back to Staff Menu</a>

            <table>
                <tr>
                    <th>Projector ID</th>
                    <th>Location</th>
                    <th>Auditorium</th>
                    <th>Brand</th>
                    <th>Model</th>
                    <th>Last Service</th>
                    <th>Status</th>
                </tr>
        """.formatted(Auth.displayRole(role), role));

        try {
            String sql = """
                SELECT p.projector_id,
                       t.theater_name,
                       a.auditorium_name,
                       p.projector_brand,
                       p.projector_model,
                       p.last_service_date,
                       p.status
                FROM projectors p
                JOIN auditoriums a ON p.auditorium_id = a.auditorium_id
                JOIN theaters t ON a.theater_id = t.theater_id
                ORDER BY t.theater_name, a.auditorium_name
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                body.append("""
                    <tr>
                        <td>%d</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                    </tr>
                """.formatted(
                    rs.getInt("projector_id"),
                    esc(rs.getString("theater_name")),
                    esc(rs.getString("auditorium_name")),
                    esc(rs.getString("projector_brand")),
                    esc(rs.getString("projector_model")),
                    rs.getDate("last_service_date"),
                    esc(rs.getString("status"))
                ));
            }

        } catch (Exception e) {
            body.append("<tr><td colspan='7' class='bad'>Error loading projectors.</td></tr>");
            e.printStackTrace();
        }

        body.append("</table>");
        send(ex, layout("Projectors", body.toString()));
    }

    private static void staffResupplyPage(HttpExchange ex) {
        String role = roleParam(ex);

        if (role == null) {
            notLoggedIn(ex);
            return;
        }

        if (!Auth.canScheduleResupply(role)) {
            send(ex, layout("Access Denied", """
                <h2 class="bad">Access Denied</h2>
                <p>Employees cannot schedule resupplies. Only managers can use this page.</p>
                <a class="button" href="/staff-menu?role=employee">Back to Employee Menu</a>
            """));
            return;
        }

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = readForm(ex);

            try {
                int inventoryId = Integer.parseInt(form.get("inventoryId"));
                int quantity = Integer.parseInt(form.get("quantity"));
                String notes = form.getOrDefault("notes", "");

                String lookupSql = """
                    SELECT theater_id, supplier_id
                    FROM inventory
                    WHERE inventory_id = ?
                """;

                PreparedStatement lookupStmt = conn().prepareStatement(lookupSql);
                lookupStmt.setInt(1, inventoryId);
                ResultSet lookup = lookupStmt.executeQuery();

                if (!lookup.next()) {
                    send(ex, layout("Resupply Error", """
                        <h2 class="bad">Inventory item not found.</h2>
                        <a class="button" href="/staff-resupply?role=manager">Try Again</a>
                    """));
                    return;
                }

                int theaterId = lookup.getInt("theater_id");
                int supplierId = lookup.getInt("supplier_id");

                String sql = """
                    INSERT INTO resupply_orders
                    (theater_id, inventory_id, supplier_id, requested_quantity, request_date, expected_delivery_date, status, notes)
                    VALUES (?, ?, ?, ?, CURDATE(), CURDATE() + INTERVAL 3 DAY, 'Scheduled', ?)
                """;

                PreparedStatement stmt = conn().prepareStatement(sql);
                stmt.setInt(1, theaterId);
                stmt.setInt(2, inventoryId);

                if (supplierId == 0) {
                    stmt.setNull(3, Types.INTEGER);
                } else {
                    stmt.setInt(3, supplierId);
                }

                stmt.setInt(4, quantity);
                stmt.setString(5, notes);
                stmt.executeUpdate();

                send(ex, layout("Resupply", """
                    <h2 class="ok">Resupply Scheduled</h2>
                    <p>The concession resupply request was saved.</p>
                    <a class="button" href="/staff-resupply?role=manager">Schedule Another</a>
                    <a class="button" href="/staff-menu?role=manager">Back to Manager Menu</a>
                """));
                return;

            } catch (Exception e) {
                e.printStackTrace();
                send(ex, layout("Resupply Error", """
                    <h2 class="bad">Could not schedule resupply.</h2>
                    <p>Check the terminal for the detailed error.</p>
                    <a class="button" href="/staff-resupply?role=manager">Try Again</a>
                """));
                return;
            }
        }

        StringBuilder body = new StringBuilder();

        body.append("""
            <h2>Schedule Concession Resupply</h2>
            <p>Logged in as: <b>Manager</b></p>
            <a class="button" href="/staff-menu?role=manager">Back to Manager Menu</a>

            <form method="post">
                <input type="hidden" name="role" value="manager">

                <label>Inventory Item</label>
                <select name="inventoryId" required>
        """);

        try {
            String sql = """
                SELECT i.inventory_id,
                       f.item_name,
                       t.theater_name,
                       i.quantity_on_hand,
                       i.reorder_level
                FROM inventory i
                JOIN food_drinks f ON i.food_drink_id = f.food_drink_id
                JOIN theaters t ON i.theater_id = t.theater_id
                ORDER BY t.theater_name, f.item_name
            """;

            PreparedStatement stmt = conn().prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                body.append("""
                    <option value="%d">%s - %s - Current Qty: %d - Reorder Level: %d</option>
                """.formatted(
                    rs.getInt("inventory_id"),
                    esc(rs.getString("theater_name")),
                    esc(rs.getString("item_name")),
                    rs.getInt("quantity_on_hand"),
                    rs.getInt("reorder_level")
                ));
            }

        } catch (Exception e) {
            body.append("<option>Error loading inventory</option>");
            e.printStackTrace();
        }

        body.append("""
                </select>

                <label>Requested Quantity</label>
                <input type="number" name="quantity" required>

                <label>Notes</label>
                <input type="text" name="notes">

                <br><br>
                <button type="submit">Schedule Resupply</button>
            </form>
        """);

        send(ex, layout("Resupply", body.toString()));
    }

    private static String roleParam(HttpExchange ex) {
        String role = queryMap(ex).get("role");

        if (Auth.isManager(role) || Auth.isEmployee(role)) {
            return role;
        }

        return null;
    }

    private static void notLoggedIn(HttpExchange ex) {
        send(ex, layout("Login Required", """
            <h2 class="bad">Login Required</h2>
            <p>Please log in as a manager or employee first.</p>
            <a class="button" href="/staff-login">Go to Staff Login</a>
        """));
    }

    private static int intParam(HttpExchange ex, String name, int def) {
        try {
            return Integer.parseInt(queryMap(ex).getOrDefault(name, String.valueOf(def)));
        } catch (Exception e) {
            return def;
        }
    }

    private static Map<String, String> queryMap(HttpExchange ex) {
        return parse(ex.getRequestURI().getRawQuery());
    }

    private static Map<String, String> readForm(HttpExchange ex) {
        try {
            String raw = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            return parse(raw);
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private static Map<String, String> parse(String q) {
        Map<String, String> map = new HashMap<>();

        if (q == null || q.isEmpty()) {
            return map;
        }

        for (String pair : q.split("&")) {
            String[] kv = pair.split("=", 2);

            if (kv.length == 2) {
                map.put(url(kv[0]), url(kv[1]));
            }
        }

        return map;
    }

    private static String url(String s) {
        try {
            return URLDecoder.decode(s, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return s;
        }
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }

        return s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String shortText(String s, int max) {
        if (s == null) {
            return "";
        }

        if (s.length() <= max) {
            return s;
        }

        return s.substring(0, max) + "...";
    }

    private static void redirect(HttpExchange ex, String location) {
        try {
            ex.getResponseHeaders().add("Location", location);
            ex.sendResponseHeaders(302, -1);
            ex.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void send(HttpExchange ex, String html) {
        try {
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

            ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            ex.sendResponseHeaders(200, bytes.length);

            OutputStream output = ex.getResponseBody();
            output.write(bytes);
            output.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
