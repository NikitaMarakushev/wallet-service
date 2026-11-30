# Wallet Service

A modular monolith for processing financial transactions (P2P transfers). The project demonstrates approaches to ensuring data consistency, fault tolerance, and observability typical of fintech and banking systems.

### Ключевые архитектурные решения

- **Double entry (Ledger):** Any balance change is accompanied by a pair of transactions (DEBIT/CREDIT). The wallet balance can always be verified by the transaction amount.
- **Deadlock Protection:** Pessimistic locks (`SELECT ... FOR UPDATE`) are applied strictly in ascending order of wallet IDs, which eliminates deadlocks during concurrent transfers A→B and B→A.
- **API Idempotency:** Processing the `Idempotency-Key` header ensures that re-sending the same request does not result in double debits.
- **Strict Money Handling:** The domain layer uses the `Money` Value Object, which stores amounts in minor units (`long`), eliminating `BigDecimal` rounding errors and loss of precision in `double`.
- **Database Integrity:** Invariants (non-negative balance, unique currency per client) are protected via `CHECK` and `UNIQUE` constraints in PostgreSQL. - **Observability:** Built-in Micrometer (Prometheus) metrics and tracing for performance monitoring and debugging.

### Stack

- **Java 21**, Spring Boot 3.2, Spring Data JPA
- **PostgreSQL 16** (с Flyway для миграций)
- **Gradle** (Multi-module architecture)
- **Docker & Docker Compose** (PostgreSQL, Kafka, Prometheus, Grafana)
- **Testing:** JUnit 5, AssertJ, Testcontainers (готовая структура)

### Quickstart

1. Run the infra: db and monitoring
`docker-compose up -d`
2. Run the app: 
`./gradlew :wallet-app:bootRun`

API Example:
1. Creating a wallet:
```
curl -X POST http://localhost:8080/api/v1/wallets \
  -H "Content-Type: application/json" \
  -d '{"clientId": "123e4567-e89b-12d3-a456-426614174000", "currency": "RUB"}'
```
2. P2P transfer:
```
curl -X POST http://localhost:8080/api/v1/transfers \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: unique-request-id-123" \
  -d '{
    "sourceWalletId": "<UUID_отправителя>",
    "destinationWalletId": "<UUID_получателя>",
    "amountMinor": 50000,
    "currency": "RUB"
  }'
```

### Monitoring
1) Prometheus: http://localhost:9090
2) Grafana: http://localhost:3000 (login: admin, password: admin)
3) Application Metrics: http://localhost:8080/actuator/prometheus

Interactive OpenAPI documentation is available after launching the application:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI specification: http://localhost:8080/v3/api-docs