package com.carstore.config;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

/**
 * Database Configuration - SQLite
 * Database file sẽ được tạo trong thư mục data/ của project
 */
public class Database {
    
    private static final String DB_NAME = "carstore.db";
    private static String dbPath = null;
    private static boolean initialized = false;
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found", e);
        }
    }
    
    /**
     * Lấy connection tới database
     */
    public static Connection getConnection() throws SQLException {
        if (dbPath == null) {
            initDbPath();
        }
        
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        
        if (!initialized) {
            initSchema(conn);
            initialized = true;
        }
        
        return conn;
    }
    
    /**
     * Xác định đường dẫn database
     */
    private static void initDbPath() {
        String projectDir = System.getProperty("user.dir");
        File dataDir = new File(projectDir, "data");
        
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        
        dbPath = new File(dataDir, DB_NAME).getAbsolutePath();
        System.out.println("📁 Database path: " + dbPath);
    }
    
    /**
     * Khởi tạo schema database
     */
    private static void initSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            
            // Bảng Users
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    full_name VARCHAR(100),
                    email VARCHAR(100),
                    role VARCHAR(20) DEFAULT 'CUSTOMER',
                    status INTEGER DEFAULT 1,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Bảng Products
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS products (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name VARCHAR(100) NOT NULL,
                    description TEXT,
                    price DECIMAL(12,2) NOT NULL,
                    quantity INTEGER DEFAULT 0,
                    image_url VARCHAR(255),
                    status INTEGER DEFAULT 1,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Bảng Orders
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS orders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    total_amount DECIMAL(12,2) NOT NULL,
                    status VARCHAR(20) DEFAULT 'PENDING',
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);
            
            // Bảng Order Items
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS order_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    product_id INTEGER NOT NULL,
                    quantity INTEGER NOT NULL,
                    price DECIMAL(12,2) NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(id),
                    FOREIGN KEY (product_id) REFERENCES products(id)
                )
            """);
            
            // Chèn dữ liệu mẫu nếu chưa có
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleData(stmt);
            }
            rs.close();
            
            System.out.println("✅ Database initialized successfully");
        }
    }
    
    /**
     * Chèn dữ liệu mẫu
     */
    private static void insertSampleData(Statement stmt) throws SQLException {
        // Users - password là "1" cho tất cả
        stmt.executeUpdate("""
            INSERT INTO users (username, password, full_name, role) VALUES
            ('admin', '1', 'Administrator', 'ADMIN'),
            ('manager', '1', 'Store Manager', 'MANAGER'),
            ('customer1', '1', 'Nguyen Van A', 'CUSTOMER'),
            ('customer2', '1', 'Tran Thi B', 'CUSTOMER')
        """);
        
        // Products - Cars (sử dụng 2 ảnh luân phiên: car1.jpg và car2.jpg)
        stmt.executeUpdate("""
            INSERT INTO products (name, description, price, quantity, image_url) VALUES
            ('BMW X5', 'Luxury SUV with powerful engine', 65000.00, 10, '/assets/images/products/car1.jpg'),
            ('Mercedes C300', 'Elegant sedan with premium features', 55000.00, 8, '/assets/images/products/car2.jpg'),
            ('Toyota Camry', 'Reliable family sedan', 35000.00, 15, '/assets/images/products/car1.jpg'),
            ('Honda Civic', 'Sporty compact car', 28000.00, 20, '/assets/images/products/car2.jpg'),
            ('Audi A4', 'German engineering excellence', 48000.00, 12, '/assets/images/products/car1.jpg'),
            ('Ford Mustang', 'American muscle car', 45000.00, 7, '/assets/images/products/car2.jpg'),
            ('Lexus RX', 'Premium hybrid SUV', 52000.00, 9, '/assets/images/products/car1.jpg'),
            ('Tesla Model 3', 'Electric vehicle revolution', 42000.00, 11, '/assets/images/products/car2.jpg')
        """);
        
        System.out.println("📊 Sample data inserted");
    }
}
