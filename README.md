# CivicFix Backend - Complete Spring Boot API with Authentication

A comprehensive civic issue management system backend built with Spring Boot, MySQL, JPA, and JWT Authentication.

## 🚀 Features

- ✅ Complete CRUD operations for all entities
- ✅ JWT-based authentication & authorization
- ✅ Role-based access control (CITIZEN, OFFICER, ADMIN)
- ✅ Password encryption with BCrypt
- ✅ Department, Category, Zone, Officer, Issue, and Comment management
- ✅ RESTful API endpoints
- ✅ MySQL database with JPA/Hibernate
- ✅ Global exception handling
- ✅ Dashboard statistics for all roles

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Postman or similar API testing tool

## 🛠️ Setup Instructions

### 1. Setup MySQL Database

```sql
CREATE DATABASE civicfix_db;
```

### 2. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/civicfix_db
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

The server will start on `http://localhost:8080`

---

## 🔐 Authentication Flow

See AUTHENTICATION.md for complete authentication guide.

Quick start:
1. Register: POST /api/auth/register
2. Login: POST /api/auth/login
3. Use returned token in Authorization header for all requests

---

## 📚 Complete API Documentation

Total Endpoints: 57

- Authentication: 4 endpoints
- Citizen: 11 endpoints  
- Officer: 11 endpoints
- Admin: 31 endpoints

See API-ENDPOINTS.md for complete list.

---

## 🎉 You're All Set!

The backend is production-ready with authentication, authorization, and all CRUD operations.
