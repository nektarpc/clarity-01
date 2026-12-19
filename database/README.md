# Database

The authoritative MySQL schema is managed by Flyway in `backend/src/main/resources/db/migration`.

- `V1__initial_schema.sql` creates users, households/members, categories, transactions, budgets, and savings goals.
- `V2__seed_default_categories.sql` adds global income and expense categories.

All identifiers are BIGINT. Monetary values use DECIMAL(15,2). Foreign keys, useful date/owner indexes, unique constraints, and CHECK constraints reject invalid values. Hibernate uses `ddl-auto: validate`, so startup verifies the schema without creating or deleting tables.

Household authorization is enforced in application services in addition to relational foreign keys. Only current household members can query or create household-scoped financial records.
