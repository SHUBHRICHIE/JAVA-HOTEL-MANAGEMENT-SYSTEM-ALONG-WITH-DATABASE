import java.sql.*;

public class DBConnection {

    public static Connection getConnection()
            throws SQLException {

        String url =
                "jdbc:mysql://localhost:3306/hotel_management";

        String username = "yourusername";
        String password = "yourpassword";

        return DriverManager.getConnection(
                url, username, password
        );
    }
}
