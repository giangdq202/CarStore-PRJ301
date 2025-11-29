package com.carstore.repository;

import com.carstore.config.Database;
import com.carstore.model.Order;
import com.carstore.model.Order.OrderItem;
import com.carstore.model.Order.Status;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Order Repository - CRUD operations
 */
public class OrderRepository {
    
    private final ProductRepository productRepo = new ProductRepository();
    private final UserRepository userRepo = new UserRepository();
    
    /**
     * Tìm order theo ID
     */
    public Optional<Order> findById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Order order = mapRow(rs);
                order.setItems(findOrderItems(conn, id));
                // Load user
                userRepo.findById(order.getUserId()).ifPresent(order::setUser);
                return Optional.of(order);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return Optional.empty();
    }
    
    /**
     * Lấy orders theo user
     */
    public List<Order> findByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Order order = mapRow(rs);
                order.setItems(findOrderItems(conn, order.getId()));
                // Load user
                userRepo.findById(order.getUserId()).ifPresent(order::setUser);
                orders.add(order);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return orders;
    }
    
    /**
     * Lấy tất cả orders
     */
    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Order order = mapRow(rs);
                order.setItems(findOrderItems(conn, order.getId()));
                // Load user
                userRepo.findById(order.getUserId()).ifPresent(order::setUser);
                orders.add(order);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return orders;
    }
    
    /**
     * Tạo order mới
     */
    public Order save(Order order) {
        String sqlOrder = "INSERT INTO orders (user_id, total_amount, status, created_at) VALUES (?, ?, ?, datetime('now'))";
        String sqlItem = "INSERT INTO order_items (order_id, product_id, product_name, quantity, price) VALUES (?, ?, ?, ?, ?)";
        String sqlLastId = "SELECT last_insert_rowid()";
        
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // Insert order
                try (PreparedStatement stmt = conn.prepareStatement(sqlOrder)) {
                    stmt.setInt(1, order.getUserId());
                    stmt.setBigDecimal(2, order.getTotalAmount());
                    stmt.setString(3, order.getStatus().name());
                    stmt.executeUpdate();
                }
                
                // Get last inserted ID (SQLite specific)
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sqlLastId)) {
                    if (rs.next()) {
                        order.setId(rs.getInt(1));
                    }
                }
                
                // Insert order items
                try (PreparedStatement stmt = conn.prepareStatement(sqlItem)) {
                    for (OrderItem item : order.getItems()) {
                        stmt.setInt(1, order.getId());
                        stmt.setInt(2, item.getProductId());
                        stmt.setString(3, item.getProductName());
                        stmt.setInt(4, item.getQuantity());
                        stmt.setBigDecimal(5, item.getPrice());
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
                
                conn.commit();
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return order;
    }
    
    /**
     * Cập nhật trạng thái order
     */
    public boolean updateStatus(int orderId, Status status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            stmt.setInt(2, orderId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Lấy order items
     */
    private List<OrderItem> findOrderItems(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getInt("id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setPrice(rs.getBigDecimal("price"));
                
                // Load product (optional - may be deleted)
                productRepo.findById(item.getProductId()).ifPresent(item::setProduct);
                
                items.add(item);
            }
        }
        
        return items;
    }
    
    /**
     * Map ResultSet to Order
     */
    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(Status.valueOf(rs.getString("status")));
        
        // Parse created_at (SQLite stores as text)
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null && !createdAtStr.isEmpty()) {
            try {
                // SQLite datetime format: "yyyy-MM-dd HH:mm:ss"
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                order.setCreatedAt(LocalDateTime.parse(createdAtStr, formatter));
            } catch (Exception e) {
                // Fallback to now if parse fails
                order.setCreatedAt(LocalDateTime.now());
            }
        }
        
        return order;
    }
}
