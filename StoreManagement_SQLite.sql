-- SQLite Database Schema for StoreManagement
-- Chuyển đổi từ SQL Server sang SQLite

-- Xóa bảng cũ nếu tồn tại (theo thứ tự phụ thuộc)
DROP TABLE IF EXISTS OrderDetails;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Products;
DROP TABLE IF EXISTS Accounts;

-- Tạo bảng Accounts
CREATE TABLE Accounts (
    userID INTEGER PRIMARY KEY AUTOINCREMENT,
    userName VARCHAR(50),
    passWord VARCHAR(50),
    name VARCHAR(50),
    roleID VARCHAR(2) CHECK (roleID IN ('KH','QL','RT')),
    status INTEGER DEFAULT 1
);

-- Tạo bảng Products
CREATE TABLE Products (
    productID INTEGER PRIMARY KEY AUTOINCREMENT,
    productName VARCHAR(50),
    price DECIMAL(7,2),
    quantity INTEGER
);

-- Tạo bảng Orders
CREATE TABLE Orders (
    orderID INTEGER PRIMARY KEY,
    dateOrderNew DATETIME,
    userID INTEGER,
    total DECIMAL(10,2),
    FOREIGN KEY(userID) REFERENCES Accounts(userID)
);

-- Tạo bảng OrderDetails
CREATE TABLE OrderDetails (
    orderDetailID INTEGER PRIMARY KEY AUTOINCREMENT,
    orderID INTEGER,
    productID INTEGER,
    price DECIMAL(7,2),
    quantity INTEGER,
    FOREIGN KEY(orderID) REFERENCES Orders(orderID),
    FOREIGN KEY(productID) REFERENCES Products(productID)
);

-- Thêm dữ liệu mẫu cho Accounts
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('trancanh','1','Tran Quang Canh','KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('hoanganh', '1', 'Hoang Anh', 'QL', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('thanhtruc', '1', 'Thanh Truc', 'QL', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('minhquan', '1', 'Minh Quan', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('linhnguyen', '1', 'Linh Nguyen', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('tungngoc', '1', 'Tung Ngoc', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('hanhpham', '1', 'Hanh Pham', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('ducnguyen', '1', 'Duc Nguyen', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('linhan', '1', 'Lin An', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('tuantran', '1', 'Tuan Tran', 'KH', 1);
INSERT INTO Accounts(userName, passWord, name, roleID, status) VALUES('giangphung', '1', 'Giang Phung', 'QL', 1);

-- Thêm dữ liệu mẫu cho Products
INSERT INTO Products(productName, price, quantity) VALUES('BMW', 55000, 10);
INSERT INTO Products(productName, price, quantity) VALUES('Ford', 55000, 8);
INSERT INTO Products(productName, price, quantity) VALUES('Toyota', 35000, 12);
INSERT INTO Products(productName, price, quantity) VALUES('Honda', 28000, 15);
INSERT INTO Products(productName, price, quantity) VALUES('Mercedes', 60000, 7);
INSERT INTO Products(productName, price, quantity) VALUES('Chevrolet', 38000, 13);
INSERT INTO Products(productName, price, quantity) VALUES('Audi', 48000, 11);
