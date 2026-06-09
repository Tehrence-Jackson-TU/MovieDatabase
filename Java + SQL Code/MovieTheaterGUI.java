import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MovieTheaterGUI extends JFrame {

    private String currentRole;

    private JTable moviesTable;
    private JTable showtimesTable;
    private JTable customersTable;
    private JTable bookingsTable;
    private JTable paymentsTable;
    private JTable projectorsTable;
    private JTable inventoryTable;

    private JTextField resupplyInventoryIdField;
    private JTextField resupplyQuantityField;
    private JTextField resupplyNotesField;

    public MovieTheaterGUI(String role) {
        this.currentRole = role;

        setTitle("Starlight Circuit Cinemas GUI - " + Auth.displayRole(role));
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Movies", moviesPanel());
        tabs.addTab("Showtimes", showtimesPanel());
        tabs.addTab("Customers", customersPanel());
        tabs.addTab("Bookings", bookingsPanel());
        tabs.addTab("Payments", paymentsPanel());
        tabs.addTab("Projectors", projectorsPanel());

        if (Auth.isManager(currentRole)) {
            tabs.addTab("Resupply", resupplyPanel());
        }

        add(tabs);

        loadMovies();
        loadShowtimes();
        loadCustomers();
        loadBookings();
        loadPayments();
        loadProjectors();

        if (Auth.isManager(currentRole)) {
            loadInventory();
        }
    }

    public static void startGUI() {
        showLoginWindow();
    }

    private static void showLoginWindow() {
        JFrame loginFrame = new JFrame("Starlight Circuit Cinemas - GUI Login");
        loginFrame.setSize(400, 260);
        loginFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Manager:"));
        panel.add(new JLabel("manager / manager123"));

        panel.add(new JLabel("Employee:"));
        panel.add(new JLabel("employee / employee123"));

        panel.add(new JLabel(""));
        panel.add(loginButton);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            String role = Auth.login(username, password);

            if (role == null) {
                JOptionPane.showMessageDialog(loginFrame, "Invalid login.");
                return;
            }

            loginFrame.dispose();

            MovieTheaterGUI gui = new MovieTheaterGUI(role);
            gui.setVisible(true);
        });

        loginFrame.add(panel);
        loginFrame.setVisible(true);
    }

    private Connection conn() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    private JPanel moviesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        moviesTable = new JTable();

        JButton refresh = new JButton("Refresh Movies");
        refresh.addActionListener(e -> loadMovies());

        panel.add(new JScrollPane(moviesTable), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadMovies() {
        try {
            Connection c = conn();

            String sql = """
                SELECT movie_id, title, rating, runtime_minutes
                FROM movies
                ORDER BY movie_id
            """;

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Movie ID");
            model.addColumn("Title");
            model.addColumn("Rating");
            model.addColumn("Runtime Minutes");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getString("rating"),
                        rs.getInt("runtime_minutes")
                });
            }

            moviesTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading movies.");
            e.printStackTrace();
        }
    }

    private JPanel showtimesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        showtimesTable = new JTable();

        JButton refresh = new JButton("Refresh Showtimes");
        refresh.addActionListener(e -> loadShowtimes());

        panel.add(new JScrollPane(showtimesTable), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadShowtimes() {
        try {
            Connection c = conn();

            String sql = """
                SELECT s.showtime_id,
                       t.theater_name,
                       m.title,
                       a.auditorium_name,
                       s.show_date,
                       s.start_time,
                       s.format_type,
                       s.base_ticket_price
                FROM showtimes s
                JOIN movies m ON s.movie_id = m.movie_id
                JOIN auditoriums a ON s.auditorium_id = a.auditorium_id
                JOIN theaters t ON a.theater_id = t.theater_id
                WHERE s.show_date >= CURDATE()
                ORDER BY s.show_date, s.start_time
            """;

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Showtime ID");
            model.addColumn("Location");
            model.addColumn("Movie");
            model.addColumn("Auditorium");
            model.addColumn("Date");
            model.addColumn("Start Time");
            model.addColumn("Format");
            model.addColumn("Price");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("showtime_id"),
                        rs.getString("theater_name"),
                        rs.getString("title"),
                        rs.getString("auditorium_name"),
                        rs.getDate("show_date"),
                        rs.getTime("start_time"),
                        rs.getString("format_type"),
                        rs.getDouble("base_ticket_price")
                });
            }

            showtimesTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading showtimes.");
            e.printStackTrace();
        }
    }

    private JPanel customersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        customersTable = new JTable();

        JButton refresh = new JButton("Refresh Customers");
        refresh.addActionListener(e -> loadCustomers());

        panel.add(new JScrollPane(customersTable), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadCustomers() {
        try {
            Connection c = conn();

            String sql = """
                SELECT customer_id, first_name, last_name, email, phone_number, date_of_birth
                FROM customers
                ORDER BY customer_id DESC
            """;

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Customer ID");
            model.addColumn("First Name");
            model.addColumn("Last Name");
            model.addColumn("Email");
            model.addColumn("Phone");
            model.addColumn("Date of Birth");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("phone_number"),
                        rs.getDate("date_of_birth")
                });
            }

            customersTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading customers.");
            e.printStackTrace();
        }
    }

    private JPanel bookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        bookingsTable = new JTable();

        JButton refresh = new JButton("Refresh Bookings");
        refresh.addActionListener(e -> loadBookings());

        panel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadBookings() {
        try {
            Connection c = conn();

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

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Booking ID");
            model.addColumn("Customer");
            model.addColumn("Location");
            model.addColumn("Movie");
            model.addColumn("Date");
            model.addColumn("Time");
            model.addColumn("Status");
            model.addColumn("Total");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getString("first_name") + " " + rs.getString("last_name"),
                        rs.getString("theater_name"),
                        rs.getString("title"),
                        rs.getDate("show_date"),
                        rs.getTime("start_time"),
                        rs.getString("booking_status"),
                        rs.getDouble("total_amount")
                });
            }

            bookingsTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading bookings.");
            e.printStackTrace();
        }
    }

    private JPanel paymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        paymentsTable = new JTable();

        JButton refresh = new JButton("Refresh Payments");
        refresh.addActionListener(e -> loadPayments());

        panel.add(new JScrollPane(paymentsTable), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadPayments() {
        try {
            Connection c = conn();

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

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Payment ID");
            model.addColumn("Customer");
            model.addColumn("Method");
            model.addColumn("Amount");
            model.addColumn("Status");
            model.addColumn("Transaction Reference");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("payment_id"),
                        rs.getString("first_name") + " " + rs.getString("last_name"),
                        rs.getString("payment_method"),
                        rs.getDouble("amount"),
                        rs.getString("payment_status"),
                        rs.getString("transaction_reference")
                });
            }

            paymentsTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading payments.");
            e.printStackTrace();
        }
    }

    private JPanel projectorsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        projectorsTable = new JTable();

        JButton refresh = new JButton("Refresh Projectors");
        refresh.addActionListener(e -> loadProjectors());

        panel.add(new JScrollPane(projectorsTable), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadProjectors() {
        try {
            Connection c = conn();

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

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Projector ID");
            model.addColumn("Location");
            model.addColumn("Auditorium");
            model.addColumn("Brand");
            model.addColumn("Model");
            model.addColumn("Last Service");
            model.addColumn("Status");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("projector_id"),
                        rs.getString("theater_name"),
                        rs.getString("auditorium_name"),
                        rs.getString("projector_brand"),
                        rs.getString("projector_model"),
                        rs.getDate("last_service_date"),
                        rs.getString("status")
                });
            }

            projectorsTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading projectors.");
            e.printStackTrace();
        }
    }

    private JPanel resupplyPanel() {
        JPanel main = new JPanel(new BorderLayout());

        inventoryTable = new JTable();

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        resupplyInventoryIdField = new JTextField();
        resupplyQuantityField = new JTextField();
        resupplyNotesField = new JTextField();

        JButton scheduleButton = new JButton("Schedule Resupply");
        JButton refreshButton = new JButton("Refresh Inventory");

        form.add(new JLabel("Inventory ID:"));
        form.add(resupplyInventoryIdField);

        form.add(new JLabel("Requested Quantity:"));
        form.add(resupplyQuantityField);

        form.add(new JLabel("Notes:"));
        form.add(resupplyNotesField);

        form.add(refreshButton);
        form.add(scheduleButton);

        refreshButton.addActionListener(e -> loadInventory());
        scheduleButton.addActionListener(e -> scheduleResupply());

        main.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        main.add(form, BorderLayout.SOUTH);

        return main;
    }

    private void loadInventory() {
        try {
            Connection c = conn();

            String sql = """
                SELECT i.inventory_id,
                       t.theater_name,
                       f.item_name,
                       i.quantity_on_hand,
                       i.reorder_level
                FROM inventory i
                JOIN theaters t ON i.theater_id = t.theater_id
                JOIN food_drinks f ON i.food_drink_id = f.food_drink_id
                ORDER BY t.theater_name, f.item_name
            """;

            PreparedStatement stmt = c.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Inventory ID");
            model.addColumn("Location");
            model.addColumn("Item");
            model.addColumn("Quantity");
            model.addColumn("Reorder Level");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("inventory_id"),
                        rs.getString("theater_name"),
                        rs.getString("item_name"),
                        rs.getInt("quantity_on_hand"),
                        rs.getInt("reorder_level")
                });
            }

            inventoryTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading inventory.");
            e.printStackTrace();
        }
    }

    private void scheduleResupply() {
        if (!Auth.canScheduleResupply(currentRole)) {
            JOptionPane.showMessageDialog(this, "Employees cannot schedule resupplies.");
            return;
        }

        try {
            int inventoryId = Integer.parseInt(resupplyInventoryIdField.getText());
            int quantity = Integer.parseInt(resupplyQuantityField.getText());
            String notes = resupplyNotesField.getText();

            Connection c = conn();

            String lookupSql = """
                SELECT theater_id, supplier_id
                FROM inventory
                WHERE inventory_id = ?
            """;

            PreparedStatement lookupStmt = c.prepareStatement(lookupSql);
            lookupStmt.setInt(1, inventoryId);
            ResultSet lookup = lookupStmt.executeQuery();

            if (!lookup.next()) {
                JOptionPane.showMessageDialog(this, "Inventory item not found.");
                return;
            }

            int theaterId = lookup.getInt("theater_id");
            int supplierId = lookup.getInt("supplier_id");

            String sql = """
                INSERT INTO resupply_orders
                (theater_id, inventory_id, supplier_id, requested_quantity, request_date, expected_delivery_date, status, notes)
                VALUES (?, ?, ?, ?, CURDATE(), CURDATE() + INTERVAL 3 DAY, 'Scheduled', ?)
            """;

            PreparedStatement stmt = c.prepareStatement(sql);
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

            JOptionPane.showMessageDialog(this, "Resupply scheduled.");

            resupplyInventoryIdField.setText("");
            resupplyQuantityField.setText("");
            resupplyNotesField.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error scheduling resupply.");
            e.printStackTrace();
        }
    }
}
