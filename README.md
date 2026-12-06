# StockFlow – Inventory and Order Management System

## 1. Project Overview

StockFlow is a web-based Inventory and Order Management System
developed using Java and Spring Boot.

The application helps businesses manage products, categories,
suppliers, inventory levels and purchase orders through a
centralised platform.

This project was developed as part of the Advanced Web
Development module at Dublin Business School.

## 2. Main Features

- Dashboard with inventory statistics
- Product management
- Category management
- Supplier management
- Stock In, Stock Out and stock adjustments
- Inventory activity history and filtering
- Low-stock alerts
- Purchase order creation and management
- Automatic stock updates when orders are received
- User authentication and role-based authorisation
- Input validation and exception handling
- Application logging
- Docker-based deployment

## 3. Technologies Used

| Technology | Purpose |
|------------|---------|
| Java 17 | Programming language |
| Spring Boot | Backend framework |
| Spring MVC | Web application architecture |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| Spring Security | Authentication and authorisation |
| Thymeleaf | Server-side HTML templates |
| Bootstrap 5 | User interface design |
| MySQL | Relational database |
| Maven | Dependency and build management |
| JUnit 5 | Automated testing |
| Mockito | Unit testing |
| Docker | Application containerisation |
| Git and GitHub | Version control |

## 4. Application Architecture

The application follows a layered MVC architecture.

Browser
|
Spring Security
|
Controller
|
Service
|
Repository
|
MySQL Database

- Controller: Handles HTTP requests and responses.
- Service: Contains business logic and validation.
- Repository: Handles database operations.
- Entity: Represents database tables and relationships.
- View: Displays information using Thymeleaf templates.

## 5. User Roles

The application supports two user roles.

| Feature | Admin | Staff |
|---------|-------|-------|
| Dashboard | Yes | Yes |
| View products | Yes | Yes |
| Create, edit and delete products | Yes | No |
| Manage categories | Yes | No |
| Manage suppliers | Yes | No |
| Stock management | Yes | Yes |
| Purchase order management | Yes | Yes |
| View low-stock alerts | Yes | Yes |

## 6. Database

The application uses a MySQL relational database.

The main database entities are:

- Product
- Category
- Supplier
- StockMovement
- PurchaseOrder
- PurchaseOrderItem

The database export is located at:

    database/init.sql

Docker automatically imports this file when the database
is initialised for the first time.

Database records are stored in a persistent Docker volume.

## 7. Running the Application with Docker

### Prerequisites

- Docker Desktop or a compatible Docker Engine
- Docker Compose
- Internet connection for the initial build

Java, Maven and MySQL do not need to be installed separately
when using Docker.

### Installation

1. Download or clone the project.

2. Open a terminal in the project directory.

3. Copy `.env.example` to `.env`.

macOS or Linux:

    cp .env.example .env

Windows PowerShell:

    Copy-Item .env.example .env

4. Open `.env` and configure the required passwords.

5. Start the application:

   docker compose up --build -d

6. Open the following address in a web browser:

   http://localhost:8080

### Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Administrator | admin | ADMIN_PASSWORD from .env |
| Staff | staff | STAFF_PASSWORD from .env |

### Stop the Application

    docker compose down

### Restart the Application

    docker compose up -d

### Rebuild After Source Code Changes

    docker compose up --build -d

### View Application Logs

    docker compose logs -f app

Note: Running `docker compose down -v` deletes the Docker
database volume and its stored records.

## 8. Running Locally Without Docker

### Requirements

- Java 17
- MySQL Server
- Maven Wrapper
- IntelliJ IDEA or another Java IDE

Create a MySQL database named:

    inventory_order_management

Import `database/init.sql` into the database.

Configure the following environment variables:

    DB_URL
    DB_USERNAME
    DB_PASSWORD
    ADMIN_PASSWORD
    STAFF_PASSWORD

Example database URL:

    jdbc:mysql://localhost:3306/inventory_order_management

Run the Spring Boot application from the IDE or use:

    ./mvnw spring-boot:run

On Windows:

    mvnw.cmd spring-boot:run

## 9. Automated Testing

The project includes 71 automated tests covering:

| Test Area | Number of Tests |
|-----------|-----------------|
| Product Service | 9 |
| Stock Movement Service | 14 |
| Purchase Order Service | 15 |
| Spring Security | 20 |
| Product Validation | 12 |
| Application Context | 1 |
| Total | 71 |

Run the tests using:

    ./mvnw clean test

The application context test requires a running MySQL
database and configured database environment variables.

The service tests use Mockito to isolate business logic
from database dependencies.

## 10. Security

The application implements the following security controls:

- Spring Security authentication
- Role-based access control
- BCrypt password encoding
- CSRF protection
- Environment-based credential configuration
- Server-side input validation
- Restricted access to administrative operations
- Custom error pages

User accounts are configured using in-memory authentication.

Sensitive credentials are excluded from version control.

## 11. Error Handling and Logging

The application includes centralised exception handling
using GlobalExceptionHandler.

Custom error pages are provided for:

- 400 Bad Request
- 403 Forbidden
- 404 Not Found
- 500 Internal Server Error

Application logging is implemented using SLF4J and Logback.

Logs include business operations, warnings and errors.
Log rotation is configured to control log file sizes.

## 12. Deployment

The application supports both development and production
configurations.

- application.properties: Default configuration
- application-prod.properties: Production configuration
- Dockerfile: Builds and packages the application
- compose.yaml: Manages application and database containers
- .env.example: Environment variable template
- database/init.sql: Database initialisation script

The production configuration validates the existing database
schema rather than automatically modifying it.

Database schema changes must therefore be applied separately.

### Login Credentials

StockFlow provides two predefined user accounts:

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | Value of `ADMIN_PASSWORD` in `.env` |
| Staff | `staff` | Value of `STAFF_PASSWORD` in `.env` |

**Note:** Usernames are fixed and case-sensitive. Passwords can be configured through the `.env` file before starting the application.

## 13. Author

Prajwol Shrestha

