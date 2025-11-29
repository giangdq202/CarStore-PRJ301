package com.carstore.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Password Utility - BCrypt hashing
 */
public class PasswordUtil {
    
    private static final int COST = 12; // BCrypt cost factor
    
    /**
     * Hash password với BCrypt
     */
    public static String hash(String plainPassword) {
        return BCrypt.withDefaults().hashToString(COST, plainPassword.toCharArray());
    }
    
    /**
     * Verify password với hash
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        
        // Hỗ trợ cả plain text password (cho migration) và BCrypt hash
        if (!hashedPassword.startsWith("$2")) {
            // Plain text password (legacy)
            return plainPassword.equals(hashedPassword);
        }
        
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }
}
