# CareerBridge — Job Portal Web Application

A full-stack Job Portal web application built with **Java**, **Spring Boot Web MVC**, **Embedded Apache Tomcat**, **Spring JDBC (`JdbcTemplate`)**, **PostgreSQL**, and an organized **React (HTML5, CSS3, ES6+ JavaScript)** frontend.

## Architecture Overview

### Backend (`backend/`)
Follows strict layered architecture:
- **`model/` & `dto/`**: Domain POJOs (`User`, `Job`, `JobApplication`), enums (`Role`, `EmploymentType`, `ApplicationStatus`), and validated request/response DTO records.
- **`repository/` & `repository/mapper/`**: Parameterized SQL queries using `JdbcTemplate` / `NamedParameterJdbcTemplate` and dedicated `RowMapper` classes (no JPA/Hibernate).
- **`service/` & `service/impl/`**: Business rules, `@Transactional` boundaries, duplicate-application prevention, and PBKDF2 password hashing.
- **`controller/`**: Spring Web MVC `@RestController` endpoints (`AuthController`, `JobController`, `ApplicantApplicationController`, `AdminController`).
- **`config/` & `exception/`**: Session-based authentication (`HttpSession` + `AuthInterceptor`), CORS configuration (`WebMvcConfig`), startup data seeding (`DataSeeder`), and centralized `@RestControllerAdvice` JSON error handling (`GlobalExceptionHandler`).

### Frontend (`frontend/`)
Organized React SPA built with Vite:
- **`src/api/`**: Centralized `fetch` client (`apiClient.js`) and domain API modules (`authApi.js`, `jobApi.js`, `applicationApi.js`, `adminApi.js`).
- **`src/context/` & `src/hooks/`**: Authentication context and reusable data hooks.
- **`src/components/`**: Modular UI grouped into `layout/`, `common/`, `jobs/`, and `applications/`.
- **`src/pages/`**: Route pages for Applicant and Admin workflows.
- **`src/styles/`**: CSS variables (`variables.css`), layout styles (`global.css`), and form styles (`forms.css`).

---

## Prerequisites
- **Java 21+** (tested with Java 25)
- **Maven 3.9+**
- **PostgreSQL** (running locally on port `5432`, or custom URL via env vars)
- **Node.js 18+ / npm**

---

## 1. PostgreSQL Setup

Create a PostgreSQL database named `job_portal`:

```sql
CREATE DATABASE job_portal;
```

Spring Boot automatically executes `backend/src/main/resources/schema.sql` on startup and seeds sample jobs plus demo accounts via `DataSeeder`.

### Environment Variables (Optional)
Default values in `backend/src/main/resources/application.properties`:
- `DB_URL` (default: `jdbc:postgresql://localhost:5432/job_portal`)
- `DB_USERNAME` (default: `postgres`)
- `DB_PASSWORD` (default: `postgres`)
- `SERVER_PORT` (default: `8080`)
- `CORS_ALLOWED_ORIGINS` (default: `http://localhost:5173`)

---

## 2. Running the Application

### Start Backend (Embedded Apache Tomcat on port `8080`)
Run the packaged JAR directly (no global `mvn` required):
```powershell
cd backend
java -jar target\job-portal-backend-0.0.1-SNAPSHOT.jar
```
Or, if Maven is on your `PATH`:
```powershell
cd backend
mvn spring-boot:run
```

### Start Frontend (Vite Dev Server on port `5173`)
```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```
*(Use `npm.cmd` in Windows PowerShell if script execution policy restricts `npm.ps1`.)*

Open **http://localhost:5173** in your browser. Vite proxies `/api/*` calls to `http://localhost:8080`.

### Single-Server Production Packaging (Optional)
To serve the built React app directly from Spring Boot's Embedded Apache Tomcat:
```powershell
cd frontend
npm run build
Copy-Item -Recurse -Force dist\* ..\backend\src\main\resources\static\
cd ..\backend
mvn clean package
java -jar target\job-portal-backend-0.0.1-SNAPSHOT.jar
```
Then open **http://localhost:8080**.

---

## 3. Demo Accounts (Seeded on Startup)

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@jobportal.com` | `Admin@123` |
| **Applicant** | `applicant@jobportal.com` | `Applicant@123` |

---

## 4. Running Tests & Builds

- **Backend Integration Tests** (runs with H2 in PostgreSQL compatibility mode):
  ```powershell
  cd backend
  mvn test
  ```
- **Frontend Production Build**:
  ```powershell
  cd frontend
  npm run build
  ```
