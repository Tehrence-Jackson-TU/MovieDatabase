import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("\n=== Starlight Circuit Cinemas ===");
            System.out.println("1. Customer Menu");
            System.out.println("2. Console Manager Menu");
            System.out.println("3. Start Web Server");
            System.out.println("4. Start Swing GUI");
            System.out.println("5. Exit");

            System.out.print("Choose option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                customerMenu(scanner);
            }
            else if (choice == 2) {
                managerMenu(scanner);
            }
            else if (choice == 3) {
                WebServer.startServer();
            }
            else if (choice == 4) {
                MovieTheaterGUI.startGUI();
            }
            else if (choice == 5) {
                System.out.println("Goodbye!");
                break;
            }
            else {
                System.out.println("Invalid option.");
            }
        }
    }

    public static void customerMenu(Scanner scanner) {

        while (true) {

            System.out.println("\n=== Customer Menu ===");
            System.out.println("1. View Movies");
            System.out.println("2. View Showtimes");
            System.out.println("3. Add Customer");
            System.out.println("4. Book Ticket");
            System.out.println("5. Back");

            System.out.print("Choose option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                MovieDAO.getAllMovies();
            }
            else if (choice == 2) {
                BookingDAO.viewShowtimes();
            }
            else if (choice == 3) {
                CustomerDAO.addCustomer();
            }
            else if (choice == 4) {
                BookingDAO.bookTicket();
            }
            else if (choice == 5) {
                break;
            }
            else {
                System.out.println("Invalid option.");
            }
        }
    }

    public static void managerMenu(Scanner scanner) {

        while (true) {

            System.out.println("\n=== Console Manager Menu ===");
            System.out.println("1. View Customers");
            System.out.println("2. View Bookings");
            System.out.println("3. View Payments");
            System.out.println("4. Back");

            System.out.print("Choose option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                CustomerDAO.viewCustomers();
            }
            else if (choice == 2) {
                BookingDAO.viewBookings();
            }
            else if (choice == 3) {
                PaymentDAO.viewPayments();
            }
            else if (choice == 4) {
                break;
            }
            else {
                System.out.println("Invalid option.");
            }
        }
    }
}
