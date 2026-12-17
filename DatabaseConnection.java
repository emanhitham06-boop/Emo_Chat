import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/chat_app_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Connection Failed! Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static boolean registerUser(String username, String pass) {
        String password = hashPassword(pass);
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isUsernameExists(String user, String password) {
        String username = user + "(Guest)";
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean validateUser(String username, String pass) {
        String password = hashPassword(pass);
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<String> getAllUsersFromDB() {
        ArrayList<String> usersList = new ArrayList<>();
        String sql = "SELECT username FROM users";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                usersList.add(rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return usersList;
    }

    public static void saveMessageObject(Message msg, String time) {
        String sql = "INSERT INTO messages (sender_username, recipient_username, chat_type, msg_type, text_content, file_data, file_name, is_read, sent_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, msg.getSender());
            pstmt.setString(2, msg.getRecipient());
            pstmt.setString(3, msg.getChatType());
            pstmt.setBoolean(8, false);
            pstmt.setString(9, time);

            if (msg instanceof TextMessage tm) {
                pstmt.setString(4, "TEXT");
                pstmt.setString(5, tm.getText());
                pstmt.setNull(6, Types.BLOB);
                pstmt.setNull(7, Types.VARCHAR);
            } else if (msg instanceof ImageMessage im) {
                pstmt.setString(4, "IMAGE");
                pstmt.setNull(5, Types.VARCHAR);
                pstmt.setBytes(6, im.getFileData());
                pstmt.setString(7, im.getFileName());
            } else if (msg instanceof FileMessage fm) {
                pstmt.setString(4, "FILE");
                pstmt.setNull(5, Types.VARCHAR);
                pstmt.setBytes(6, fm.getFileData());
                pstmt.setString(7, fm.getFileName());
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Object[]> getMessageHistory() {
        ArrayList<Object[]> history = new ArrayList<>();
        String sql = "SELECT sender_username, recipient_username, chat_type, msg_type, text_content, file_data, file_name, sent_at FROM messages ORDER BY msg_id ASC";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String sender = rs.getString("sender_username");
                String recipient = rs.getString("recipient_username");
                String chatType = rs.getString("chat_type");
                String msgType = rs.getString("msg_type");
                String textContent = rs.getString("text_content");
                byte[] fileData = rs.getBytes("file_data");
                String fileName = rs.getString("file_name");
                String time = rs.getString("sent_at");

                Message msg = null;
                if ("TEXT".equals(msgType)) {
                    msg = new TextMessage(sender, chatType, recipient, textContent);
                } else if ("IMAGE".equals(msgType)) {
                    msg = new ImageMessage(sender, chatType, recipient, fileData, fileName);
                } else if ("FILE".equals(msgType)) {
                    msg = new FileMessage(sender, chatType, recipient, fileData, fileName);
                }
                if (msg != null) history.add(new Object[]{msg, time});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    // Add or update friendship state: 2 = Pending, 1 = Friends, 0 = Cancelled/Deleted
    public static boolean setFriendshipState(String sender, String receiver, int state) {
        String sql = "INSERT INTO friendships (sender_username, receiver_username, state) "
                   + "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE state = VALUES(state)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sender);
            pstmt.setString(2, receiver);
            pstmt.setInt(3, state);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void removeFriendshipBothWays(String userA, String userB) {
        String sql = "UPDATE friendships SET state = 0 WHERE "
                   + "(sender_username = ? AND receiver_username = ?) OR "
                   + "(sender_username = ? AND receiver_username = ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userA);
            pstmt.setString(2, userB);
            pstmt.setString(3, userB);
            pstmt.setString(4, userA);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Object[]> getAllFriendships() {
        ArrayList<Object[]> list = new ArrayList<>();
        String sql = "SELECT sender_username, receiver_username, state FROM friendships WHERE state IN (1, 2)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("sender_username"),
                    rs.getString("receiver_username"),
                    rs.getInt("state")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static void deleteExpiredGuests() {
        String sql = "DELETE FROM users WHERE username LIKE '%(Guest)' AND created_at <= NOW() - INTERVAL 1 HOUR";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int rowsDeleted = pstmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("Deleted " + rowsDeleted + " expired guest(s).");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}