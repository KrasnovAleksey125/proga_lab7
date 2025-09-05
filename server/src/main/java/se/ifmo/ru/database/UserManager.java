package se.ifmo.ru.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserManager {
    private static final Logger logger = LoggerFactory.getLogger(UserManager.class);
    
    public static class User {
        private final int id;
        private final String username;
        
        public User(int id, String username) {
            this.id = id;
            this.username = username;
        }
        
        public int getId() {
            return id;
        }
        
        public String getUsername() {
            return username;
        }
    }
    
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-384");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("SHA-384 algorithm not available", e);
            throw new RuntimeException("Hashing algorithm not available", e);
        }
    }
    
    public static boolean registerUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return false;
        }
        
        String hashedPassword = hashPassword(password);
        
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, username.trim());
                stmt.setString(2, hashedPassword);
                stmt.executeUpdate();
                logger.info("User registered successfully: {}", username);
                return true;
            }
        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate key")) {
                logger.warn("User already exists: {}", username);
            } else {
                logger.error("Error registering user: {}", username, e);
            }
            return false;
        }
    }
    
    public static User authenticateUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return null;
        }
        
        String hashedPassword = hashPassword(password);
        
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "SELECT id, username FROM users WHERE username = ? AND password_hash = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, username.trim());
                stmt.setString(2, hashedPassword);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        User user = new User(rs.getInt("id"), rs.getString("username"));
                        logger.info("User authenticated successfully: {}", username);
                        return user;
                    } else {
                        logger.warn("Authentication failed for user: {}", username);
                        return null;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error authenticating user: {}", username, e);
            return null;
        }
    }
    
    public static User getUserById(int userId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "SELECT id, username FROM users WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return new User(rs.getInt("id"), rs.getString("username"));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting user by ID: {}", userId, e);
        }
        return null;
    }
}
