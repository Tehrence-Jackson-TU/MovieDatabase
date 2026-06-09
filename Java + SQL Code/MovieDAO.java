import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class MovieDAO {

    public static void getAllMovies() {

        try {
            Connection conn = DatabaseConnection.getConnection();

            // SQL query
            String sql = "SELECT movie_id, title FROM movies";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("Movies:");

            while (rs.next()) {
                int id = rs.getInt("movie_id");
                String title = rs.getString("title");

                System.out.println(id + " - " + title);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}