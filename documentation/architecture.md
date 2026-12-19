# Architecture and database relationships

## Application layers

The repository contains two independent Maven applications:

- `backend` — Spring Boot REST API, authentication, validation, financial calculations, authorization, and MySQL persistence.
- `desktop` — JavaFX/FXML client. All API calls use Java's asynchronous `HttpClient`; JavaFX event handlers do not make blocking network calls.

The backend follows controller, service, repository, entity, and DTO layers. Controllers bind HTTP inputs and outputs. Services own calculations and access checks. Repositories use Spring Data JPA. Hibernate validates the Flyway schema; it does not create or erase tables.

## Data model

- `users` stores login identities and BCrypt password hashes.
- `households` records household ownership; `household_members` grants household-specific ADMIN or MEMBER access.
- `categories` contains seeded global income and expense categories, with room for user-owned categories.
- `financial_transactions` belongs to one user and may optionally be shared through a household. A shared row is counted once in household totals.
- `budgets` belongs to its creator and may be personal or shared with a household. Category `NULL` means the full monthly budget.
- `savings_goals` belongs to its creator and may be personal or shared with a household.

Money uses `DECIMAL(15,2)` and Java `BigDecimal`. Household-scoped reads and writes check the authenticated user's current membership. Personal records are queried separately from household records.

## Security flow

Registration hashes passwords with BCrypt. Login returns a signed JWT with a one-hour expiry. API requests outside `/api/auth/**` require a valid bearer token. The token is held in desktop memory only and cleared at sign-out. The JWT secret is read from `JWT_SECRET` and must be a Base64-encoded key of at least 256 bits.

## Migrations

`V1__initial_schema.sql` defines the base relational schema and constraints. `V2__seed_default_categories.sql` inserts default category rows. New schema changes must be added as later Flyway migrations; do not edit a migration after it has been applied to a shared database.
