package com.carstore.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.carstore.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database Configuration - SQLite with HikariCP Connection Pool
 */
public class Database {
    
    private static final Logger log = LoggerFactory.getLogger(Database.class);
    private static final String DB_NAME = "carstore.db";
    
    private static HikariDataSource dataSource;
    private static boolean initialized = false;
    
    static {
        initDataSource();
    }
    
    /**
     * Initialize HikariCP DataSource
     */
    private static void initDataSource() {
        String dbPath = getDbPath();
        log.info("📁 Database path: {}", dbPath);
        
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbPath);
        config.setDriverClassName("org.sqlite.JDBC");
        
        // SQLite specific settings
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(20000);
        config.setMaxLifetime(1800000);
        
        dataSource = new HikariDataSource(config);
        log.info("✅ HikariCP DataSource initialized");
    }
    
    /**
     * Get database file path
     */
    private static String getDbPath() {
        String projectDir = System.getProperty("user.dir");
        File dataDir = new File(projectDir, "data");
        
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        
        return new File(dataDir, DB_NAME).getAbsolutePath();
    }
    
    /**
     * Get connection from pool
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = dataSource.getConnection();
        
        if (!initialized) {
            synchronized (Database.class) {
                if (!initialized) {
                    initSchema(conn);
                    initialized = true;
                }
            }
        }
        
        return conn;
    }
    
    /**
     * Shutdown connection pool
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("🔌 Database connection pool closed");
        }
    }
    
    /**
     * Initialize database schema
     */
    private static void initSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            
            // Users table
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
            
            // Products table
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
            
            // Orders table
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
            
            // Order Items table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS order_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    product_id INTEGER NOT NULL,
                    product_name VARCHAR(100) NOT NULL,
                    quantity INTEGER NOT NULL,
                    price DECIMAL(12,2) NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(id),
                    FOREIGN KEY (product_id) REFERENCES products(id)
                )
            """);
            
            // Create indexes for better performance
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_users_username ON users(username)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_orders_user_id ON orders(user_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_products_status ON products(status)");
            
            // Insert sample data if empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleData(stmt);
            }
            rs.close();
            
            log.info("✅ Database schema initialized");
        }
    }
    
    /**
     * Insert sample data with hashed passwords
     */
    private static void insertSampleData(Statement stmt) throws SQLException {
        // Hash passwords with BCrypt
        String hashedPassword = PasswordUtil.hash("1");
        
        // Users
        stmt.executeUpdate(String.format("""
            INSERT INTO users (username, password, full_name, email, role) VALUES
            ('admin', '%s', 'Administrator', 'admin@carstore.com', 'ADMIN'),
            ('manager', '%s', 'Store Manager', 'manager@carstore.com', 'MANAGER'),
            ('customer1', '%s', 'Nguyen Van A', 'customer1@email.com', 'CUSTOMER'),
            ('customer2', '%s', 'Tran Thi B', 'customer2@email.com', 'CUSTOMER')
        """, hashedPassword, hashedPassword, hashedPassword, hashedPassword));
        
        // Products - Cars
        stmt.executeUpdate("""
            INSERT INTO products (name, description, price, quantity, image_url) VALUES
            ('BMW X5', 'Luxury SUV with powerful engine and advanced technology', 65000.00, 10, '/assets/images/products/car1.jpg'),
            ('Mercedes C300', 'Elegant sedan with premium features and comfort', 55000.00, 8, '/assets/images/products/car2.jpg'),
            ('Toyota Camry', 'Reliable family sedan with excellent fuel economy', 35000.00, 15, '/assets/images/products/car1.jpg'),
            ('Honda Civic', 'Sporty compact car with modern design', 28000.00, 20, '/assets/images/products/car2.jpg'),
            ('Audi A4', 'German engineering excellence with quattro AWD', 48000.00, 12, '/assets/images/products/car1.jpg'),
            ('Ford Mustang', 'American muscle car with V8 power', 45000.00, 7, '/assets/images/products/car2.jpg'),
            ('Lexus RX', 'Premium hybrid SUV with luxury interior', 52000.00, 9, '/assets/images/products/car1.jpg'),
            ('Tesla Model 3', 'Electric vehicle with autopilot technology', 42000.00, 11, '/assets/images/products/car2.jpg')
        """);
        
        log.info("📊 Sample data inserted with hashed passwords");
    }
}
