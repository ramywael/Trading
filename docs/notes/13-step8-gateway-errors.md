# 13 · Step 8: gateway errors

**Problem:** the gateway is WebFlux, so the servlet `GlobalExceptionHandler` never runs there. It used to send an empty 401 and Boot's default JSON for 404 and 500.

**Classes (api-gateway only, because only one service needs them):**
- `exception/GatewayErrorCode`: `AUTHENTICATION_REQUIRED` 401, `ROUTE_NOT_FOUND` 404; 503 uses `CommonErrorCode.SERVICE_UNAVAILABLE` (TL-9).
- `web/ProblemDetailResponseWriter`:
  - builds the ProblemDetail and writes `application/problem+json` bytes
  - with no message converter here, we do its job: object → JSON bytes → `DataBuffer` → `writeWith`
  - the `ProblemDetailJacksonMixin` keeps `errorCodeName` at the top level
- `JwtAuthFilter`: logs the real reason and sends one generic 401, so callers learn nothing about why a token failed.
- `web/GatewayExceptionHandler`:
  - `@Order(-2)`, which runs before Boot's default handler at `-1` (Chain of Responsibility)
  - `toErrorCode`: a 404 `ResponseStatusException`, a `ConnectException`, or anything else → `INTERNAL_ERROR`
  - `isCommitted()`: if the headers are already sent, pass the error on

**Tests (2026-12-06):** all passed, both with curl and with the [Postman collection](../postman/step8-gateway-errors.postman_collection.json).
