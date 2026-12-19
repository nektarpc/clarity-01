# REST API reference

Base URL: `http://localhost:8080`. All routes require `Authorization: Bearer <accessToken>` except registration and login. JSON requests use `Content-Type: application/json`.

## Authentication

| Method | Route | Description |
|---|---|---|
| POST | `/api/auth/register` | Create account (`email`, `password` minimum 10 characters, `displayName`) |
| POST | `/api/auth/login` | Sign in (`email`, `password`) |

Both successful routes return `accessToken`, `tokenType`, `expiresInSeconds`, `email`, and `displayName`.

## Transactions and dashboard

| Method | Route | Description |
|---|---|---|
| GET | `/api/dashboard` | Current month totals and up to eight recent visible transactions |
| GET | `/api/categories?type=EXPENSE` | Categories for `INCOME` or `EXPENSE` |
| GET | `/api/transactions?page=0&size=25&type=EXPENSE&from=2026-12-01&to=2026-12-31` | Authenticated user's personal and household-visible transactions; filters are optional |
| POST | `/api/transactions` | Create transaction |
| PUT | `/api/transactions/{id}` | Update a transaction the user can access |
| DELETE | `/api/transactions/{id}` | Delete a transaction the user can access |

Transaction JSON fields: `type`, `amount`, `description`, `transactionDate`, `categoryId`, and optional `householdId`. Amounts must be positive. Page size is capped at 100.

## Budgets

`GET /api/budgets?month=2026-12-01`, `POST /api/budgets`, `PUT /api/budgets/{id}`, `DELETE /api/budgets/{id}`. Request fields: `month` (any date in the month), optional `categoryId`, `spendingLimit`, and optional `householdId`. The API normalizes the month to its first day and calculates actual spending and remaining amount. A warning is returned at 80% of the limit or above.

## Savings goals

`GET /api/goals`, `POST /api/goals`, `PUT /api/goals/{id}`, `DELETE /api/goals/{id}`, and `POST /api/goals/{id}/contributions`. Goal fields: `title`, `description`, `targetAmount`, optional `deadline`, and optional `householdId`. Contributions use `{ "amount": 50.00 }`; the API calculates progress and marks the goal complete when its target is reached.

## Households

`GET /api/households`, `POST /api/households` (`name`), `GET /api/households/{id}/members`, `POST /api/households/{id}/members` (`email` of an existing account), and `DELETE /api/households/{id}/members/{memberId}`. Only current members can view household data; only household admins can manage membership. The household creator cannot remove themself.

Household IDs can be passed when creating transactions, budgets, or goals. A user must currently belong to that household. Shared transaction and goal reads and dashboard/report totals include data for current household members.

## Analytics and reports

| Method | Route | Description |
|---|---|---|
| GET | `/api/analytics/trends?months=6` | Monthly summaries, clamped to 1–12 months |
| GET | `/api/reports/monthly?month=2026-12` | Selected month summary, previous month comparison, expense category totals |
| GET | `/api/reports/export/csv?month=2026-12` | Download CSV report |
| GET | `/api/reports/export/pdf?month=2026-12` | Download one-page PDF report |

Savings percentage is the positive monthly net balance divided by income, with zero income handled safely. Average daily expenses are the month's expenses divided by its calendar days.
