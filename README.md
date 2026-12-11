# StockFlow – Inventory and Order Management System

## 1. Project Overview

StockFlow is a web-based Inventory and Order Management System developed using Java and Spring Boot.

The application helps businesses manage products, categories, suppliers, inventory levels, purchase orders and user accounts through a centralised platform.

The system provides different access permissions for administrators and staff, allowing businesses to manage inventory operations securely.

This project was developed as part of the Advanced Web Development module at Dublin Business School.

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
- Database-based user authentication
- Role-based authorisation
- User account creation and management
- Administrator-assisted password reset
- User account deletion
- Forgotten password instructions
- Automatic authentication table initialisation
- Responsive user interface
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
| Spring JDBC | Database-based user management |
| Thymeleaf | Server-side HTML templates |
| HTML and CSS | User interface development |
| Bootstrap 5 | Responsive user interface |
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
- Security: Handles authentication, password encoding and access permissions.

User authentication and account management are handled using Spring Security and JdbcUserDetailsManager.

## 5. User Roles

The application supports two user roles: Administrator and Staff.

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
| View registered users | Yes | No |
| Create user accounts | Yes | No |
| Assign user roles | Yes | No |
| Reset user passwords | Yes | No |
| Delete user accounts | Yes | No |

Administrative routes are protected through Spring Security. Staff members cannot access restricted pages by manually entering their URLs.

## 6. User Management

Administrators can access the User Management page from the dashboard.

The following operations are supported:

- View registered user accounts.
- Create new administrator or staff accounts.
- View assigned roles and account status.
- Reset passwords.
- Delete user accounts.

Passwords must contain at least eight characters. Duplicate usernames and invalid account roles are rejected through server-side validation.

The default administrator account is protected from deletion. Administrators are also prevented from deleting their own accounts.

### Password Recovery

Users who forget their passwords can select the Forgot Password option on the login page.

The application instructs the user to contact the system administrator, who can reset the password through the User Management page.

Email-based password recovery is not implemented.

### Password Storage

Passwords are encoded using BCrypt before being stored in the database.

Created accounts and updated passwords remain available after the application restarts.

## 7. Database

The application uses a MySQL relational database.

### Inventory Tables

- categories
- products
- suppliers
- stock_movements
- purchase_orders
- purchase_order_items

### Authentication Tables

- users
- authorities

The users table stores usernames, encoded passwords and account status.

The authorities table stores the roles assigned to user accounts.

### Database Initialisation

The database export is located at:

    database/init.sql

The authentication table initialisation script is located at:

    src/main/resources/schema.sql

Spring Boot executes schema.sql during application startup to create the authentication tables if they do not already exist.

In the default development configuration, Hibernate creates or updates the inventory tables.

The default administrator and staff accounts are created automatically if they do not already exist.

Existing user accounts and passwords are not overwritten during application startup.

## 8. Running the Application with Docker

### Prerequisites

- Docker Desktop or a compatible Docker Engine
- Docker Compose
- Internet connection for the initial build

Java, Maven and MySQL do not need to be installed separately when using Docker.

### Installation

1. Download or clone the project.

2. Open a terminal in the project directory.

3. Copy `.env.example` to `.env`.

macOS or Linux:

    cp .env.example .env

Windows PowerShell:

    Copy-Item .env.example .env

4. Open `.env` and configure the required database and account passwords.

5. Start the application:

   docker compose up --build -d

6. Open the following address in a web browser:

   http://localhost:8080

### Initial Login Credentials

| Role | Username | Initial Password |
|------|----------|----------|
| Administrator | admin | ADMIN_PASSWORD from .env |
| Staff | staff | STAFF_PASSWORD from .env |

These passwords are used when the default accounts are created for the first time.

Once an account exists in the database, its password can be reset through the User Management page.

Changing the password in the .env file does not overwrite an existing account password.

### Stop the Application

    docker compose down

### Restart the Application

    docker compose up -d

### Rebuild After Source Code Changes

    docker compose up --build -d

### View Application Logs

    docker compose logs -f app

Database records are stored in a persistent Docker volume.

Warning: Running `docker compose down -v` deletes the Docker database volume and its stored records.

The Docker configuration was prepared during development. Compatibility with the latest database authentication changes should be verified before deployment.

## 9. Running Locally Without Docker

### Requirements

- Java 17
- MySQL Server
- Maven Wrapper
- IntelliJ IDEA or another Java IDE

Create a MySQL database:

    CREATE DATABASE IF NOT EXISTS inventory_order_management;

Configure the following environment variables:

    DB_URL
    DB_USERNAME
    DB_PASSWORD
    ADMIN_PASSWORD
    STAFF_PASSWORD

Example database URL:

    jdbc:mysql://localhost:3306/inventory_order_management

The default development configuration automatically creates or updates the inventory tables using Hibernate.

The authentication tables are created using schema.sql.

Importing database/init.sql is optional if existing demonstration inventory records are required. The database export should only be imported into a new or disposable database because it contains statements that replace existing tables.

Run the Spring Boot application from the IDE or use:

    ./mvnw spring-boot:run

On Windows:

    mvnw.cmd spring-boot:run

Open:

    http://localhost:8080

## 10. Automated Testing

The original automated test suite contains 71 tests covering:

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

The application context test requires a running MySQL database and configured environment variables.

The service tests use Mockito to isolate business logic from database dependencies.

The automated test suite should be rerun following the changes to database authentication and user management.

### Manual Testing

The user management functionality was also tested manually, including:

- Administrator and staff login
- User account creation
- Duplicate username validation
- Password validation
- Password reset
- User account deletion
- Restricted access to administrative pages
- Forgotten password instructions
- Login and logout functionality
- Account persistence after application restart

## 11. Security

The application implements the following security controls:

- Spring Security authentication
- Database-based user authentication
- Role-based access control
- BCrypt password encoding
- CSRF protection
- Environment-based credential configuration
- Server-side input validation
- Restricted access to administrative operations
- Administrator account deletion protection
- Custom error pages

User accounts are stored in the MySQL database instead of using in-memory authentication.

Database credentials and initial account passwords are configured through environment variables rather than hardcoded into the source code.

Sensitive configuration files, database credentials and actual user password hashes should not be committed to version control.

## 12. Error Handling and Logging

The application includes centralised exception handling using GlobalExceptionHandler.

Custom error pages are provided for:

- 400 Bad Request
- 403 Forbidden
- 404 Not Found
- 500 Internal Server Error

Application logging is implemented using SLF4J and Logback.

Logs include business operations, warnings and errors.

Log rotation is configured to control log file sizes.

The application log file is located at:

    logs/inventory-management.log

## 13. Deployment

The application includes both development and production configurations.

| File | Purpose |
|------|---------|
| application.properties | Default application configuration |
| application-prod.properties | Production configuration |
| schema.sql | Authentication table initialisation |
| Dockerfile | Builds and packages the application |
| compose.yaml | Manages application and database containers |
| .env.example | Environment variable template |
| database/init.sql | Inventory database initialisation script |

The default development configuration uses Hibernate to create or update database tables.

The production configuration was designed to validate the existing inventory database schema rather than automatically modify it.

The required database tables must be available before the application can run successfully in production.

## 14. Known Limitations and Future Improvements

The current application provides the main functionality required for inventory and order management. However, several improvements could be introduced in the future.

- Email-based password recovery.
- Allow users to change their own passwords.
- Account activation and deactivation.
- Additional automated tests for user management.
- Improved inventory reporting and data visualisation.
- Database migration management using Flyway or Liquibase.
- Application performance optimisation.
- Immediate session invalidation when a user account is deleted.
- Prevent automatic recreation of the default staff account after deletion.

Currently, the default staff account is recreated during application startup if it has been deleted.

Deleting an account prevents future logins but does not automatically terminate an existing authenticated session.

## 15. Author

Prajwol Shrestha

