# CarStore-PRJ301

> 🚗 **Modern Car Store E-commerce** - Jakarta EE 10, Jetty 11, SQLite, TailwindCSS

## 🚀 Quick Start

### Requirements
- **Java 17+** (JDK required)
- That's it! No other dependencies needed.

### Run the Application

```bash
# Clone & Run
./gradlew appRun
```

Then visit: **http://localhost:8080/**

### Other Commands
```bash
./gradlew war          # Build WAR file
./gradlew clean build  # Clean and rebuild
./gradlew test         # Run tests
```

---

## 🔐 Test Accounts

| Role | Username | Password | Access |
|------|----------|----------|--------|
| 👑 Admin | `admin` | `1` | Full system access |
| ⭐ Manager | `manager` | `1` | Products & Orders management |
| 🚗 Customer | `customer1` | `1` | Shopping & Profile |

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Jakarta EE 10 (Servlet 6.0, JSP 3.1, JSTL 3.0) |
| **Server** | Jetty 11 (via Gretty 4.1.1) |
| **Database** | SQLite 3.44 with HikariCP connection pool |
| **Security** | BCrypt password hashing |
| **Logging** | SLF4J 2.0 + Logback 1.4 |
| **Frontend** | TailwindCSS (CDN), Font Awesome |
| **Build** | Gradle 8.5 with wrapper |

---

## 📁 Project Structure

```
CarStore-PRJ301/
├── src/main/
│   ├── java/com/carstore/
│   │   ├── config/          # Database, HikariCP setup
│   │   ├── controller/      # Servlets (MVC Controllers)
│   │   ├── model/           # Entity classes (User, Product, Order)
│   │   ├── repository/      # Data access layer
│   │   └── util/            # PasswordUtil, ValidationUtil
│   ├── webapp/
│   │   ├── WEB-INF/views/   # JSP templates
│   │   │   ├── layouts/     # Header, Footer
│   │   │   ├── admin/       # Admin panel views
│   │   │   ├── cart/        # Shopping cart views
│   │   │   ├── order/       # Order views
│   │   │   └── profile/     # User profile views
│   │   └── assets/          # Static files (CSS, JS, images)
│   └── resources/
│       └── logback.xml      # Logging configuration
├── data/                    # SQLite database (auto-created)
├── build.gradle             # Gradle build config
└── gradlew, gradlew.bat     # Gradle wrapper
```

---

## ✨ Features

### 👤 Customer Features
- 🛒 Browse products with pagination
- 🔍 Search products by name
- 🛍️ Shopping cart (add, update quantity, remove)
- 💳 Checkout & place orders
- 📦 View order history & details
- 👤 Profile management (view, edit, change password)

### ⭐ Manager Features
- 📊 Dashboard with statistics
- 🚗 Product management (add, edit, delete)
- 📋 Order management (view, update status)
- 🚫 No access to User management

### 👑 Admin Features
- All Manager features +
- 👥 User management (view, activate/deactivate)

---

## 🔒 Security Features

- **BCrypt** password hashing with legacy support
- **Role-based access control** (ADMIN, MANAGER, CUSTOMER)
- **Session management** with flash messages
- **Input validation** on server-side

---

## 📊 Database Schema

```sql
-- Users table
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    full_name TEXT,
    email TEXT,
    role TEXT DEFAULT 'CUSTOMER',
    status INTEGER DEFAULT 1,
    created_at TEXT
);

-- Products table
CREATE TABLE products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    description TEXT,
    price DECIMAL(10,2),
    quantity INTEGER DEFAULT 0,
    image_url TEXT,
    status INTEGER DEFAULT 1,
    created_at TEXT
);

-- Orders table
CREATE TABLE orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    total_amount DECIMAL(10,2),
    status TEXT DEFAULT 'PENDING',
    created_at TEXT
);

-- Order items table
CREATE TABLE order_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER,
    product_id INTEGER,
    product_name TEXT,
    quantity INTEGER,
    price DECIMAL(10,2)
);
```

---

## 🛠️ Development

### IDE Setup
1. Open project in IntelliJ IDEA or VS Code
2. Gradle will auto-import dependencies
3. Run `./gradlew appRun` to start dev server

### Hot Reload
The Gretty plugin supports hot reload - just save your JSP files and refresh!

---

## 📝 API Endpoints

| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| GET | `/` | Home page with products | - |
| GET | `/login` | Login page | - |
| POST | `/login` | Login action | - |
| GET | `/register` | Register page | - |
| POST | `/register` | Register action | - |
| GET | `/logout` | Logout | User |
| GET | `/cart` | View cart | - |
| POST | `/cart/add` | Add to cart | - |
| POST | `/cart/update` | Update cart item | - |
| POST | `/cart/remove` | Remove from cart | - |
| GET | `/cart/checkout` | Checkout page | User |
| POST | `/cart/checkout` | Place order | User |
| GET | `/orders` | Order history | User |
| GET | `/orders/detail` | Order detail | User |
| GET | `/profile` | View profile | User |
| POST | `/profile/edit` | Update profile | User |
| POST | `/profile/password` | Change password | User |
| GET | `/admin` | Admin dashboard | Manager+ |
| GET | `/admin/products` | Product list | Manager+ |
| GET | `/admin/products/add` | Add product form | Manager+ |
| POST | `/admin/products/add` | Create product | Manager+ |
| GET | `/admin/products/edit` | Edit product form | Manager+ |
| POST | `/admin/products/edit` | Update product | Manager+ |
| POST | `/admin/products/delete` | Delete product | Manager+ |
| GET | `/admin/orders` | All orders | Manager+ |
| GET | `/admin/orders/detail` | Order detail | Manager+ |
| POST | `/admin/orders/update-status` | Update order status | Manager+ |
| GET | `/admin/users` | User list | Admin |
| POST | `/admin/users/toggle-status` | Toggle user status | Admin |

---

## 📄 License

MIT License - Feel free to use for learning purposes!

---

## 🙏 Credits

- Original project by [wyzem4n](https://github.com/wyzem4n)
- Modernized with Jakarta EE 10 & SQLite
