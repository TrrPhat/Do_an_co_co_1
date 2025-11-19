package com.drivingapp.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity class representing a user in the system
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String passwordHash;
    private String email;
    private String fullName;
    private boolean active;
    private LocalDateTime createdAt;
    
    /**
     * Default constructor
     */
    public User() {
        this.active = true;
    }
    
    /**
     * Constructor with essential fields
     * @param username Username
     * @param email Email address
     * @param password Hashed password
     */
    public User(String username, String email, String password) {
        this();
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    /**
     * Full constructor
     * @param id User ID
     * @param username Username
     * @param email Email address
     * @param password Hashed password
     * @param fullName Full name
     */
    public User(int id, String username, String email, String fullName) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.active = true;
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Validate if username meets requirements
     * @return true if valid, false otherwise
     */
    public boolean isValidUsername() {
        return username != null && username.length() >= 3 && username.length() <= 50;
    }
    
    /**
     * Validate if email meets requirements
     * @return true if valid, false otherwise
     */
    public boolean isValidEmail() {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    /**
     * Validate all required fields
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return isValidUsername() && isValidEmail() && password != null && !password.isEmpty();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", active=" + active +
                '}';
    }
} 