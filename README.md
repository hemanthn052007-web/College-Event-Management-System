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

## Deploy to Render

This repository includes a `Dockerfile` and `render.yaml` Blueprint for quick deployment on Render (free tier):

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/hemanthn052007-web/College-Event-Management-System)

Or manually:
1. Go to [dashboard.render.com](https://dashboard.render.com) and sign in with GitHub.
2. Click **New + → Web Service** and select `hemanthn052007-web/College-Event-Management-System`.
3. Confirm **Language / Runtime** is **Docker** and **Instance Type** is **Free**.
4. Click **Create Web Service**.

> **Note:** On Render's free tier, the container uses in-memory H2 (`SPRING_DATASOURCE_URL`), so demo accounts and sample events are automatically seeded on every startup, and new registrations reset when the service restarts or redeploys. For permanent storage, attach a managed MySQL/PostgreSQL database and set `SPRING_DATASOURCE_URL` in Render's Environment settings.
