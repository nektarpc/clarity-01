# Personal & Family Budget Management System

A desktop financial management application for individuals and families. The JavaFX client communicates with a Spring Boot REST API; only the backend connects to MySQL.

## Features

- BCrypt password hashing and JWT access tokens.
- Personal and household income and expense records, with category and date filtering through the API.
- Monthly and category budgets with remaining totals and an 80% warning threshold.
- Savings goals with contributions and automatic completion status.
- Households with registered-member invites and membership-based access checks.
- Monthly analysis, expense category breakdown, six-month trends API, CSV export, and PDF export.
- JavaFX dashboard with charts, recent transaction editing, budgets, goals, household management, analytics, and reports.
- Responsive browser client in `web/`, ready to deploy as a static site and use the same REST API.

Household records are included only for authenticated members. Personal records remain private. Household administrators control membership and shared budget administration.

## Requirements

- JDK 21
- Apache Maven 3.9 or later
- MySQL Server 8.0

The Maven Daemon distribution also contains a Maven command script. If that is what you installed on Windows, set `$mvn` to its `mvn\bin\mvn.cmd` path and use `& $mvn` in place of `mvn` in the commands below.

## Database setup

Create the database and application account in MySQL Workbench while connected as `root`:

```sql
CREATE DATABASE budget_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'budget_app'@'localhost' IDENTIFIED BY 'choose-a-local-password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON budget_db.* TO 'budget_app'@'localhost';
```

Flyway applies versioned migrations at backend startup. `V1` creates the normalized schema; `V2` adds default categories. Migrations preserve existing data and do not drop tables.

## Run on Windows

Open PowerShell in the repository root. Set database credentials and generate a random signing key for this backend session:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/budget_db?serverTimezone=UTC'
$env:DB_USERNAME = 'budget_app'
$env:DB_PASSWORD = 'your-actual-local-password'
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$keyBytes = New-Object byte[] 32
$rng.GetBytes($keyBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
$rng.Dispose()
```

Start the API and leave this terminal open:

```powershell
mvn -f backend/pom.xml spring-boot:run
```

In a second PowerShell window, start the desktop client:

```powershell
mvn -f desktop/pom.xml javafx:run
```

The API listens on port `8080`. The desktop client defaults to `http://localhost:8080`; set `API_BASE_URL` to change it. The JWT key is intentionally session-scoped; restarting the backend invalidates existing tokens, so sign in again.

## Build and test

```powershell
mvn -f backend/pom.xml test
mvn -f desktop/pom.xml package
```

## Documentation

- [Presentation and demo guide](documentation/presentation-guide.md)
- [Architecture and database relationships](documentation/architecture.md)
- [REST API reference](documentation/api.md)
- [Database notes](database/README.md)
- [Browser demo deployment](documentation/web-deployment.md)

## Current project scope

Authentication, transaction entry and editing, monthly budgets, savings goals, household membership and shared records, analytics, CSV/PDF reports, and the JavaFX navigation are implemented. The report tests cover monthly calculations and safe zero-income handling. The project is a university-ready foundation; review the presentation guide's known limitations before describing it as production-ready.

## Security

Use a unique local database password and keep it out of source control. Never commit `.env` files, passwords, or JWT signing keys. Passwords are stored as BCrypt hashes. The desktop application never connects directly to MySQL.
