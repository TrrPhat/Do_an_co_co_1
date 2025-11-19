package com.drivingapp.service;

import com.drivingapp.config.DatabaseConnection;
import com.drivingapp.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.time.LocalDateTime;

public class UserService {
    public User authenticate(String usernameOrEmail, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE (username = ? OR email = ?) AND is_active = true";
        
        try (Connection conn = DatabaseConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usernameOrEmail);
            stmt.setString(2, usernameOrEmail);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    
                    if (BCrypt.checkpw(password, storedHash)) {
                        User user = new User();
                        user.setId(rs.getInt("id"));
                        user.setUsername(rs.getString("username"));
                        user.setEmail(rs.getString("email"));
                        user.setFullName(rs.getString("full_name"));
                        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                        user.setActive(rs.getBoolean("is_active"));
                        return user;
                    }
                }
            }
        }
        return null;
    }
    
    public User register(String username, String email, String password, String fullName) throws SQLException {
        if (isUserExists(username, email)) {
            throw new SQLException("Username or email already exists");
        }
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getDataSource().getConnection();
            conn.setAutoCommit(false);
            
            String userSql = "INSERT INTO users (username, email, password_hash, full_name, created_at, is_active) VALUES (?, ?, ?, ?, ?, true)";
            User user;
            
            try (PreparedStatement stmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
                
                stmt.setString(1, username);
                stmt.setString(2, email);
                stmt.setString(3, hashedPassword);
                stmt.setString(4, fullName);
                stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                
                int affectedRows = stmt.executeUpdate();
                
                if (affectedRows == 0) {
                    throw new SQLException("Creating user failed, no rows affected.");
                }
                
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user = new User();
                        user.setId(generatedKeys.getInt(1));
                        user.setUsername(username);
                        user.setEmail(email);
                        user.setFullName(fullName);
                        user.setCreatedAt(LocalDateTime.now());
                        user.setActive(true);
                    } else {
                        throw new SQLException("Creating user failed, no ID obtained.");
                    }
                }
            }
            
            String statsSql = "INSERT INTO user_stats (user_id, total_tests, total_correct, total_questions, study_time_minutes, current_streak, best_streak, last_study_date) VALUES (?, 0, 0, 0, 0, 0, 0, NULL)";
            
            try (PreparedStatement stmt = conn.prepareStatement(statsSql)) {
                stmt.setInt(1, user.getId());
                stmt.executeUpdate();
            }
            
            conn.commit();
            return user;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw ex;
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw e;
                }
            }
        }
    }
    
    private boolean isUserExists(String username, String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?";
        
        try (Connection conn = DatabaseConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public void updateDefaultUserPassword() throws SQLException {
        String defaultPassword = "default";
        String hashedPassword = BCrypt.hashpw(defaultPassword, BCrypt.gensalt());
        
        String sql = "UPDATE users SET password_hash = ? WHERE username = 'default_user'";
        
        try (Connection conn = DatabaseConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, hashedPassword);
            stmt.executeUpdate();
        }
    }
} 