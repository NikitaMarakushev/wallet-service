# Wallet Service

Модульный монолит для обработки финансовых транзакций (P2P-переводы). Проект демонстрирует подходы к обеспечению консистентности данных, отказоустойчивости и наблюдаемости, характерные для финтех- и банковских систем.

### Ключевые архитектурные решения

- **Двойная запись (Ledger):** Любое изменение баланса сопровождается парой проводок (DEBIT/CREDIT). Баланс кошелька всегда может быть верифицирован через сумму проводок.
- **Защита от Deadlock:** Пессимистичные блокировки (`SELECT ... FOR UPDATE`) применяются строго в порядке возрастания ID кошельков, что исключает взаимные блокировки при конкурентных переводах A→B и B→A.
- **Идемпотентность API:** Обработка заголовка `Idempotency-Key` гарантирует, что повторная отправка одного и того же запроса не приведет к двойному списанию средств.
- **Строгая работа с деньгами:** В доменном слое используется Value Object `Money`, хранящий сумму в минорных единицах (`long`), что исключает ошибки округления `BigDecimal` и потери точности в `double`.
- **Целостность на уровне БД:** Инварианты (неотрицательный баланс, уникальность валюты на клиента) защищены через `CHECK` и `UNIQUE` ограничения в PostgreSQL.
- **Observability:** Встроенные метрики Micrometer (Prometheus) и трассировка для мониторинга производительности и отладки.

### Стек технологий

- **Java 21**, Spring Boot 3.2, Spring Data JPA
- **PostgreSQL 16** (с Flyway для миграций)
- **Gradle** (Multi-module architecture)
- **Docker & Docker Compose** (PostgreSQL, Kafka, Prometheus, Grafana)
- **Testing:** JUnit 5, AssertJ, Testcontainers (готовая структура)

### Быстрый старт

1. Поднимите инфраструктуру (БД и мониторинг):
`docker-compose up -d`
2. Запустите приложение: 
`./gradlew :wallet-app:bootRun`

Примеры API
1. Создание кошелька:
```
curl -X POST http://localhost:8080/api/v1/wallets \
  -H "Content-Type: application/json" \
  -d '{"clientId": "123e4567-e89b-12d3-a456-426614174000", "currency": "RUB"}'
```
2. P2P-перевод:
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

### Мониторинг
1) Prometheus: http://localhost:9090
2) Grafana: http://localhost:3000 (логин: admin, пароль: admin)
3) Метрики приложения: http://localhost:8080/actuator/prometheus