package com.carstore.controller;

import com.carstore.model.Cart;
import com.carstore.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Base Controller - Các phương thức tiện ích dùng chung
 */
public abstract class BaseController extends HttpServlet {
    
    protected static final String SESSION_USER = "user";
    protected static final String SESSION_CART = "cart";
    
    /**
     * Forward tới JSP
     */
    protected void forward(HttpServletRequest req, HttpServletResponse resp, String path) 
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + path).forward(req, resp);
    }
    
    /**
     * Redirect
     */
    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }
    
    /**
     * Lấy user từ session
     */
    protected User getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute(SESSION_USER) : null;
    }
    
    /**
     * Kiểm tra đã đăng nhập
     */
    protected boolean isLoggedIn(HttpServletRequest req) {
        return getCurrentUser(req) != null;
    }
    
    /**
     * Kiểm tra quyền admin/manager
     */
    protected boolean isManager(HttpServletRequest req) {
        User user = getCurrentUser(req);
        return user != null && user.isManager();
    }
    
    /**
     * Lấy giỏ hàng từ session
     */
    protected Cart getCart(HttpServletRequest req) {
        HttpSession session = req.getSession();
        Cart cart = (Cart) session.getAttribute(SESSION_CART);
        
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(SESSION_CART, cart);
        }
        
        return cart;
    }
    
    /**
     * Parse int an toàn
     */
    protected int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Set thông báo flash
     */
    protected void flash(HttpServletRequest req, String type, String message) {
        req.getSession().setAttribute("flash_" + type, message);
    }
    
    protected void flashSuccess(HttpServletRequest req, String message) {
        flash(req, "success", message);
    }
    
    protected void flashError(HttpServletRequest req, String message) {
        flash(req, "error", message);
    }
}
