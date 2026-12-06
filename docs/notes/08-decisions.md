# 08 · Decisions and why

- **ProblemDetail:** a standard Spring already uses.
- **Handler in each service, not the gateway:** Feign calls skip the gateway.
- **Exceptions, not a Result pattern:**
  - Java can't force you to check a Result.
  - There's no `?` operator to pass one up.
  - Spring's transaction rollback, MVC, Feign and Kafka are all built on exceptions.
  - Return values are for decisions the caller acts on (fill status, fraud verdict).
- **No transaction middleware:** a transaction is one use case (`@Transactional`), not one HTTP request.
- **Across services:** use a Saga with compensating actions, plus an outbox, never a distributed transaction.
- **401 vs 403:** 401 = unauthenticated; 403 = not allowed. Paginate only unbounded lists.
- **trading-common:** infrastructure only, never entities or DTOs. Its dependencies are `optional`. Never put `spring-boot-maven-plugin` in it.
- **Secrets:** only in the gitignored `application-local.yaml`.
- **Kafka:** retry 3 times, then the DLT (`<topic>-dlt`, shared by groups); no `@RetryableTopic` (keeps order).
- **One error code per client reaction** (one 401 for any bad token).
- **Another user's order: 404, not 403** (no id probing).
- **Gateway handler lives in api-gateway** (the only WebFlux service).
