package com.carstore.controller;

import com.carstore.model.Cart;
import com.carstore.model.Order;
import com.carstore.model.Order.OrderItem;
import com.carstore.model.Product;
import com.carstore.model.User;
import com.carstore.repository.OrderRepository;
import com.carstore.repository.ProductRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Cart Controller - Quản lý giỏ hàng
 */
@WebServlet(name = "CartController", urlPatterns = {"/cart", "/cart/*"})
public class CartController extends BaseController {
    
    private final ProductRepository productRepo = new ProductRepository();
    private final OrderRepository orderRepo = new OrderRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String pathInfo = req.getPathInfo();
        
        if ("/checkout".equals(pathInfo)) {
            // Kiểm tra đăng nhập
            if (!isLoggedIn(req)) {
                flashError(req, "Please login to checkout");
                redirect(req, resp, "/login");
                return;
            }
            
            Cart cart = getCart(req);
            if (cart.isEmpty()) {
                flashError(req, "Your cart is empty");
                redirect(req, resp, "/");
                return;
            }
            
            req.setAttribute("cart", cart);
            forward(req, resp, "cart/checkout.jsp");
        } else {
            // Xem giỏ hàng
            req.setAttribute("cart", getCart(req));
            forward(req, resp, "cart/view.jsp");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String pathInfo = req.getPathInfo();
        Cart cart = getCart(req);
        
        if ("/add".equals(pathInfo)) {
            // Thêm vào giỏ
            int productId = parseInt(req.getParameter("productId"), 0);
            int quantity = parseInt(req.getParameter("quantity"), 1);
            
            productRepo.findById(productId).ifPresent(product -> {
                if (product.isInStock()) {
                    cart.add(product, quantity);
                }
            });
            
            redirect(req, resp, "/cart");
            
        } else if ("/update".equals(pathInfo)) {
            // Cập nhật số lượng
            int productId = parseInt(req.getParameter("productId"), 0);
            int quantity = parseInt(req.getParameter("quantity"), 0);
            
            cart.update(productId, quantity);
            redirect(req, resp, "/cart");
            
        } else if ("/remove".equals(pathInfo)) {
            // Xóa khỏi giỏ
            int productId = parseInt(req.getParameter("productId"), 0);
            cart.remove(productId);
            redirect(req, resp, "/cart");
            
        } else if ("/checkout".equals(pathInfo)) {
            // Xử lý thanh toán
            processCheckout(req, resp, cart);
            
        } else {
            redirect(req, resp, "/cart");
        }
    }
    
    private void processCheckout(HttpServletRequest req, HttpServletResponse resp, Cart cart) 
            throws IOException, ServletException {
        
        User user = getCurrentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        
        if (cart.isEmpty()) {
            redirect(req, resp, "/cart");
            return;
        }
        
        // Tạo order
        Order order = new Order();
        order.setUserId(user.getId());
        order.setTotalAmount(cart.getTotalAmount());
        
        for (Cart.CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            order.addItem(new OrderItem(product, item.getQuantity()));
            
            // Giảm số lượng tồn kho
            productRepo.updateQuantity(product.getId(), -item.getQuantity());
        }
        
        orderRepo.save(order);
        
        // Clear cart
        cart.clear();
        
        flashSuccess(req, "Order placed successfully! Order #" + order.getId());
        redirect(req, resp, "/orders");
    }
}
