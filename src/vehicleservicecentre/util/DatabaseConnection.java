package vehicleservicecentre.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:oracle:thin:@localhost:1521/FREEPDB1";
    private static final String DEFAULT_USER = "C##ragendhu";
    private static final String DEFAULT_PASSWORD = "12345";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            String url = System.getProperty("db.url", DEFAULT_URL);
            String user = System.getProperty("db.user", DEFAULT_USER);
            String password = System.getProperty("db.password", DEFAULT_PASSWORD);
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver not found", e);
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Connection to Oracle Database successful!");
            }
        } catch (SQLException e) {
            System.err.println("Connection failed!");
            e.printStackTrace();
        }
    }
}
