package com.bank.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a User in the system.
 * Demonstrates clean encapsulation.
 */
public class User {
    private long userId;
    private String username;
    private String hashedPassword;
    private Role role;
    private LocalDateTime createdAt;

    // Full constructor for loading from DB/CSV
    public User(long userId, String username, String hashedPassword, Role role, LocalDateTime createdAt) {
        this.userId = userId;
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Constructor for new registrations (auto-sets creation date)
    public User(long userId, String username, String hashedPassword, Role role) {
        this(userId, username, hashedPassword, role, LocalDateTime.now());
    }

    // Getters and Setters (Encapsulation)
    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", createdAt=" + createdAt +
                '}';
    }
}
