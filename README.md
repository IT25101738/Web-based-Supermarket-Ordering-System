# 🛒 SmartMart — Web-Based Supermarket Ordering System

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?style=flat-square&logo=springboot)
![MS SQL Server](https://img.shields.io/badge/Database-MS%20SQL%20Server-blue?style=flat-square&logo=microsoftsqlserver)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven)
![Course](https://img.shields.io/badge/SLIIT-SE2030%20Software%20Engineering-blueviolet?style=flat-square)

**SmartMart** is a full-stack, web-based supermarket ordering and store management system built with **Spring Boot 4 (Java 21)**, **Spring Data JPA / Hibernate**, **Microsoft SQL Server**, and a responsive **HTML5/CSS3/JavaScript** frontend[cite: 2, 9]. 

Developed as a Year 2 Semester 1 Software Engineering (`SE2030`) group project at the **Sri Lanka Institute of Information Technology (SLIIT)**, SmartMart digitizes the end-to-end grocery shopping experience for customers while providing role-based operational dashboards for supermarket staff[cite: 1, 2, 8].

---

## 📋 Table of Contents

- [Key Features](#-key-features)
- [Tech Stack](#-tech-stack)
- [System Architecture & Design Patterns](#-system-architecture--design-patterns)
- [Database Design](#-database-design)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [User Roles & Screens](#-user-roles--screens)
- [Scope & Limitations](#-scope--limitations)
- [Team & Contributions](#-team--contributions)

---

## ✨ Key Features

### 🛍️ Customer Storefront
* **Account & Profile Management:** Secure customer registration, login, profile viewing/updating, and account deletion.
* **Product Catalogue & Search:** Browse products with real-time stock availability badges, keyword search, category filtering, and price range filtering. Out-of-stock items are automatically disabled from being added to the cart[cite: 3, 16].
* **Favourites List:** Save, view, and remove frequently purchased items in a personal favourites list[cite: 4].
* **Smart Shopping Cart:** Add, update quantities, and remove items with live stock validation and automatic promotional discount calculations[cite: 4, 11].
* **Flexible Checkout & Payment:**
  * Choose between **Home Delivery** (flat LKR 300 fee) or **Store Pickup** (free)[cite: 4, 5].
  * Supports four payment options: **Bank Transfer** (with receipt slip upload up to 10 MB), **Cash on Delivery (COD)**, **Credit/Debit Card**, and **Pay at Store Counter**[cite: 4, 22, 23].
  * Transactional order creation (`@Transactional`) ensures stock deduction, order item creation, and cart clearing happen atomically[cite: 4, 10].
* **Order Tracking & In-App Notifications:** Track live order statuses (`Pending` → `Packed` → `Dispatched` → `Delivered` / `Cancelled`) and receive automated in-app notifications[cite: 2, 3, 4].
* **Customer Support:** Raise support/complaint tickets and track resolution updates with staff notes.

### 🏢 Staff & Management Portal
* **Role-Based Staff Portal:** Unified staff login routing staff members to their respective operational modules[cite: 4, 8].
* **Inventory Management (`UC-02`):** Add new products/batches, log stock adjustments (`Restock`, `Returned`, `Damaged`, `Expired`), prevent stock from dropping below customer-reserved quantities, mark products obsolete, trigger low-stock alerts, and inspect a complete **Stock Audit Log**[cite: 3, 9].
* **Order Fulfilment (`UC-05`):** View and filter customer orders by status, transition order states with validation rules (locking `Delivered` and `Cancelled` orders), and automatically restore inventory stock if an order is cancelled[cite: 4, 10].
* **Customer Service (`UC-01`):** Review customer complaints, manage ticket workflows (`Open` → `In Progress` → `Resolved` → `Closed`), append internal/customer notes, and trigger alerts[cite: 3, 9].
* **Management Analytics & Promotions (`UC-06`):** View revenue metrics, order breakdowns, top customers, and best/worst-selling items; configure time-bound percentage discounts; upload and order promotional banners[cite: 4].

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend Language & Runtime** | Java 21 |
| **Backend Framework** | Spring Boot 4.1.0 (`spring-boot-starter-webmvc`, Thymeleaf) |
| **ORM & Persistence** | Spring Data JPA, Hibernate ORM |
| **Database** | Microsoft SQL Server (`smartmartdb`)[cite: 9] |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (Fetch API)[cite: 9] |
| **Build & Dependency Tool** | Apache Maven (Maven Wrapper)[cite: 9] |
| **Modelling & Version Control** | Draw.io, Git & GitHub[cite: 9] |

---

## 🏗️ System Architecture & Design Patterns

SmartMart follows a clean **Layered Architecture** (`Controller` → `Service` → `Repository` → `Model`) utilizing constructor-based dependency injection[cite: 4].

### Applied GoF Design Patterns
1. **Strategy Pattern (`pattern.payment.PaymentStrategy`):** Encapsulates interchangeable payment processing algorithms (`BankTransferPaymentStrategy`, `CardPaymentStrategy`, `CashOnDeliveryPaymentStrategy`, `StorePickupPaymentStrategy`)[cite: 19, 20, 21, 22].
2. **Factory Pattern (`pattern.payment.PaymentStrategyFactory`):** Centralizes the instantiation of the appropriate `PaymentStrategy` at checkout based on the customer's selected payment method, adhering to the **Single Responsibility** and **Open/Closed** principles[cite: 21, 22].

---

## 🗄️ Database Design

The relational schema (`smartmartdb`) is automatically generated and updated via Hibernate (`ddl-auto=update`) from **13 JPA entities**[cite: 7, 9]:
* **Core Entities:** `Customer`, `Staff`, `ProductInventory`, `InventoryLog`, `CartItem`, `Order`, `OrderItem`, `FavoriteItem`, `Complaint`, `Notification`, `DiscountedProduct`, `Advertisement`[cite: 9].
* **Data Integrity:** Enforces foreign-key constraints across customers, carts, orders, order items, and product inventory, while maintaining loosely coupled logical links for notifications, complaints, discounts, and audit trails.

---

## 📂 Project Structure

```text
Web-based-Supermarket-Ordering-System/
├── src/
│   ├── main/
│   │   ├── java/com/supermarket/supermarket_ordering_system/
│   │   │   ├── config/             # WebConfig (static resources & receipt/banner file serving)
│   │   │   ├── controller/         # 13 REST controllers (/api/*) & HomeController
│   │   │   ├── model/              # 13 JPA entities (@Entity / @Table)
│   │   │   ├── pattern/
│   │   │   │   └── payment/        # PaymentStrategy interface, concrete strategies & Factory
│   │   │   ├── repository/         # Spring Data JPA repositories
│   │   │   └── service/            # Business logic (e.g., InventoryService)
│   │   └── resources/
│   │       ├── static/             # 19 HTML pages, CSS stylesheets, JS scripts & uploads
│   │       └── application.properties
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
