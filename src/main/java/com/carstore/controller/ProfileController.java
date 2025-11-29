package com.carstore.controller;

import com.carstore.model.User;
import com.carstore.repository.UserRepository;
import com.carstore.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Profile Controller - User profile management
 */
@WebServlet(name = "ProfileController", urlPatterns = {"/profile", "/profile/*"})
public class ProfileController extends BaseController {
    
    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);
    private final UserRepository userRepo = new UserRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";
        
        switch (pathInfo) {
            case "/edit" -> forward(req, resp, "profile/edit.jsp");
            case "/password" -> forward(req, resp, "profile/password.jsp");
            default -> {
                // Refresh user data from DB
                userRepo.findById(user.getId()).ifPresent(u -> {
                    req.setAttribute("profile", u);
                });
                forward(req, resp, "profile/view.jsp");
            }
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";
        
        switch (pathInfo) {
            case "/edit" -> updateProfile(req, resp, user);
            case "/password" -> changePassword(req, resp, user);
            default -> redirect(req, resp, "/profile");
        }
    }
    
    private void updateProfile(HttpServletRequest req, HttpServletResponse resp, User currentUser) 
            throws ServletException, IOException {
        
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        
        List<String> errors = new ArrayList<>();
        
        if (fullName == null || fullName.trim().isEmpty()) {
            errors.add("Full name is required");
        }
        
        if (email != null && !email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.add("Invalid email format");
        }
        
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            forward(req, resp, "profile/edit.jsp");
            return;
        }
        
        currentUser.setFullName(fullName.trim());
        currentUser.setEmail(email);
        userRepo.update(currentUser);
        
        // Update session
        req.getSession().setAttribute(SESSION_USER, currentUser);
        
        log.info("User {} updated profile", currentUser.getUsername());
        flashSuccess(req, "Profile updated successfully!");
        redirect(req, resp, "/profile");
    }
    
    private void changePassword(HttpServletRequest req, HttpServletResponse resp, User currentUser) 
            throws ServletException, IOException {
        
        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");
        
        List<String> errors = new ArrayList<>();
        
        // Verify current password
        User dbUser = userRepo.findById(currentUser.getId()).orElse(null);
        if (dbUser == null || !PasswordUtil.verify(currentPassword, dbUser.getPassword())) {
            errors.add("Current password is incorrect");
        }
        
        if (newPassword == null || newPassword.length() < 4) {
            errors.add("New password must be at least 4 characters");
        }
        
        if (!newPassword.equals(confirmPassword)) {
            errors.add("Passwords do not match");
        }
        
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            forward(req, resp, "profile/password.jsp");
            return;
        }
        
        userRepo.updatePassword(currentUser.getId(), newPassword);
        
        log.info("User {} changed password", currentUser.getUsername());
        flashSuccess(req, "Password changed successfully!");
        redirect(req, resp, "/profile");
    }
}
