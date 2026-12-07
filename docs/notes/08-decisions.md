# 08 · Decisions and why

- **Handler in each service, not the gateway:** Feign calls skip the gateway.
- **Exceptions, not a Result pattern:**
  - Java can't force you to check a Result.
  - There's no `?` operator to pass one up.
  - Spring's rollback, MVC, Feign and Kafka are built on exceptions.
  - Return values are for decisions (fill status, fraud verdict).
- **No transaction middleware:** a transaction is one use case (`@Transactional`).
- **Across services:** a Saga (compensations) plus an outbox, never a distributed transaction.
- **401 vs 403:** 401 = unauthenticated; 403 = not allowed. Paginate only unbounded lists.
- **trading-common:** infrastructure only (no entities, DTOs or `spring-boot-maven-plugin`); `optional` dependencies.
- **Secrets:** only in gitignored `application-local.yaml`.
- **Kafka:** retry 3 times, then the DLT (`<topic>-dlt`, shared by groups); no `@RetryableTopic` (keeps order).
- **One error code per client reaction.**
- **Another user's order: 404, not 403** (no id probing).
- **Gateway handler in api-gateway** (only WebFlux service).
- **TL-8:** portfolio owns the holdings rule (Information Expert); no shares = FAILED order.
- **TL-9:** dependency down before the order is saved = 503; after = FAILED, clean reason.
- **TL-10:** `processed_events` (PK `orderId`) in the same transaction.
