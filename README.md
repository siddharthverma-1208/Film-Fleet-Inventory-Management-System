# Film Fleet — Enterprise Media Asset & Inventory Management System

An enterprise desktop asset tracking and inventory management system designed for media distribution operations, built with **Core Java, JDBC, and Normalized MySQL**.

---

## 📌 Architectural Overview
- **Data Integrity & Schema Normalization:** Implements a 3NF-compliant relational schema in MySQL with primary/foreign key integrity constraints to guarantee ACID transaction consistency during inventory updates.
- **Service & Data Layer:** Utilizes Java Database Connectivity (JDBC) with prepared statements to protect against SQL injection and manage concurrent record retrieval.
- **Inventory & Transaction Tracking:** Manages inventory allocation, generates point-of-sale invoices, tracks customer records, and calculates stock depletion in real-time.

---

## 🛠️ Tech Stack
- **Language:** Core Java (JDK 8+)
- **Database:** MySQL
- **Data Access:** Java Database Connectivity (JDBC)
- **GUI Engine:** Java Swing / AWT

---

## 🗄️ Database Setup
1. Import the relational schema into MySQL:
   ```sql
   source film.sql;

## ⚡ Build & Execution

1. **Import Database:**
   Ensure MySQL is running and import `film.sql`:
   ```sql
   source film.sql;