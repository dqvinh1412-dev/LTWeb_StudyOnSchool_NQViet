package murach.data;

import murach.business.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDB {

    public static boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM email_subscribers WHERE email = ?";
        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static int insert(User user, String ip) throws SQLException {
        String sql = "INSERT INTO email_subscribers (first_name, last_name, email, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            ps.setString(4, ip);

            return ps.executeUpdate();
        }
    }
}
