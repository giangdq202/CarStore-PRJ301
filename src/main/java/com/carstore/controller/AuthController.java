package com.carstore.controller;

import com.carstore.model.User;
import com.carstore.repository.UserRepository;
import com.carstore.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Auth Controller - Đăng nhập, đăng ký, đăng xuất
 */
@WebServlet(name = "AuthController", urlPatterns = {"/login", "/logout", "/register"})
public class AuthController extends BaseController {
    
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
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
        
        // Use new login method with BCrypt verification
        Optional<User> userOpt = userRepo.login(username, password);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            HttpSession session = req.getSession();
            session.setAttribute(SESSION_USER, user);
            
            log.info("User {} logged in, role: {}", username, user.getRole());
            
            // Redirect based on role
            if (user.isManager()) {
                redirect(req, resp, "/admin");
            } else {
                redirect(req, resp, "/");
            }
        } else {
            log.warn("Failed login attempt for: {}", username);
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
        
        // Comprehensive validation
        List<String> errors = ValidationUtil.validateRegistration(
            username, password, confirmPassword, fullName, email
        );
        
        // Check username exists
        if (userRepo.existsByUsername(username)) {
            errors.add("Username already exists");
        }
        
        if (!errors.isEmpty()) {
            User user = new User();
            user.setUsername(username);
            user.setFullName(fullName);
            user.setEmail(email);
            req.setAttribute("user", user);
            req.setAttribute("errors", errors);
            forward(req, resp, "auth/register.jsp");
            return;
        }
        
        // Create user (password will be hashed in repository)
        User user = new User(username, password, fullName, User.Role.CUSTOMER);
        user.setEmail(email);
        userRepo.save(user);
        
        log.info("New user registered: {}", username);
        flashSuccess(req, "Registration successful! Please login.");
        redirect(req, resp, "/login");
    }
}
