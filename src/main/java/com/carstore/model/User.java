package com.carstore.model;

import java.time.LocalDateTime;

/**
 * User Entity
 */
public class User {
    
    public enum Role {
        ADMIN, MANAGER, CUSTOMER
    }
    
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;
    
    public User() {
        this.role = Role.CUSTOMER;
        this.active = true;
    }
    
    public User(String username, String password, String fullName, Role role) {
        this();
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }
    
    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public boolean isAdmin() { return role == Role.ADMIN; }
    public boolean isManager() { return role == Role.MANAGER || role == Role.ADMIN; }
}
