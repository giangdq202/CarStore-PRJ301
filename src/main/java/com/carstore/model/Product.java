package com.carstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product Entity
 */
public class Product {
    
    private int id;
    private String name;
    private String description;
    private BigDecimal price;
    private int quantity;
    private String imageUrl;
    private boolean active;
    private LocalDateTime createdAt;
    
    public Product() {
        this.active = true;
        this.price = BigDecimal.ZERO;
        this.quantity = 0;
    }
    
    public Product(String name, BigDecimal price, int quantity) {
        this();
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
    
    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public boolean isInStock() { return quantity > 0; }
}
