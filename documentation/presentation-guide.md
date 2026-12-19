# University presentation guide

## Project summary

**Personal & Family Budget Management System** helps a person or household record income and expenses, plan spending, track savings goals, and review monthly financial performance. The desktop client is JavaFX; a Spring Boot REST API owns business rules and MySQL access.

## Suggested 7-minute demonstration

1. **Architecture (1 minute):** show the repository layout and explain that JavaFX calls REST endpoints; only Spring Boot connects to MySQL.
2. **Security (1 minute):** register or sign in. Explain BCrypt password hashing, expiring JWT access tokens, and protected endpoints.
3. **Transactions (1 minute):** add an expense and an income. Show categories, date, and that the dashboard totals update.
4. **Budgets (1 minute):** create a monthly limit; add an expense to the same category and explain actual spend, remaining amount, and the 80% warning.
5. **Savings goals (1 minute):** make a target, add a contribution, and show progress/completion.
6. **Household (1 minute):** create a household, register a second test account, invite that account by email, and record a shared transaction. Explain membership checks.
7. **Analytics and reports (1 minute):** show category and month comparison charts, then export CSV and PDF.

Use fictitious values and test accounts for a classroom demo. Ensure MySQL and the backend are running before opening the desktop client. Keep the JWT secret and database password private.

## Suggested team-of-three work split

- **Student 1 — Backend and security:** authentication, authorization, REST controllers/services, validation, and API tests.
- **Student 2 — Persistence and analysis:** schema/migrations, household data isolation, financial calculations, reports/exports, and repository tests.
- **Student 3 — Desktop and integration:** JavaFX/FXML screens, charts, async API client, input validation, and usability checks.

All three should review the API contract and run the full build together before the presentation.

## Design decisions to explain

- The desktop never talks directly to MySQL; backend services centralize validation and financial calculations.
- `BigDecimal` and `DECIMAL(15,2)` protect monetary arithmetic from binary floating-point errors.
- Flyway migrations preserve schema history and existing data.
- Household records are linked to household IDs and only returned to current members; household totals count each shared transaction once.
- JWT is stateless and held only in desktop memory for this implementation.

## Current limitations to disclose

- Authentication uses one-hour access tokens without refresh tokens or persistent token storage.
- The desktop transaction list shows recent entries; the REST API supports pagination and filters, but the UI does not yet expose the complete searchable transaction history.
- Household membership can add existing registered accounts; invitation email delivery and pending invitations are not implemented.
- CSV/PDF exports cover the monthly summary and expense breakdown; advanced report templates and localization are not implemented.
- Settings and role administration are intentionally small in this university scope. The project is a course deliverable, not audited financial software.

## Build checks

Run backend tests with `mvn -f backend/pom.xml test`, build desktop with `mvn -f desktop/pom.xml package`, and test the demo flow against a fresh local database before presenting. Do not use real bank credentials or sensitive family financial data in the demo.
