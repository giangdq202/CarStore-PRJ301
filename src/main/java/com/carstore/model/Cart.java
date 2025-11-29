package com.carstore.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

/**
 * Shopping Cart - lưu trong Session
 */
public class Cart {
    
    private final Map<Integer, CartItem> items = new HashMap<>();
    
    /**
     * Thêm sản phẩm vào giỏ
     */
    public void add(Product product, int quantity) {
        int productId = product.getId();
        
        if (items.containsKey(productId)) {
            CartItem item = items.get(productId);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            items.put(productId, new CartItem(product, quantity));
        }
    }
    
    /**
     * Cập nhật số lượng
     */
    public void update(int productId, int quantity) {
        if (quantity <= 0) {
            remove(productId);
        } else if (items.containsKey(productId)) {
            items.get(productId).setQuantity(quantity);
        }
    }
    
    /**
     * Xóa sản phẩm khỏi giỏ
     */
    public void remove(int productId) {
        items.remove(productId);
    }
    
    /**
     * Xóa toàn bộ giỏ hàng
     */
    public void clear() {
        items.clear();
    }
    
    /**
     * Lấy danh sách items
     */
    public Collection<CartItem> getItems() {
        return items.values();
    }
    
    /**
     * Số lượng loại sản phẩm
     */
    public int size() {
        return items.size();
    }
    
    /**
     * Tổng số lượng sản phẩm
     */
    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
    
    /**
     * Tổng tiền
     */
    public BigDecimal getTotalAmount() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    /**
     * Số lượng items (for JSP EL: cart.itemCount)
     */
    public int getItemCount() {
        return items.size();
    }
    
    /**
     * Alias for getTotalAmount (for JSP EL: cart.total)
     */
    public BigDecimal getTotal() {
        return getTotalAmount();
    }
    
    /**
     * Get items as Map (for JSP iteration)
     */
    public Map<Integer, CartItem> getItemsMap() {
        return items;
    }
    
    /**
     * Cart Item - mỗi sản phẩm trong giỏ
     */
    public static class CartItem {
        private Product product;
        private int quantity;
        
        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
        
        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        
        public BigDecimal getSubtotal() {
            return product.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }
}
