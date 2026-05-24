# ⚕️ PharmaCare — Pharmacy Management System

<p align="center">
  <img src="docs/images/dashboard.png" alt="PharmaCare Dashboard" width="800"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?style=for-the-badge&logo=spring" />
  <img src="https://img.shields.io/badge/Vaadin-24.3-blue?style=for-the-badge&logo=vaadin" />
  <img src="https://img.shields.io/badge/Database-H2%20%2F%20MySQL-lightgrey?style=for-the-badge&logo=mysql" />
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" />
</p>

> A premium, full-stack Pharmacy Management System built with **Spring Boot** and **Vaadin Flow**. It provides a sleek, modern interface for managing inventory, sales, customers, and suppliers — with pre-loaded sample data and live reload for rapid development.

---

## 🚀 Key Features

| Feature | Description |
|---|---|
| 📦 **Inventory Management** | Track medicines, categories, and stock levels with real-time low-stock alerts |
| 💰 **Smart Billing** | Fast and intuitive POS system for generating sales and managing customer history |
| 👥 **Customer & Supplier Portal** | Organize contact details and purchase histories |
| 📊 **Real-time Dashboard** | Visual metrics for revenue, top-selling medicines, expiry warnings, and more |
| 🔄 **Auto-Seeded Data** | Pre-loaded sample dataset loads automatically on first startup |
| 🔥 **Live Reload** | Spring Boot DevTools integration for automatic hot-restart during development |
| 🛡️ **Secure & Scalable** | Robust architecture with clean code and Spring Data JPA |

---

## 🛠️ Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.5, Spring Data JPA, Hibernate
- **Frontend**: Vaadin Flow 24.3, Lumo Theme (Customized)
- **Database**: H2 In-Memory (Development) / MySQL (Production-ready)
- **DevTools**: Spring Boot DevTools (Live Reload)
- **Build**: Maven 3.6+
- **Styling**: Modern CSS, Glassmorphism design

---

## 📂 Project Structure

```
pharmacy management system/
├── database/
│   └── schema.sql                  # Full MySQL schema with sample data
├── docs/
│   └── images/                     # Documentation images
├── src/main/java/com/pharmacy/
│   ├── config/
│   │   ├── DatabaseSeeder.java     # Auto-seeds H2 DB on startup
│   │   └── VaadinConfig.java
│   ├── entity/                     # JPA Entities
│   ├── repository/                 # Spring Data repositories
│   ├── service/                    # Business logic layer
│   └── views/                      # Vaadin UI Views
│       ├── dashboard/
│       ├── inventory/
│       ├── billing/
│       ├── customers/
│       ├── suppliers/
│       ├── category/
│       ├── reports/
│       ├── users/
│       └── login/
├── src/main/resources/
│   ├── application.properties      # App configuration
│   └── import-data.sql             # Seed data (users, meds, sales...)
└── pom.xml
```

---

## 📋 Database Tables

| Table | Description |
|---|---|
| `users` | Admin, Pharmacist, Cashier credentials |
| `categories` | Medicine classifications (Tablets, Syrups, etc.) |
| `suppliers` | Vendor information |
| `medicines` | Full drug inventory with stock levels & expiry |
| `customers` | Client database |
| `sales` | Transaction records (Cash / Card / UPI) |
| `sale_items` | Line-items linking medicines to sales |

---

## ⚙️ Getting Started

### Prerequisites

- **JDK 17** or higher
- **Maven 3.6+**
- A modern web browser

### Installation & Run

1. **Clone the repository**:
   ```bash
   git clone https://github.com/Dana-0655/pharmacy-management-.git
   cd "pharmacy management system"
   ```

2. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Open in browser**:
   ```
   http://localhost:3000
   ```

> The database is **automatically seeded** with sample data on first startup. No manual setup required!

---

## 🔑 Default Login Credentials

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Administrator |
| `pharmacist` | `admin123` | Pharmacist |
| `cashier` | `admin123` | Cashier |

---

## 📸 Screens

- **Dashboard** — Live KPI cards: total medicines, low stock, expiry alerts, revenue
- **Medicines** — CRUD inventory management with search and stock status badges
- **Categories** — Manage medicine classifications
- **Suppliers** — Supplier contact directory
- **Customers** — Customer profiles and purchase history
- **Billing** — Point-of-sale system with cart and payment modes
- **Reports** — Sales analytics and revenue summaries
- **Users** — System user management with role assignment

---

## 🔄 Live Reload (Development)

Thanks to `spring-boot-devtools`, any changes to Java source files will automatically:
- Trigger a hot restart of the Spring Boot application
- Refresh the Vaadin frontend in the browser

---

## 🗄️ Using MySQL (Production)

To switch from H2 to MySQL, update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pharmacy_db
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Then run the schema from `database/schema.sql` in your MySQL instance.

---

## 📜 License

This project is licensed under the **MIT License**.

---

<p align="center">Made with ❤️ for modern healthcare management</p>
