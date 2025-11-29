package com.carstore.repository;

import com.carstore.config.Database;
import com.carstore.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Product Repository - CRUD operations with pagination
 */
public class ProductRepository {
    
    private static final Logger log = LoggerFactory.getLogger(ProductRepository.class);
    private static final int DEFAULT_PAGE_SIZE = 8;
    
    /**
     * Tìm product theo ID
     */
    public Optional<Product> findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error finding product by id: {}", id, e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Lấy tất cả products đang active
     */
    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 1 ORDER BY id";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error fetching all products", e);
        }
        
        return products;
    }
    
    /**
     * Pagination - Get products by page
     */
    public List<Product> findAllPaginated(int page, int pageSize) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 1 ORDER BY id LIMIT ? OFFSET ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, pageSize);
            stmt.setInt(2, (page - 1) * pageSize);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error fetching paginated products", e);
        }
        
        return products;
    }
    
    /**
     * Count total active products
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM products WHERE status = 1";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            log.error("Error counting products", e);
        }
        
        return 0;
    }
    
    /**
     * Tìm kiếm theo tên
     */
    public List<Product> search(String keyword) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 1 AND (name LIKE ? OR description LIKE ?) ORDER BY id";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchTerm = "%" + keyword + "%";
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error searching products: {}", keyword, e);
        }
        
        return products;
    }
    
    /**
     * Search with pagination
     */
    public List<Product> searchPaginated(String keyword, int page, int pageSize) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 1 AND (name LIKE ? OR description LIKE ?) ORDER BY id LIMIT ? OFFSET ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchTerm = "%" + keyword + "%";
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setInt(3, pageSize);
            stmt.setInt(4, (page - 1) * pageSize);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error searching paginated products: {}", keyword, e);
        }
        
        return products;
    }
    
    /**
     * Count search results
     */
    public int countSearch(String keyword) {
        String sql = "SELECT COUNT(*) FROM products WHERE status = 1 AND (name LIKE ? OR description LIKE ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchTerm = "%" + keyword + "%";
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            log.error("Error counting search results: {}", keyword, e);
        }
        
        return 0;
    }
    
    /**
     * Find products by price range
     */
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 1 AND price BETWEEN ? AND ? ORDER BY price";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, minPrice);
            stmt.setBigDecimal(2, maxPrice);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            
        } catch (SQLException e) {
            log.error("Error finding products by price range", e);
        }
        
        return products;
    }
    
    /**
     * Tạo product mới
     */
    public Product save(Product product) {
        String sql = "INSERT INTO products (name, description, price, quantity, image_url, status, created_at) VALUES (?, ?, ?, ?, ?, ?, datetime('now'))";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setInt(4, product.getQuantity());
            stmt.setString(5, product.getImageUrl());
            stmt.setInt(6, product.isActive() ? 1 : 0);
            
            stmt.executeUpdate();
            
            // SQLite: get last inserted id
            try (Statement idStmt = conn.createStatement();
                 ResultSet rs = idStmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }
            
            log.info("Created product: {} (id={})", product.getName(), product.getId());
        } catch (SQLException e) {
            log.error("Error creating product: {}", product.getName(), e);
        }
        
        return product;
    }
    
    /**
     * Cập nhật product
     */
    public boolean update(Product product) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, quantity = ?, image_url = ?, status = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setInt(4, product.getQuantity());
            stmt.setString(5, product.getImageUrl());
            stmt.setInt(6, product.isActive() ? 1 : 0);
            stmt.setInt(7, product.getId());
            
            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                log.info("Updated product: {} (id={})", product.getName(), product.getId());
            }
            return updated;
            
        } catch (SQLException e) {
            log.error("Error updating product: {}", product.getId(), e);
        }
        
        return false;
    }
    
    /**
     * Cập nhật số lượng tồn kho
     */
    public boolean updateQuantity(int productId, int quantityChange) {
        String sql = "UPDATE products SET quantity = quantity + ? WHERE id = ? AND quantity + ? >= 0";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantityChange);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantityChange);
            
            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                log.debug("Updated quantity for product {}: {}", productId, quantityChange);
            }
            return updated;
            
        } catch (SQLException e) {
            log.error("Error updating quantity for product: {}", productId, e);
        }
        
        return false;
    }
    
    /**
     * Xóa product (soft delete)
     */
    public boolean delete(int id) {
        String sql = "UPDATE products SET status = 0 WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            boolean deleted = stmt.executeUpdate() > 0;
            if (deleted) {
                log.info("Soft deleted product id: {}", id);
            }
            return deleted;
            
        } catch (SQLException e) {
            log.error("Error deleting product: {}", id, e);
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Product
     */
    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setQuantity(rs.getInt("quantity"));
        product.setImageUrl(rs.getString("image_url"));
        product.setActive(rs.getInt("status") == 1);
        
        // Parse created_at if exists
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            try {
                product.setCreatedAt(java.time.LocalDateTime.parse(createdAtStr.replace(" ", "T")));
            } catch (Exception e) {
                // Ignore parse errors
            }
        }
        
        return product;
    }
}
