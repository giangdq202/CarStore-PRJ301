package com.carstore.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validation Utility
 */
public class ValidationUtil {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_]{3,50}$"
    );
    
    /**
     * Validate user registration
     */
    public static List<String> validateRegistration(String username, String password, 
            String confirmPassword, String fullName, String email) {
        List<String> errors = new ArrayList<>();
        
        // Username
        if (isBlank(username)) {
            errors.add("Username is required");
        } else if (!USERNAME_PATTERN.matcher(username).matches()) {
            errors.add("Username must be 3-50 characters, alphanumeric and underscore only");
        }
        
        // Password
        if (isBlank(password)) {
            errors.add("Password is required");
        } else if (password.length() < 1) {
            errors.add("Password must be at least 1 character");
        }
        
        // Confirm password
        if (!password.equals(confirmPassword)) {
            errors.add("Passwords do not match");
        }
        
        // Full name
        if (isBlank(fullName)) {
            errors.add("Full name is required");
        } else if (fullName.length() > 100) {
            errors.add("Full name must be less than 100 characters");
        }
        
        // Email
        if (isBlank(email)) {
            errors.add("Email is required");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.add("Invalid email format");
        }
        
        return errors;
    }
    
    /**
     * Validate product
     */
    public static List<String> validateProduct(String name, String priceStr, String quantityStr) {
        List<String> errors = new ArrayList<>();
        
        if (isBlank(name)) {
            errors.add("Product name is required");
        } else if (name.length() > 100) {
            errors.add("Product name must be less than 100 characters");
        }
        
        try {
            double price = Double.parseDouble(priceStr);
            if (price < 0) {
                errors.add("Price must be positive");
            }
        } catch (NumberFormatException e) {
            errors.add("Invalid price format");
        }
        
        try {
            int quantity = Integer.parseInt(quantityStr);
            if (quantity < 0) {
                errors.add("Quantity must be positive");
            }
        } catch (NumberFormatException e) {
            errors.add("Invalid quantity format");
        }
        
        return errors;
    }
    
    /**
     * Sanitize input - prevent XSS
     */
    public static String sanitize(String input) {
        if (input == null) return null;
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;");
    }
    
    private static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
