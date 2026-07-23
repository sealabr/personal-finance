# Personal Finance API

REST API for personal finance tracking built with **Java 21** and **Spring Boot 3**.

Track bank accounts, income/expense categories, transactions, live balances and monthly reports.

## Features

- **Accounts** — checking, savings, cash, credit card, investment
- **Categories** — income and expense types
- **Transactions** — create, update, delete with category/type validation
- **Balance** — `initialBalance + income - expense` per account
- **Monthly report** — totals and breakdown by category (optional account filter)
- **Flyway** migrations + PostgreSQL
- **OpenAPI / Swagger UI** documentation
- Global validation and error handling

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4 |
| Persistence | Spring Data JPA + Flyway |
| Database | PostgreSQL 16 |
| Docs | springdoc-openapi |

## Project structure

```text
src/main/java/com/portfolio/personalfinance/
├── config/          # OpenAPI configuration
├── controller/      # REST endpoints
├── domain/          # JPA entities and enums
├── dto/             # Request/response records
├── exception/       # API error handling
├── mapper/          # Entity ↔ DTO mapping
├── repository/      # Spring Data repositories
└── service/         # Business logic
```

## Getting started

### Prerequisites

- JDK 21+
- Maven 3.9+
- Docker (for PostgreSQL)

### 1. Start the database

```bash
docker compose up -d
```

### 2. Run the application

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvn spring-boot:run
```

API base URL: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Main endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/accounts` | Create account |
| `GET` | `/api/v1/accounts` | List accounts + balance |
| `GET` | `/api/v1/accounts/{id}` | Account details + balance |
| `PUT` | `/api/v1/accounts/{id}` | Update account |
| `DELETE` | `/api/v1/accounts/{id}` | Deactivate account |
| `POST` | `/api/v1/categories` | Create category |
| `GET` | `/api/v1/categories` | List categories (`?type=INCOME\|EXPENSE`) |
| `PUT` | `/api/v1/categories/{id}` | Update category |
| `DELETE` | `/api/v1/categories/{id}` | Deactivate/delete category |
| `POST` | `/api/v1/transactions` | Create transaction |
| `GET` | `/api/v1/transactions?accountId=` | List by account |
| `GET` | `/api/v1/transactions?startDate=&endDate=` | List by period |
| `PUT` | `/api/v1/transactions/{id}` | Update transaction |
| `DELETE` | `/api/v1/transactions/{id}` | Delete transaction |
| `GET` | `/api/v1/reports/monthly?year=&month=` | Monthly report |

## Sample requests

### Create account

```http
POST /api/v1/accounts
Content-Type: application/json

{
  "name": "Main Checking",
  "type": "CHECKING",
  "currency": "USD",
  "initialBalance": 1500.00
}
```

### Create category

```http
POST /api/v1/categories
Content-Type: application/json

{
  "name": "Salary",
  "type": "INCOME",
  "description": "Monthly salary"
}
```

### Create transaction

```http
POST /api/v1/transactions
Content-Type: application/json

{
  "accountId": 1,
  "categoryId": 1,
  "type": "INCOME",
  "amount": 3200.00,
  "description": "January payroll",
  "transactionDate": "2026-01-05"
}
```

### Monthly report

```http
GET /api/v1/reports/monthly?year=2026&month=1
GET /api/v1/reports/monthly?year=2026&month=1&accountId=1
```

## Business rules

- Account names must be unique
- Category names must be unique within the same type (`INCOME` / `EXPENSE`)
- Transaction type must match category type
- Transaction amount must be greater than zero
- Account balance = initial balance + income − expense
- Soft-delete for accounts (and categories that already have transactions)

## Configuration

Defaults in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/personal_finance
    username: finance
    password: finance
```

## Design decisions

- **Records for DTOs** — immutability and less boilerplate
- **Flyway + `ddl-auto: validate`** — schema owned by migrations
- **Soft delete for accounts** — keeps transaction history consistent
- **Category/type validation** — prevents income under expense categories
- **Layered architecture** — controller → service → repository

## License

MIT
