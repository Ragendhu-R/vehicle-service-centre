package vehicleservicecentre.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import vehicleservicecentre.model.User;
import vehicleservicecentre.util.DatabaseConnection;

public class UserDAO {

    /**
     * Authenticate against Customer table (which now holds both customer and service accounts).
     * Returns a User object containing id, username and userType if credentials match.
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT customer_id, username, password, user_type FROM Customer WHERE username = ? AND password = ? AND user_type IN ('CUSTOMER','SERVICE')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("customer_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("user_type")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
