package com.carstore.controller;

import com.carstore.model.User;
import com.carstore.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/**
 * Auth Controller - Đăng nhập, đăng ký, đăng xuất
 */
@WebServlet(name = "AuthController", urlPatterns = {"/login", "/logout", "/register"})
public class AuthController extends BaseController {
    
    private final UserRepository userRepo = new UserRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String path = req.getServletPath();
        
        switch (path) {
            case "/logout" -> {
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                redirect(req, resp, "/");
            }
            case "/register" -> forward(req, resp, "auth/register.jsp");
            default -> forward(req, resp, "auth/login.jsp");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String path = req.getServletPath();
        
        if ("/login".equals(path)) {
            handleLogin(req, resp);
        } else if ("/register".equals(path)) {
            handleRegister(req, resp);
        }
    }
    
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        
        Optional<User> userOpt = userRepo.findByUsernameAndPassword(username, password);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            HttpSession session = req.getSession();
            session.setAttribute(SESSION_USER, user);
            
            // Redirect based on role
            if (user.isManager()) {
                redirect(req, resp, "/admin");
            } else {
                redirect(req, resp, "/");
            }
        } else {
            req.setAttribute("error", "Invalid username or password");
            req.setAttribute("username", username);
            forward(req, resp, "auth/login.jsp");
        }
    }
    
    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        
        // Validation
        if (username == null || username.trim().isEmpty()) {
            req.setAttribute("error", "Username is required");
            forward(req, resp, "auth/register.jsp");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match");
            req.setAttribute("username", username);
            req.setAttribute("fullName", fullName);
            req.setAttribute("email", email);
            forward(req, resp, "auth/register.jsp");
            return;
        }
        
        if (userRepo.findByUsername(username).isPresent()) {
            req.setAttribute("error", "Username already exists");
            forward(req, resp, "auth/register.jsp");
            return;
        }
        
        // Create user
        User user = new User(username, password, fullName, User.Role.CUSTOMER);
        user.setEmail(email);
        userRepo.save(user);
        
        flashSuccess(req, "Registration successful! Please login.");
        redirect(req, resp, "/login");
    }
}
