# Login-Signup

A stateless RESTful authentication and authorization service built with **Spring Boot 4.2.0**, **Spring Security**, **JWT (JJWT)**, **Spring Data JPA**, and **MySQL**.

---

## Features

- **Student Registration (`POST /api/auth/student/register`)**
  - Checks for duplicate email addresses before creating an account.
  - Hashes passwords securely using **BCrypt** (`BCryptPasswordEncoder`).
  - Assigns the `STUDENT` role by default and persists the user in MySQL.
  - Returns a signed JWT access token upon successful registration.

- **Student Login (`POST /api/auth/student/login`)**
  - Authenticates email and password through Spring Security's `AuthenticationManager` and `DaoAuthenticationProvider` backed by `CustomerUserDetailService`.
  - Issues a signed JWT containing the user's email (`sub`) and role (`role` claim).

- **Stateless JWT Authentication (`JwtAuthFilter` & `JwtService`)**
  - Uses `SessionCreationPolicy.STATELESS` (no HTTP sessions stored on the server).
  - Extracts and validates `Authorization: Bearer <token>` headers on every request via `OncePerRequestFilter`.
  - Verifies HMAC-SHA signatures and token expiration (`jjwt` `0.12.6`).
  - Populates Spring's `SecurityContextHolder` with authenticated user details and granted authorities.

- **Role-Based Access Control (`SecurityConfig`)**
  - Public access for `/api/auth/**`.
  - Protected `/api/student/**` endpoints restricted to users with `ROLE_STUDENT`.
  - All other endpoints require authentication.
  - Supports `STUDENT` and `TEACHER` roles via the `Role` enum.

- **Protected Student Endpoints (`StudentController`)**
  - `GET /api/student/dashboard` — Returns a personalized welcome message using the authenticated principal's email.
  - `GET /api/student/courses` — Returns enrolled courses for an authenticated student.

- **MySQL Persistence (`Student` & `StudentRepositary`)**
  - Maps the `Student` entity to the `students` table with unique email enforcement and auto-generated primary keys.
  - Automatically creates the `school_auth_db` database if it does not exist and updates schema via Hibernate (`ddl-auto=update`).

---

## Tech Stack

- **Java:** 21
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`)
- **JWT Library:** JJWT (`0.12.6`)
- **Database:** MySQL (`mysql-connector-j`)
- **Utilities:** Lombok, Maven Wrapper (`./mvnw`)

---

## Project Structure

```text
src/main/java/org/spark/loginsignup/
├── LoginSignupApplication.java
├── controller/
│   ├── AuthController.java          # /api/auth/student/register & /login
│   └── StudentController.java       # /api/student/dashboard & /courses
├── dto/
│   ├── AuthResponse.java
│   ├── LoginRequest.java
│   └── RegisterRequest.java
├── entity/
│   ├── Role.java                    # STUDENT, TEACHER
│   └── Student.java                 # JPA entity (table: students)
├── repositary/
│   └── StudentRepositary.java       # Spring Data JPA repository
├── security/
│   ├── CustomerUserDetailService.java
│   ├── JwtAuthFilter.java
│   ├── JwtService.java
│   └── SecurityConfig.java
└── service/
    └── AuthService.java             # Registration & login business logic
```

---

## Configuration

Update `src/main/resources/application.properties` as needed for your local environment:

```properties
spring.application.name=Login-Signup
spring.datasource.url=jdbc:mysql://localhost:3306/school_auth_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Base64-encoded secret key (at least 256 bits) and expiration in ms (15 minutes = 900000)
jwt.secret=YOUR_BASE64_SECRET_KEY
jwt.expiration=900000
```

> **Note:** Replace database credentials and `jwt.secret` with environment variables or secrets before deploying to any shared or production environment.

---

## Getting Started

### Prerequisites
- **JDK 21**
- **MySQL Server** running on `localhost:3306`

### Run the Application

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

---

## API Usage

### 1. Register a Student

```bash
curl -X POST http://localhost:8080/api/auth/student/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Heet Shah",
    "email": "heet@school.com",
    "password": "password123"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/student/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "heet@school.com",
    "password": "password123"
  }'
```

### 3. Access Protected Student Endpoints

Pass the JWT returned from register/login in the `Authorization` header:

```bash
curl -X GET http://localhost:8080/api/student/dashboard \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```

```bash
curl -X GET http://localhost:8080/api/student/courses \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```
