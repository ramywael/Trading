# 03 · Error handling: design (Steps 1–5)

**Package `com.trading.common.exception`** (the model; no HTTP handling):
- `ErrorCode` is an interface with `statusCode()`, `messageTemplate()`, and the defaults `errorCodeName()` (the enum name) and `format(args)`. Interface: enums can't extend classes.
- `CommonErrorCode`: `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `INTERNAL_ERROR`, `SERVICE_UNAVAILABLE`.
- `BusinessException extends RuntimeException`. Unchecked, so `@Transactional` rolls back. Usage: `new BusinessException(CODE, values...)`. Pass values, never `format()`.

**Package `com.trading.common.web`** (the HTTP adapter):
- `GlobalExceptionHandler extends ResponseEntityExceptionHandler` (Template Method). It handles `BusinessException`, the 500 catch-all, validation (an `errors` map), and a malformed body.
- `ProblemDetailFactory.create(code)` (Static Factory) builds every body, including `FeignExceptionHandler` (TL-9) and the gateway.
- **Safety net:** `createResponseEntity` gives Spring's own errors (404/405/415) an `errorCodeName`. It can't live in `handleExceptionInternal`, because Spring passes `body = null` there.
- `WebExceptionAutoConfiguration` (servlet only) is listed in the `.imports` file.

**user-service** `UserErrorCode`:

| Code | Status |
|---|---|
| `EMAIL_ALREADY_EXISTS` | 409 |
| `INVALID_CREDENTIALS` | 401; used for an unknown email too, to stop user enumeration |
| `USER_NOT_FOUND` | 404 |
| `INSUFFICIENT_BALANCE` | 422 |
| `INVALID_REFRESH_TOKEN` | 401 |
| `REFRESH_TOKEN_REUSED` | 401 |

**Rules:**
- Each service owns its codes.
- Never rename a constant.
- Never show a 500's real message.
