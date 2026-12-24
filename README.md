# CampusPulse — College Event Management System

A simple, well-commented **College Event Management System** built with **Java 17, Spring Boot 3.3.5, Spring Security 6, Thymeleaf, Bootstrap 5, Maven, and H2 Database** (with optional MySQL support).

## Features

### Admin
- Log in to the Admin Dashboard
- Add, edit, and delete events
- View registered students for each event
- Prevent lowering seat limits below existing registrations

### Student
- Sign up and log in
- Browse upcoming events with keyword search and category filter (`Technical`, `Cultural`, `Sports`)
- View full event details and live seat availability
- Register for or cancel an event
- View **My Events**

### Rules & Validation
- Students cannot register twice for the same event (enforced in both service logic and a database unique constraint)
- Registration closes when seats are full or the last date has passed
- All forms validate inputs and display clear inline error messages

## Sample Accounts (Auto-seeded on first run)

| Role | Email | Password |
| :--- | :--- | :--- |
| Admin | `admin@college.edu` | `admin123` |
| Student | `aarav@college.edu` | `student123` |
| Student | `priya@college.edu` | `student123` |

## Running in VS Code

1. Install **JDK 17** and **Maven**.
2. Install VS Code extensions:
   - **Extension Pack for Java** (`vscjava.vscode-java-pack`)
   - **Spring Boot Extension Pack** (`vmware.vscode-boot-dev-pack`)
3. Open this folder in VS Code and run `CollegeEventApplication.java` (or run `mvn spring-boot:run`).
4. Visit `http://localhost:8080` (H2 Console: `http://localhost:8080/h2-console`).

### H2 Console Settings
- **JDBC URL:** `jdbc:h2:file:./data/college_events_db;AUTO_SERVER=TRUE`
- **User Name:** `sa`
- **Password:** *(leave blank)*

## Optional: Switch to MySQL
Uncomment `mysql-connector-j` in `pom.xml` and update `spring.datasource.*` in `src/main/resources/application.properties`.
