# 02 · Error handling: step status

**Goal:** one error contract in every service. ProblemDetail (RFC 9457) plus an `errorCodeName` field, built in `trading-common`.

| Step | What | State |
|---|---|---|
| 1 | Parent pom, `trading-common` | Done (73c058e) |
| 2 | `ErrorCode`, `CommonErrorCode`, `BusinessException` | Done (f6720b6) |
| 3 | `GlobalExceptionHandler` | Done (3f61b6b) |
| 4 | Auto-configuration (`.imports` file) | Done (f0d3ffb) |
| 5 | user-service `UserErrorCode` | Done (65c63c1); **tested in Postman** |
| 6 | Feign `ErrorDecoder` + `RemoteServiceException` | Done; tested; see [04](04-step6-feign.md) |
| 7 | Kafka error handler + DLT | Done; see [10](10-step7-kafka-ticket.md), [12](12-step7-strategy-autoconfig.md) |
| 8 | Gateway errors | Done; see [13](13-step8-gateway-errors.md) |
| + | `MarketData`/`OrderErrorCode` | Done; tested |
| 9 | Tests | Done; `mvn -pl trading-common test` |
| + | TL-9: 503 when a dependency is down | Done; see [14](14-tl9-dependency-down-ticket.md) |
| + | TL-11A: transactional outbox | Done; see [17](17-tl11a-outbox-ticket.md) |
| 10 | i18n (optional) | **Next** |

**Response shape:**
```json
{ "status": 409, "title": "Conflict", "detail": "Email x is already registered",
  "instance": "/api/v1/users/register", "errorCodeName": "EMAIL_ALREADY_EXISTS" }
```

Design: [03](03-error-handling-design.md). Issues: [07](07-known-issues.md). Details: Claude Doc tab.
