# 📚 Library Management System

A full-stack **Library Management System** built with **Java Spring Boot** and **MySQL**, featuring a premium dark-themed admin dashboard.

## Features

- **CRUD Operations** — Add, view, update, delete books and users
- **Transaction Management** — Issue/return books with fine calculation (₹2/day)
- **Search & Filter** — Search by title/author/category
- **SQL Queries** — JOINs, subqueries, aggregations
- **Admin Dashboard** — Premium dark-themed responsive UI
- **Auto Database Setup** — Hibernate creates tables and seeds sample data

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 24, Spring Boot 3.4.4 |
| Database | MySQL 8+ with JPA/Hibernate |
| Frontend | HTML5, CSS3, JavaScript |
| Build | Maven |

## Project Structure

```
├── src/main/java/com/library/
│   ├── entity/          # JPA Entities (Book, User, BorrowRecord)
│   ├── repository/      # Spring Data JPA Repositories
│   ├── service/         # Business Logic Layer
│   ├── controller/      # REST API Controllers
│   ├── config/          # Data Initializer
│   └── exception/       # Global Exception Handler
├── src/main/resources/
│   ├── templates/       # Thymeleaf HTML Dashboard
│   ├── static/css/      # Premium Dark Theme CSS
│   ├── static/js/       # Frontend JavaScript
│   └── application.properties
├── database/            # SQL Schema Reference
└── pom.xml
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books` | Get all books (with search/filter) |
| POST | `/api/books` | Add a new book |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Delete a book |
| GET | `/api/books/stats` | Book statistics |
| GET | `/api/users` | Get all users |
| POST | `/api/users` | Add a new user |
| PUT | `/api/users/{id}` | Update a user |
| DELETE | `/api/users/{id}` | Delete a user |
| POST | `/api/transactions/issue` | Issue a book |
| PUT | `/api/transactions/return/{id}` | Return a book |
| GET | `/api/transactions/overdue` | Get overdue books |
| GET | `/api/transactions/stats` | Transaction statistics |

## Setup & Run

### Prerequisites
- Java 24+
- Maven 3.9+
- MySQL 8+

### Steps

1. **Create MySQL database** (auto-created on first run):
   ```sql
   CREATE DATABASE library_db;
   ```

2. **Configure** `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=YOUR_PASSWORD
   ```

3. **Build & Run**:
   ```bash
   mvn clean package -DskipTests
   java -jar target/library-management-1.0.0.jar
   ```

4. **Open Dashboard**: [http://localhost:8080](http://localhost:8080)

## Sample Data

On first run, the system auto-seeds:
- **15 books** across Fiction, Science, History, Technology
- **8 users** with Indian names
- **5 borrow records** (some returned, some active)
