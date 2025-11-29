package com.carstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Order Entity
 */
public class Order {
    
    public enum Status {
        PENDING, CONFIRMED, SHIPPING, COMPLETED, CANCELLED
    }
    
    private int id;
    private int userId;
    private User user;
    private BigDecimal totalAmount;
    private Status status;
    private LocalDateTime createdAt;
    private List<OrderItem> items = new ArrayList<>();
    
    public Order() {
        this.status = Status.PENDING;
        this.totalAmount = BigDecimal.ZERO;
    }
    
    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getCustomerName() {
        return user != null ? user.getFullName() : "User #" + userId;
    }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    // For JSTL fmt:formatDate compatibility
    public Date getCreatedAtDate() {
        if (createdAt == null) return null;
        return Date.from(createdAt.atZone(ZoneId.systemDefault()).toInstant());
    }
    
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    
    public void addItem(OrderItem item) { items.add(item); }
    
    /**
     * Order Item
     */
    public static class OrderItem {
        private int id;
        private int orderId;
        private int productId;
        private String productName;
        private Product product;
        private int quantity;
        private BigDecimal price;
        
        public OrderItem() {}
        
        public OrderItem(Product product, int quantity) {
            this.productId = product.getId();
            this.productName = product.getName();
            this.product = product;
            this.quantity = quantity;
            this.price = product.getPrice();
        }
        
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        
        public int getOrderId() { return orderId; }
        public void setOrderId(int orderId) { this.orderId = orderId; }
        
        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }
        
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        
        public Product getProduct() { return product; }
        public void setProduct(Product product) { this.product = product; }
        
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        
        public BigDecimal getSubtotal() {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
