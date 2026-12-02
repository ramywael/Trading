# 07 · Known issues and to-dos

**Fixed:** `OrderRequest.orderType` now uses `@NotNull`.

**Error handling clean-ups** (`trading-common`):
- `ProblemDetailErrorDecoder`: catch `IOException` and `JacksonException` instead of `Exception`. Explain the empty catch in a comment.
- `RemoteServiceException(ErrorCode)` could take `RemoteErrorCode`.
- `"errorCodeName"`: one shared constant for the handler and the decoder.
- `GlobalExceptionHandler`:
  - rename `ERROR_CODE_Name` to `ERROR_CODE_NAME`
  - delete the commented-out `handleExceptionInternal`
  - overrides should return `handleExceptionInternal(ex, body, headers, HttpStatusCode.valueOf(body.getStatus()), request)` so Spring's headers are kept
  - add a `problem(ErrorCode)` overload
- `BusinessException`: `errorCode;;` has an extra `;`.

**Not done yet:**
- order-service's own errors (`"Order Not Found"` is a `RuntimeException`) need an `OrderErrorCode`.
- market-data, portfolio and notification don't use `trading-common` yet.
- `/orders/my-orders` should be paginated (a `Slice`) because it grows forever. `/stocks/list` should not, because it's small and fixed.
- The order flow across services needs a **Saga** (compensate with `addMoney`) plus an **outbox** for Kafka events. Neither is built.
- Not covered in the gaps list yet: rate limiting, trading hours, dev/prod profiles, automated tests.

**Parked idea:** a fraud-check service (rules plus Isolation Forest) that runs before an order executes. Its result is a decision enum, not an exception.
