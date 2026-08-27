# Resource Booking System

A secure RESTful backend application built with **Java and Spring Boot** for managing resources and user reservations. The system provides JWT-based authentication, role-based authorization, reservation management, resource management, validation, filtering, pagination, sorting, and centralized exception handling.

## 🚀 Key Features

* 🔐 JWT-based authentication and authorization
* 👥 Role-based access control with `USER` and `ADMIN` roles
* 📦 Resource management
* 📅 Reservation/booking management
* 🔒 Users can access their own reservations
* 👑 Admin users have privileged resource and reservation access
* ✅ Request validation using Jakarta Bean Validation
* 🔎 Reservation filtering by status and price range
* 📄 Pagination and sorting support
* ⚠️ Centralized global exception handling
* 🧩 DTO-based request/response architecture
* 🗄️ PostgreSQL database integration using Spring Data JPA/Hibernate
* 📖 Swagger/OpenAPI API documentation
* 🔑 Sensitive database and JWT configuration externalized through environment variables

## 🛠️ Tech Stack

| Technology         | Usage                          |
| ------------------ | ------------------------------ |
| Java               | Application development        |
| Spring Boot        | REST API development           |
| Spring Security    | Authentication & authorization |
| JWT                | Stateless authentication       |
| Spring Data JPA    | Data access layer              |
| Hibernate          | ORM                            |
| PostgreSQL         | Relational database            |
| Maven              | Dependency management & build  |
| Swagger / OpenAPI  | API documentation              |
| Jakarta Validation | Request validation             |
| Git / GitHub       | Version control                |

## 🏗️ Architecture

The application follows a layered backend architecture:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL Database
```

DTOs are used at the API boundary to keep request/response models separate from persistence entities.

### Main Layers

* **Controller** — Exposes REST endpoints and handles HTTP requests.
* **Service** — Contains business logic and authorization-related operations.
* **Repository** — Handles database operations using Spring Data JPA.
* **Entity** — Represents persistent database models.
* **DTO** — Defines API request and response structures.
* **Security** — Handles JWT authentication and role-based authorization.
* **Exception Handling** — Provides consistent API error responses.

## 🔐 Authentication & Authorization

The API uses **JWT Bearer authentication**.

After successful authentication, the client receives a JWT token. Protected endpoints require the token in the request header:

```text
Authorization: Bearer <JWT_TOKEN>
```

### Roles

#### USER

Users can:

* View available resources
* Create reservations
* View their own reservations
* Update their own reservations where permitted
* Delete their own reservations where permitted

#### ADMIN

Administrators have elevated privileges and can:

* Manage resources
* View and manage reservations
* Access administrative operations protected by role-based authorization

Authorization is enforced using Spring Security and method-level security such as:

```java
@PreAuthorize("hasRole('ADMIN')")
```

and:

```java
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
```

## 📚 API Overview

### Authentication

| Method | Endpoint         | Description                 |
| ------ | ---------------- | --------------------------- |
| POST   | `/auth/register` | Register a new user         |
| POST   | `/auth/login`    | Authenticate and obtain JWT |

### Resources

| Method | Endpoint          | Access       |
| ------ | ----------------- | ------------ |
| GET    | `/resources`      | USER / ADMIN |
| GET    | `/resources/{id}` | USER / ADMIN |
| POST   | `/resources`      | ADMIN        |
| PUT    | `/resources/{id}` | ADMIN        |
| DELETE | `/resources/{id}` | ADMIN        |

### Reservations

| Method | Endpoint             | Description                                             |
| ------ | -------------------- | ------------------------------------------------------- |
| POST   | `/reservations`      | Create a reservation                                    |
| GET    | `/reservations`      | Retrieve reservations with filtering/pagination/sorting |
| GET    | `/reservations/{id}` | Retrieve a reservation                                  |
| PUT    | `/reservations/{id}` | Update a reservation                                    |
| DELETE | `/reservations/{id}` | Delete a reservation                                    |

### Reservation Filtering & Pagination

The reservation listing API supports parameters such as:

```text
status
minPrice
maxPrice
page
size
sortBy
sortDirection
```

Example:

```text
GET /reservations?status=CONFIRMED&page=0&size=10&sortBy=id&sortDirection=asc
```

## ✅ Validation & Error Handling

The application uses Jakarta Bean Validation to validate incoming request data.

Examples include:

```java
@NotBlank
@Size
@Min
@Valid
```

A centralized exception-handling mechanism provides consistent responses for validation errors, missing resources, unauthorized access, and other application exceptions.

## 🗄️ Database

The application uses **PostgreSQL** with **Spring Data JPA** and **Hibernate**.

Database configuration is externalized through environment variables instead of storing sensitive credentials directly in source control.

Supported configuration:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
JWT_EXPIRATION
```

Example:

```text
DB_URL=jdbc:postgresql://localhost:5432/resource_booking_db
DB_USERNAME=postgres
DB_PASSWORD=<your-password>
JWT_SECRET=<your-secret>
JWT_EXPIRATION=86400000
```

> Never commit real database passwords or JWT secrets to GitHub.

## ▶️ Running the Application

### Prerequisites

Make sure the following are installed:

* Java 17+
* Maven
* PostgreSQL
* Git

### 1. Clone the repository

```bash
git clone <repository-url>
cd <project-directory>
```

### 2. Create the PostgreSQL database

Create a database named:

```text
resource_booking_db
```

### 3. Configure environment variables

Set the required database and JWT environment variables:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
JWT_EXPIRATION
```

### 4. Build the project

Windows:

```bash
mvnw.cmd clean install
```

Linux/macOS:

```bash
./mvnw clean install
```

### 5. Run the application

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application runs on:

```text
http://localhost:8082
```

## 📖 API Documentation

Swagger/OpenAPI documentation is available when the application is running.

Open:

```text
http://localhost:8082/swagger-ui/index.html
```

Use the **Authorize** button in Swagger UI to provide the JWT Bearer token when testing protected endpoints.

## 🔄 Typical API Flow

```text
Register User
      ↓
Login
      ↓
Receive JWT
      ↓
Authorize with Bearer Token
      ↓
Access Protected APIs
      ↓
Manage Resources / Reservations
```

## 🧪 API Testing

The API can be tested using:

* Swagger UI
* Postman
* cURL

Protected requests should include:

```text
Authorization: Bearer <JWT_TOKEN>
```

The application also supports negative testing scenarios such as:

* Invalid credentials
* Missing JWT
* Invalid JWT
* Insufficient role/authorization
* Invalid request data
* Non-existent resource/reservation IDs

## 🔒 Security Considerations

The project follows several security-focused practices:

* JWT-based stateless authentication
* Role-based endpoint protection
* Password hashing through Spring Security
* No hardcoded database password
* No hardcoded JWT secret
* Environment-based configuration for sensitive values
* Method-level authorization for protected operations

## 📌 Project Highlights

This project demonstrates practical backend development using the Spring ecosystem, including:

**REST APIs → Spring Boot → Spring Security → JWT → JPA/Hibernate → PostgreSQL → DTOs → Validation → Exception Handling → Swagger/OpenAPI**

It is designed with a clean layered architecture and focuses on secure, maintainable, and production-oriented backend development.

## 👨‍💻 Author

**Shibananda Rout**

Java Backend Developer | Java | Spring Boot | REST APIs | Spring Security | JWT | PostgreSQL | JPA/Hibernate

---

⭐ If you find this project useful, feel free to explore the repository and its API implementation.
