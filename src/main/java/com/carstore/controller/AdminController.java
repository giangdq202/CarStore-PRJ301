package com.carstore.controller;

import com.carstore.model.Order;
import com.carstore.model.Product;
import com.carstore.model.User;
import com.carstore.repository.OrderRepository;
import com.carstore.repository.ProductRepository;
import com.carstore.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Admin Controller - Quản lý (sản phẩm, orders, users)
 */
@WebServlet(name = "AdminController", urlPatterns = {"/admin", "/admin/*"})
public class AdminController extends BaseController {
    
    private final ProductRepository productRepo = new ProductRepository();
    private final OrderRepository orderRepo = new OrderRepository();
    private final UserRepository userRepo = new UserRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        // Kiểm tra quyền
        if (!isManager(req)) {
            redirect(req, resp, "/login");
            return;
        }
        
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";
        
        switch (pathInfo) {
            case "/products" -> {
                String search = req.getParameter("search");
                List<Product> products = (search != null && !search.isEmpty()) 
                    ? productRepo.search(search) 
                    : productRepo.findAll();
                req.setAttribute("products", products);
                req.setAttribute("search", search);
                forward(req, resp, "admin/products.jsp");
            }
            case "/products/add" -> {
                Product product = new Product();
                product.setActive(true);
                req.setAttribute("product", product);
                forward(req, resp, "admin/product-form.jsp");
            }
            case "/products/edit" -> {
                int id = parseInt(req.getParameter("id"), 0);
                productRepo.findById(id).ifPresent(p -> req.setAttribute("product", p));
                forward(req, resp, "admin/product-form.jsp");
            }
            case "/orders" -> {
                String status = req.getParameter("status");
                List<Order> orders = orderRepo.findAll();
                if (status != null && !status.isEmpty()) {
                    orders = orders.stream()
                        .filter(o -> o.getStatus().name().equals(status))
                        .toList();
                }
                req.setAttribute("orders", orders);
                req.setAttribute("status", status);
                forward(req, resp, "admin/orders.jsp");
            }
            case "/orders/detail" -> {
                int id = parseInt(req.getParameter("id"), 0);
                orderRepo.findById(id).ifPresent(o -> req.setAttribute("order", o));
                forward(req, resp, "admin/order-detail.jsp");
            }
            case "/users" -> {
                // Only ADMIN can manage users
                User currentUser = getCurrentUser(req);
                if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
                    flashError(req, "Access denied. Only Admin can manage users.");
                    redirect(req, resp, "/admin");
                    return;
                }
                String role = req.getParameter("role");
                List<User> users;
                if (role != null && !role.isEmpty()) {
                    users = userRepo.findByRole(User.Role.valueOf(role));
                } else {
                    users = userRepo.findAll();
                }
                req.setAttribute("users", users);
                req.setAttribute("role", role);
                forward(req, resp, "admin/users.jsp");
            }
            default -> {
                // Dashboard
                java.util.Map<String, Object> stats = new java.util.HashMap<>();
                stats.put("productCount", productRepo.findAll().size());
                stats.put("orderCount", orderRepo.findAll().size());
                stats.put("userCount", userRepo.findAll().size());
                stats.put("totalRevenue", orderRepo.findAll().stream()
                    .filter(o -> o.getStatus() == Order.Status.COMPLETED)
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
                req.setAttribute("stats", stats);
                
                // Recent orders (last 5)
                List<Order> recentOrders = orderRepo.findAll().stream()
                    .limit(5)
                    .toList();
                req.setAttribute("recentOrders", recentOrders);
                
                forward(req, resp, "admin/dashboard.jsp");
            }
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        if (!isManager(req)) {
            redirect(req, resp, "/login");
            return;
        }
        
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";
        
        switch (pathInfo) {
            case "/products/add" -> saveProduct(req, resp, false);
            case "/products/edit" -> saveProduct(req, resp, true);
            case "/products/delete" -> deleteProduct(req, resp);
            case "/orders/update-status" -> updateOrderStatus(req, resp);
            case "/users/toggle-status" -> toggleUserStatus(req, resp);
            default -> redirect(req, resp, "/admin");
        }
    }
    
    private void saveProduct(HttpServletRequest req, HttpServletResponse resp, boolean isEdit) 
            throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"), 0);
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String priceStr = req.getParameter("price");
        int quantity = parseInt(req.getParameter("quantity"), 0);
        String imageUrl = req.getParameter("imageUrl");
        boolean active = req.getParameter("active") != null;
        
        // Validation
        java.util.List<String> errors = new java.util.ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            errors.add("Product name is required");
        }
        BigDecimal price = BigDecimal.ZERO;
        try {
            price = new BigDecimal(priceStr);
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                errors.add("Price must be positive");
            }
        } catch (Exception e) {
            errors.add("Invalid price format");
        }
        
        if (!errors.isEmpty()) {
            Product product = new Product();
            product.setId(id);
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setQuantity(quantity);
            product.setImageUrl(imageUrl);
            product.setActive(active);
            req.setAttribute("product", product);
            req.setAttribute("errors", errors);
            forward(req, resp, "admin/product-form.jsp");
            return;
        }
        
        Product product;
        if (isEdit && id > 0) {
            product = productRepo.findById(id).orElse(new Product());
        } else {
            product = new Product();
        }
        
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setImageUrl(imageUrl);
        product.setActive(active);
        
        if (isEdit && id > 0) {
            product.setId(id);
            productRepo.update(product);
            flashSuccess(req, "Product updated successfully");
        } else {
            productRepo.save(product);
            flashSuccess(req, "Product created successfully");
        }
        
        redirect(req, resp, "/admin/products");
    }
    
    private void deleteProduct(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        productRepo.delete(id);
        flashSuccess(req, "Product deleted successfully");
        redirect(req, resp, "/admin/products");
    }
    
    private void updateOrderStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        String status = req.getParameter("status");
        if (status != null && !status.isEmpty()) {
            orderRepo.updateStatus(id, Order.Status.valueOf(status));
            flashSuccess(req, "Order status updated");
        }
        redirect(req, resp, "/admin/orders");
    }
    
    private void toggleUserStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        userRepo.findById(id).ifPresent(user -> {
            user.setActive(!user.isActive());
            userRepo.update(user);
        });
        flashSuccess(req, "User status updated");
        redirect(req, resp, "/admin/users");
    }
}
