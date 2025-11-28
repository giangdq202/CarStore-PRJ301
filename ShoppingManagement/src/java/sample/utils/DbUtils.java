package sample.utils;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DbUtils {

    private static final String DB_NAME = "StoreManagement.db";
    private static String DB_PATH = null;
    private static boolean initialized = false;

    public static final Connection getConnection() throws ClassNotFoundException, SQLException {
        Connection conn = null;

        Class.forName("org.sqlite.JDBC");
        
        // Xác định đường dẫn database
        if (DB_PATH == null) {
            // Lưu database trong thư mục user home để đảm bảo quyền ghi
            String userHome = System.getProperty("user.home");
            DB_PATH = userHome + File.separator + DB_NAME;
        }
        
        String url = "jdbc:sqlite:" + DB_PATH;
        conn = DriverManager.getConnection(url);
        
        // Khởi tạo database nếu chưa có
        if (!initialized) {
            initializeDatabase(conn);
            initialized = true;
        }

        return conn;
    }
    
    /**
     * Thiết lập đường dẫn database tùy chỉnh
     */
    public static void setDatabasePath(String path) {
        DB_PATH = path;
        initialized = false;
    }
    
    /**
     * Khởi tạo các bảng trong database SQLite
     */
    private static void initializeDatabase(Connection conn) throws SQLException {
        Statement stmt = null;
        try {
            stmt = conn.createStatement();
            
            // Tạo bảng Accounts
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Accounts (" +
                "    userID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    userName VARCHAR(50)," +
                "    passWord VARCHAR(50)," +
                "    name VARCHAR(50)," +
                "    roleID VARCHAR(2) CHECK (roleID IN ('KH','QL','RT'))," +
                "    status INTEGER DEFAULT 1" +
                ")"
            );
            
            // Tạo bảng Products
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Products (" +
                "    productID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    productName VARCHAR(50)," +
                "    price DECIMAL(7,2)," +
                "    quantity INTEGER" +
                ")"
            );
            
            // Tạo bảng Orders
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Orders (" +
                "    orderID INTEGER PRIMARY KEY," +
                "    dateOrderNew DATETIME," +
                "    userID INTEGER," +
                "    total DECIMAL(10,2)," +
                "    FOREIGN KEY(userID) REFERENCES Accounts(userID)" +
                ")"
            );
            
            // Tạo bảng OrderDetails
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS OrderDetails (" +
                "    orderDetailID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    orderID INTEGER," +
                "    productID INTEGER," +
                "    price DECIMAL(7,2)," +
                "    quantity INTEGER," +
                "    FOREIGN KEY(orderID) REFERENCES Orders(orderID)," +
                "    FOREIGN KEY(productID) REFERENCES Products(productID)" +
                ")"
            );
            
            // Chèn dữ liệu mẫu nếu bảng Accounts trống
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Accounts");
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleData(conn);
            }
            rs.close();
            
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }
    
    /**
     * Chèn dữ liệu mẫu vào database
     */
    private static void insertSampleData(Connection conn) throws SQLException {
        Statement stmt = null;
        try {
            stmt = conn.createStatement();
            
            // Thêm tài khoản mẫu
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('trancanh','1','Tran Quang Canh','KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('hoanganh', '1', 'Hoang Anh', 'QL', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('thanhtruc', '1', 'Thanh Truc', 'QL', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('minhquan', '1', 'Minh Quan', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('linhnguyen', '1', 'Linh Nguyen', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('tungngoc', '1', 'Tung Ngoc', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('hanhpham', '1', 'Hanh Pham', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('ducnguyen', '1', 'Duc Nguyen', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('linhan', '1', 'Lin An', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('tuantran', '1', 'Tuan Tran', 'KH', 1)");
            stmt.executeUpdate("INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('giangphung', '1', 'Giang Phung', 'QL', 1)");
            
            // Thêm sản phẩm mẫu
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('BMW', 55000, 10)");
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('Ford', 55000, 8)");
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('Toyota', 35000, 12)");
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('Honda', 28000, 15)");
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('Mercedes', 60000, 7)");
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('Chevrolet', 38000, 13)");
            stmt.executeUpdate("INSERT INTO Products(productName, price, quantity) VALUES('Audi', 48000, 11)");
            
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

}
