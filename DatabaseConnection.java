import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;


public class DatabaseConnection { 
    private static final String URL = "jdbc:mysql://localhost:3306/chat_app_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root"; 
    private static final String PASSWORD = "root";
    private static Timeline userDeleteTimeline;

    public static Connection getConnection() {
    try {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Connected to database successfully!");
        return conn;
    } catch (SQLException e) {
        System.err.println("Connection Failed! Error: " + e.getMessage());
        e.printStackTrace();
        return null;
    }
}

    //For signup
public static boolean registerUser(String username, String pass) {
    String password = hashPassword(pass);
    String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
    
    try {
        Connection conn = getConnection(); 
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, username); 
        pstmt.setString(2, password); 
        
        pstmt.executeUpdate(); 
        return true; 
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false; 
    }
}

    //For Guest
public static boolean isUsernameExists(String user, String password) {
    String username = (user +"(Guest)");
    String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
    
    try {
        Connection conn = getConnection(); 
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, username); 
        pstmt.setString(2, password); 
        
        pstmt.executeUpdate(); 
        
        userDeleteTimeline = new Timeline(new KeyFrame(Duration.hours(1), event -> {
        new Thread(() -> {
            deleteUserAfterHour(username);
        }).start();
    }));
    userDeleteTimeline.setCycleCount(1);
    userDeleteTimeline.play();
        return true; 
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false; 
    }
}

 
    //For Loggin
    public static boolean validateUser(String username, String pass) {
         String password = hashPassword(pass);
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            java.sql.ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return true; 
            } else {
                return false; 
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
  
    //Get Messages Back
    public static ArrayList<String[]> getAllMessages() {
        ArrayList<String[]> messagesList = new ArrayList<>();
        String sql = "SELECT * FROM messages ORDER BY msg_id ASC"; 
        
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            java.sql.ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String sender = rs.getString("sender_name");
                String text = rs.getString("message_text");
                String time = rs.getString("msg_time");
                
                messagesList.add(new String[]{sender, text, time});
            }
        } catch (SQLException e) {
            System.out.println("error");
            e.printStackTrace();
        }
        return messagesList;
    }
    
    
    //Get all users
    public static java.util.ArrayList<String> getAllUsersFromDB() {
        java.util.ArrayList<String> usersList = new java.util.ArrayList<>();
        String sql = "SELECT username FROM users"; 
        
        try {
            java.sql.Connection conn = getConnection();
            java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
            java.sql.ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                usersList.add(rs.getString("username"));
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
        return usersList;
    }
    
    
    public static void saveMessageObject(Message msg, String time) {
        String sql = "INSERT INTO serialized_messages (message_object, msg_time) VALUES (?, ?)";
        try (java.sql.Connection conn = getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
            oos.writeObject(msg);
            byte[] msgBytes = baos.toByteArray();
            
            pstmt.setBytes(1, msgBytes);
            pstmt.setString(2, time);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
 
    
    //For saving date
    public static java.util.ArrayList<Object[]> getMessageHistory() {
        java.util.ArrayList<Object[]> history = new java.util.ArrayList<>();
        String sql = "SELECT message_object, msg_time FROM serialized_messages ORDER BY id ASC";
        
        try (java.sql.Connection conn = getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                byte[] msgBytes = rs.getBytes("message_object");
                String time = rs.getString("msg_time");
                
                java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(msgBytes);
                java.io.ObjectInputStream ois = new java.io.ObjectInputStream(bais);
                Message msg = (Message) ois.readObject();
                
                history.add(new Object[]{msg, time});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return history;
    }
    
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0'); 
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    
    //For guest
    private static void deleteUserAfterHour   (String username) {
        String deleteSql = "DELETE FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
            
            pstmt.setString(1, username);
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}