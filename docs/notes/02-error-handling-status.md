# 02 · Error handling: step status

**Goal:** one error contract in every service. ProblemDetail (RFC 9457) plus an `errorCodeName` field, built in `trading-common`.

| Step | What | State |
|---|---|---|
| 1 | Root parent/aggregator pom, `trading-common` module | Done (73c058e) |
| 2 | `ErrorCode`, `CommonErrorCode`, `BusinessException` | Done (f6720b6) |
| 3 | `GlobalExceptionHandler` | Done (3f61b6b) |
| 4 | Auto-configuration (`.imports` file) | Done (f0d3ffb) |
| 5 | user-service `UserErrorCode` | Done (65c63c1); **tested in Postman** |
| 6 | Feign `ErrorDecoder` + `RemoteServiceException` | Done; tested; see [04](04-step6-feign.md) |
| 7 | Kafka `DefaultErrorHandler` + dead-letter topic | Done; tested; see [10](10-step7-kafka-ticket.md), [12](12-step7-strategy-autoconfig.md) |
| 8 | Gateway errors in the same JSON shape | Done; tested; see [13](13-step8-gateway-errors.md) |
| + | `MarketDataErrorCode`, `OrderErrorCode` | Done; tested 2026-12-06 |
| 9 | Tests | Done; `mvn -pl trading-common test` |
| 10 | i18n (optional) | **Next** |

**Response shape:**
```json
{ "status": 409, "title": "Conflict", "detail": "Email x is already registered",
  "instance": "/api/v1/users/register", "errorCodeName": "EMAIL_ALREADY_EXISTS" }
```

The design is in [03](03-error-handling-design.md), open issues are in [07](07-known-issues.md), and the full explanations are in the Claude Doc "Error Handling (trading-common)" tab.
