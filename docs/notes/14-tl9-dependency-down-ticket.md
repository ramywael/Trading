# 14 · TL-9 ticket: dependency down gives 503, not 500

**Status:** done, tested 2026-12-07 (unit + live).

**Problem:** a down Feign target throws `RetryableException`. It isn't a `BusinessException`, so:
- market-data down: `POST /orders` gives 500 `INTERNAL_ERROR`.
- user-service or portfolio down: the order is FAILED, and `failedReason` leaks the internal URL ("Connection refused executing POST http://localhost:8080/...").

**Acceptance:**
1. market-data down: 503 `SERVICE_UNAVAILABLE`, same JSON shape, no order saved.
2. A dependency down mid-order: FAILED, reason "Service is temporarily unavailable…", no URL.
3. Services without Feign still start.
4. A unit test for the 503.

**Plan:**
1. `CommonErrorCode.SERVICE_UNAVAILABLE` (503). The gateway uses it; delete its own copy.
2. `web/FeignExceptionHandler`: `@RestControllerAdvice`, `@Order(HIGHEST_PRECEDENCE)`, handles `RetryableException`. Make `GlobalExceptionHandler.problem(...)` `static`, package-private, and reuse it.
3. Register it in `FeignErrorAutoConfiguration`, `@ConditionalOnWebApplication(SERVLET)`.
4. `OrderService` catch: a `failedReason(e)` helper. Retryable gives `SERVICE_UNAVAILABLE`, business gives its message, anything else gives `INTERNAL_ERROR`.
5. Test: both advices, an endpoint throwing `RetryableException`, expect 503.
6. Manual: stop market-data, then user-service, and order.

**Out of scope:** timeouts and circuit breaker (Resilience4j), a remote's own 503, gateway 504.
