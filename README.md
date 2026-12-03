# Cold Chain Monitoring System

A Java-based Cold Chain Monitoring System designed to manage temperature-sensitive products across warehouse storage, inventory operations, and transportation. The application provides role-based access, shipment tracking, simulated sensor monitoring, automated alerts, and operational reports through a centralized platform.

The project includes a Spring Boot web application and a separate Java Swing desktop client that communicates with the same backend.

## Project Overview

Cold Chain Monitoring helps manage products that require controlled environmental conditions during storage and transportation.

The system supports multiple user roles and provides tools for inventory management, shipment operations, environmental monitoring, alert handling, and reporting.

Temperature, humidity, and GPS readings are simulated by software for demonstration purposes. The current implementation does not connect to physical IoT sensors.

## Key Features

### 1. Authentication and Security
- User authentication with BCrypt password hashing.
- Role-based access control using Spring Security.
- Multi-Factor Authentication (MFA) demonstration flow.
- MFA expiry and maximum-attempt restrictions.
- CSRF protection and session management.
- User activation and deactivation.
- Audit logging for administrative operations.

### 2. Role-Based User Management

The system supports seven user roles:

- Administrator
- Warehouse Manager
- Transport Manager
- Driver
- Hospital Staff
- Supplier
- Quality Inspector

Each role has access to specific dashboards and authorized operations.

### 3. Inventory Management
- Product creation and management.
- Batch-level inventory tracking.
- Inventory search and pagination.
- Low-stock monitoring.
- Expiry and expired-batch identification.
- Stock reservation for shipments.
- Product and batch information management.

### 4. Shipment Management
- Shipment creation with unique tracking numbers.
- Shipment assignment and management.
- Shipment status transitions.
- Shipment status history.
- Stock reservation and release.
- Delivery confirmation.
- Received quantity tracking.
- Delivery discrepancy detection.
- Shipment search and filtering.

### 5. Environmental Monitoring
- Simulated temperature readings.
- Simulated humidity readings.
- Simulated GPS location updates.
- Product-specific environmental thresholds.
- Temperature history charts.
- Detection of out-of-range readings.
- Stale sensor and delayed shipment detection.

### 6. Alert Management
- Environmental and operational alerts.
- Alert severity and status tracking.
- Alert acknowledgement.
- Investigation notes.
- Alert resolution with notes.
- Duplicate unresolved alert prevention.

### 7. Reports and Analytics
- Role-restricted reports.
- Date and text-based filtering.
- Paginated report views.
- CSV report export.
- Protection against spreadsheet formula injection in CSV exports.

## Technology Stack

### Backend
- Java 21
- Spring Boot 3.5.6
- Spring MVC
- Spring Security
- Spring JDBC
- JdbcTemplate

### Web Frontend
- HTML5
- CSS3
- Thymeleaf

### Desktop Application
- Java Swing

### Database
- PostgreSQL

### Testing and Development
- JUnit
- Maven
- Git
- GitHub
- IntelliJ IDEA / VS Code

## System Architecture

The project contains two client interfaces connected to a shared Spring Boot backend.

```text
             Web Browser
                  |
          HTML / CSS / Thymeleaf
                  |
                  |
             Spring Boot
                  |
        +---------+----------+
        |         |          |
     Security  Business   Monitoring
      Layer     Logic       Services
        |         |          |
        +---------+----------+
                  |
          JdbcTemplate
                  |
              PostgreSQL


           Java Swing Client
                  |
              API Client
                  |
             HTTP Requests
                  |
          Spring Boot Backend
                  |
              PostgreSQL
```

The Swing desktop client communicates with the backend through HTTP requests and does not access the database directly.

## Project Structure

```text
coldchain-web/
|
+-- src/
|   +-- main/
|   |   +-- java/com/coldchain/
|   |   |   +-- web/          # Spring Boot controllers, services and security
|   |   |   +-- gui/          # Java Swing desktop client
|   |   |   +-- api/          # Web MVC JSON support
|   |   |
|   |   +-- resources/
|   |       +-- templates/   # Thymeleaf HTML templates
|   |       +-- static/css/  # Application stylesheets
|   |       +-- schema.sql   # Database schema
|   |       +-- application.properties
|   |
|   +-- test/                # Unit tests
|
+-- pom.xml
+-- .gitignore
+-- .env.example
+-- README.md
```

## Getting Started

### Prerequisites

Install the following:

- JDK 21 or later
- Apache Maven 3.9+
- PostgreSQL
- Git
- IntelliJ IDEA or VS Code

### 1. Clone the Repository

Replace the repository URL with your personal GitHub repository URL.

```bash
git clone https://github.com/YOUR_USERNAME/cold-chain-monitoring.git
```

### 2. Navigate to the Project Directory

```bash
cd cold-chain-monitoring/coldchain-web
```

Adjust the path if you upload the contents of `coldchain-web` directly into the repository root.

### 3. Configure PostgreSQL

Create a database named:

```sql
CREATE DATABASE coldchain_db;
```

The application initializes its own `coldchain_web` schema using `schema.sql`.

### 4. Configure Environment Variables

Set your local PostgreSQL password before running the application.

**Windows CMD:**

```cmd
set DB_USERNAME=postgres
set DB_PASSWORD=your_postgresql_password
```

Optional configuration:

```cmd
set DB_URL=jdbc:postgresql://localhost:5432/coldchain_db?currentSchema=coldchain_web
set MFA_CODE=123456
set DEMO_PASSWORD=your_local_demo_password
```

Do not commit real passwords or credentials to GitHub.

### 5. Run Tests

```bash
mvn test
```

### 6. Start the Spring Boot Application

```bash
mvn spring-boot:run
```

The web application runs at:

```text
http://localhost:8080
```

### 7. Run the Java Swing Desktop Client

Start the Spring Boot backend first.

Open another terminal in the project directory and execute:

```bash
mvn compile exec:java -Dexec.mainClass=com.coldchain.gui.SwingApp
```

The desktop client connects to the backend at:

```text
http://localhost:8080
```

To use another backend address, configure the `coldchain.url` Java system property.

## Demo and Simulation

The application includes demonstration data and simulated environmental monitoring.

- Temperature readings are generated by software.
- Humidity readings are generated by software.
- GPS positions are simulated.
- Monitoring runs at a configurable interval.
- Alerts are generated based on configured operational rules.

No physical IoT sensors or external GPS hardware are required for the current prototype.

Demo accounts and MFA settings are configured for local development. They must not be treated as production credentials.

## Testing and Verification

The project includes unit tests for:

- Business rules and validation.
- MFA functionality.
- CSV handling.
- JSON-related functionality.
- Inventory and shipment-related rules.

**Verification limitations:**

- Database-backed integration tests are not yet available.
- A complete end-to-end test against a real PostgreSQL environment has not been verified in the supplied project documentation.
- The Swing client has additional local smoke-test coverage, but this does not replace testing against the actual backend and database.

## Future Enhancements

- Integration with physical IoT temperature and humidity sensors.
- Real-time GPS tracking through external devices.
- Email or SMS notifications for critical alerts.
- Advanced analytics and monitoring dashboards.
- Expanded integration and end-to-end testing.

## Learning Outcomes

This project provided practical experience in:

- Java application development.
- Spring Boot and Spring MVC.
- Spring Security and role-based authorization.
- PostgreSQL database design and integration.
- JDBC and JdbcTemplate.
- Thymeleaf-based web development.
- Java Swing desktop application development.
- HTTP communication between frontend clients and backend services.
- Inventory and shipment management workflows.
- Testing and application security concepts.

## Author

**Vyshnavi Ponapati**

- GitHub: https://github.com/Vyshnavi262007
- LinkedIn: https://www.linkedin.com/in/vyshnavi-ponapati-545901320/
- Portfolio: https://incredible-semifreddo-d1392b.netlify.app/

## Project Background

Originally developed as a collaborative academic project, this repository is maintained as part of my personal development portfolio.

---

Thank you for visiting this repository!
