import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://127.0.0.1:3306/movie_theater_db?useSSL=false&allowPublicKeyRetrieval=true";
            String user = "appuser";
            String password = "Wstes2017!!";

            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.println("Connected to database!");
            return conn;

        } catch (Exception e) {
            System.out.println("Connection FAILED");
            e.printStackTrace();
            return null;
        }
    }
}