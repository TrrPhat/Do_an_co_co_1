package com.drivingapp.service;

import com.drivingapp.config.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class ProfileService {
    public boolean updateProfile(int userId, String email, String fullName) throws SQLException {
        if (userId <= 0) {
            throw new SQLException("Invalid user ID");
        }
        
        String sql = "UPDATE users SET email = ?, full_name = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            stmt.setString(2, fullName);
            stmt.setInt(3, userId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    public boolean changePassword(int userId, String currentPassword, String newPassword) throws SQLException {
        if (userId <= 0) {
            throw new SQLException("Invalid user ID");
        }
        
        String checkSql = "SELECT password_hash FROM users WHERE id = ?";
        String updateSql = "UPDATE users SET password_hash = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getDataSource().getConnection()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, userId);
                
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password_hash");
                        
                        if (!storedHash.startsWith("$2a$") && !storedHash.startsWith("$2b$") && !storedHash.startsWith("$2y$")) {
                            if (currentPassword.equals(storedHash)) {
                                // Password matches plain text, proceed with update
                            } else {
                                return false;
                            }
                        } else {
                            if (!BCrypt.checkpw(currentPassword, storedHash)) {
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            }
            
            String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newHash);
                updateStmt.setInt(2, userId);
                
                int rowsAffected = updateStmt.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }
    
    public boolean isEmailTaken(int userId, String email) throws SQLException {
        if (userId <= 0) {
            throw new SQLException("Invalid user ID");
        }
        
        String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND id != ?";
        
        try (Connection conn = DatabaseConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            stmt.setInt(2, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count > 0;
                }
            }
        }
        return false;
    }
} 