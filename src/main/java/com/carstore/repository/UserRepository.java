package com.carstore.repository;

import com.carstore.config.Database;
import com.carstore.model.User;
import com.carstore.model.User.Role;
import com.carstore.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * User Repository - CRUD operations
 */
public class UserRepository {
    
    private static final Logger log = LoggerFactory.getLogger(UserRepository.class);
    
    /**
     * Login - verify username and password
     */
    public Optional<User> login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND status = 1";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = mapRow(rs);
                // Verify password with BCrypt
                if (PasswordUtil.verify(password, user.getPassword())) {
                    log.info("User {} logged in successfully", username);
                    return Optional.of(user);
                }
            }
            
            log.warn("Failed login attempt for username: {}", username);
        } catch (SQLException e) {
            log.error("Error during login for user: {}", username, e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Tìm user theo ID
     */
    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error finding user by id: {}", id, e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Tìm user theo username
     */
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error finding user by username: {}", username, e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Check if username exists
     */
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
    
    /**
     * Lấy tất cả users
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error fetching all users", e);
        }
        
        return users;
    }
    
    /**
     * Lấy users theo role
     */
    public List<User> findByRole(Role role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND status = 1 ORDER BY id";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error finding users by role: {}", role, e);
        }
        
        return users;
    }
    
    /**
     * Tạo user mới (password will be hashed)
     */
    public User save(User user) {
        String sql = "INSERT INTO users (username, password, full_name, email, role, created_at) VALUES (?, ?, ?, ?, ?, datetime('now'))";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, PasswordUtil.hash(user.getPassword())); // Hash password
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getRole().name());
            
            stmt.executeUpdate();
            
            // SQLite: get last inserted id
            try (Statement idStmt = conn.createStatement();
                 ResultSet rs = idStmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            
            log.info("Created new user: {}", user.getUsername());
        } catch (SQLException e) {
            log.error("Error creating user: {}", user.getUsername(), e);
        }
        
        return user;
    }
    
    /**
     * Cập nhật user
     */
    public boolean update(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ?, status = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setInt(3, user.isActive() ? 1 : 0);
            stmt.setInt(4, user.getId());
            
            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                log.info("Updated user: {}", user.getUsername());
            }
            return updated;
            
        } catch (SQLException e) {
            log.error("Error updating user: {}", user.getId(), e);
        }
        
        return false;
    }
    
    /**
     * Update password
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, PasswordUtil.hash(newPassword));
            stmt.setInt(2, userId);
            
            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                log.info("Password updated for user id: {}", userId);
            }
            return updated;
            
        } catch (SQLException e) {
            log.error("Error updating password for user: {}", userId, e);
        }
        
        return false;
    }
    
    /**
     * Xóa user (soft delete)
     */
    public boolean delete(int id) {
        String sql = "UPDATE users SET status = 0 WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            boolean deleted = stmt.executeUpdate() > 0;
            if (deleted) {
                log.info("Soft deleted user id: {}", id);
            }
            return deleted;
            
        } catch (SQLException e) {
            log.error("Error deleting user: {}", id, e);
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to User
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setActive(rs.getInt("status") == 1);
        return user;
    }
}
