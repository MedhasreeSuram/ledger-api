# Ledger API

A small Spring Boot REST API for recording account transactions with **idempotent writes**, built as a personal project to practice backend and API design (CS 1331 Georgia Tech).

## Features
- `POST /api/transactions` creates a credit or debit. Requires an `Idempotency-Key` header; retrying with the same key returns the original transaction (200) instead of creating a duplicate (201 on first create).
- `GET /api/transactions/{id}` fetches one transaction (404 if missing).
- `GET /api/accounts/{accountId}/transactions` lists an account's transactions.
- `GET /api/accounts/{accountId}/balance` returns credits minus debits, in cents.
- Request validation (positive amount, 3-letter currency code), with 400 responses on bad input.
- Unique constraint on the idempotency key, with race handling for concurrent duplicate requests.

## Stack
Java 17, Spring Boot 3, Spring Data JPA, H2 (in-memory), JUnit 5 + MockMvc, GitHub Actions CI.

## Run
```
mvn spring-boot:run
```

Example:
```
curl -X POST localhost:8080/api/transactions \
  -H "Content-Type: application/json" -H "Idempotency-Key: abc-123" \
  -d '{"accountId":"acct-1","amountCents":2500,"currency":"USD","type":"CREDIT"}'
```

## Test
```
mvn verify
```

## Possible next steps
Swap H2 for PostgreSQL, add pagination, and add OpenAPI docs.
