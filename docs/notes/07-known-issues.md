# 07 · Known issues and to-dos

**Not done yet:**
- **Security:** `jwt.secret` is committed (public repo). Move it to `application-local.yaml` and rotate it.
- Gateway: a 504 or 405 comes out as 500 `INTERNAL_ERROR`.
- DLT stores bad JSON as base64.
- Two SELLs at once can both pass the holdings check (check-then-act); fix with a Saga reservation.
- notification-service isn't idempotent (duplicate emails).
- Paginate `/orders/my-orders` (a `Slice`).
- **Saga** ([16](16-tl11-saga-ticket.md)): outbox done (11A); SELL reorder (11B) and compensation (11C) not built. If saving EXECUTED fails after the deduct, the order is FAILED but the money is gone.
- Two outbox relays (two instances) publish the same row twice; the consumer dedupes. Fix: `FOR UPDATE SKIP LOCKED`. Sent rows are never cleaned.
- Also missing: rate limiting, trading hours, profiles; gateway and Kafka tests.

**Parked idea:** a fraud-check service (rules plus Isolation Forest) that runs before an order executes. Its result is a decision enum, not an exception.
