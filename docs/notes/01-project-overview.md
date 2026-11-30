# 01 · Project overview

Trading-Lab is a learning project: Spring Boot 4.1.2, Java 17, Spring Cloud 2025.1.4, Maven multi-module.

| Module | Port | Role |
|---|---|---|
| api-gateway | 8000 | WebFlux gateway, JWT check, adds `X-User-Id` |
| user-service | 8080 | Register, login, JWT + refresh tokens (Redis), wallet |
| market-data-service | 8082 | Stock prices from the `stocks` table, random moves every 2 s |
| order-service | 8083 | BUY/SELL; Feign to user and market; Kafka events |
| portfolio-service | 8084 | Holdings, updated from `order.executed` |
| notification-service | 8085 | Kafka consumer |
| trading-common | (library) | Shared error handling (plain jar) |

**Build:** the root `pom.xml` is both parent and aggregator. Run `mvn install` from the root.

**Kafka topics:** `order.executed`, `order.failed`.

**Databases** (PostgreSQL, one per service): `user_db`, `market_db`, `order_db`, `portfolio_db`.

**Auth:** the gateway checks the access token. `/refresh` rotates tokens; a reused refresh token revokes all of the user's sessions.

See [02](02-error-handling-status.md) for the current work.
