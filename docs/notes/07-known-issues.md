# 07 · Known issues and to-dos

**Not done yet:**
- **Security:** `jwt.secret` is committed (public repo). Move it to `application-local.yaml` and rotate it.
- Gateway: a 504 or 405 comes out as 500 `INTERNAL_ERROR`.
- DLT stores bad JSON as base64.
- notification-service isn't idempotent (duplicate emails).
- Paginate `/orders/my-orders` (a `Slice`).
- **Saga** ([16](16-tl11-saga-ticket.md)): 11A outbox and 11B SELL reorder done; 11C not built. Gaps: saving EXECUTED fails after the deduct (money gone); a credit timeout (unknown result) still restores shares; a failed restore loses them.
- Two outbox relays (two instances) publish the same row twice; the consumer dedupes. Fix: `FOR UPDATE SKIP LOCKED`. Sent rows are never cleaned.
- Also missing: rate limiting, trading hours, profiles; gateway and Kafka tests.

**Parked idea:** a fraud-check service (rules plus Isolation Forest) that runs before an order executes. Its result is a decision enum, not an exception.
