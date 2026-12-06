# 07 · Known issues and to-dos

**Not done yet:**
- **Security:** `jwt.secret` is committed (public repo). Move it to `application-local.yaml` and rotate it.
- Gateway: a 504 or 405 comes out as 500 `INTERNAL_ERROR`.
- DLT stores bad JSON as base64.
- **TL-8:** order-service credits a SELL without checking holdings (see [10](10-step7-kafka-ticket.md)).
- Kafka consumers aren't idempotent: dedupe by `orderId`.
- order-service: market-data or user-service **down** gives a 500, not a 503.
- Paginate `/orders/my-orders` (a `Slice`).
- The order flow across services needs a **Saga** (compensate with `addMoney`) plus an **outbox** for Kafka events. Neither is built.
- Also missing: rate limiting, trading hours, profiles; gateway and Kafka tests.

**Parked idea:** a fraud-check service (rules plus Isolation Forest) that runs before an order executes. Its result is a decision enum, not an exception.
