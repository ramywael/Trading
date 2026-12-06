# 07 · Known issues and to-dos

**Error handling clean-ups** (`trading-common`):
- `ProblemDetailErrorDecoder`: catch `IOException` and `JacksonException`, not `Exception`.
- `"errorCodeName"`: one shared constant for the handler and the decoder.
- `GlobalExceptionHandler`:
  - rename `ERROR_CODE_Name` to `ERROR_CODE_NAME`
  - delete the commented-out `handleExceptionInternal`
  - overrides should return `handleExceptionInternal(ex, body, headers, HttpStatusCode.valueOf(body.getStatus()), request)` so Spring's headers are kept
  - add a `problem(ErrorCode)` overload
- `BusinessException`: `errorCode;;` has an extra `;`.

**Not done yet:**
- **Security:** `jwt.secret` is committed (public repo). Move it to `application-local.yaml` and rotate it.
- Gateway: a 504 or 405 comes out as 500 `INTERNAL_ERROR`.
- DLT stores bad JSON as base64.
- **TL-8:** order-service credits a SELL without checking holdings (see [10](10-step7-kafka-ticket.md)).
- Kafka consumers aren't idempotent: dedupe by `orderId`.
- order-service's own errors (`"Order Not Found"` is a `RuntimeException`) need an `OrderErrorCode`.
- market-data doesn't use `trading-common` yet.
- Paginate `/orders/my-orders` (a `Slice`).
- The order flow across services needs a **Saga** (compensate with `addMoney`) plus an **outbox** for Kafka events. Neither is built.
- Also missing: rate limiting, trading hours, profiles, tests.

**Parked idea:** a fraud-check service (rules plus Isolation Forest) that runs before an order executes. Its result is a decision enum, not an exception.
