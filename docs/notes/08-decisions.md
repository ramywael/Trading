# 08 · Decisions and why

- **ProblemDetail, not our own class:** it's a standard Spring already uses.
- **The handler is in each service, not the gateway:** the exception lives in the service's JVM, and Feign calls skip the gateway.
- **Exceptions, not a Result pattern:**
  - Java can't force you to check a Result.
  - There's no `?` operator to pass one up.
  - Spring's transaction rollback, MVC, Feign and Kafka are all built on exceptions.
  - Return values are for decisions the caller acts on (fill status, fraud verdict).
- **No transaction filter or middleware:** a transaction is one use case (`@Transactional` on the service), not one HTTP request. A filter can't roll back another service's database.
- **Across services:** use a Saga with compensating actions, plus an outbox, never a distributed transaction.
- **401 vs 403:** 401 = unauthenticated; 403 = not allowed. Paginate only unbounded lists.
- **trading-common:** infrastructure only, never entities or DTOs. Its dependencies are `optional`. Never put `spring-boot-maven-plugin` in it.
- **Secrets:** never commit; use the gitignored `application-local.yaml`.
- **Kafka:** retry 3 times, then the DLT (`<topic>-dlt`, shared by groups); no `@RetryableTopic` (keeps order).
- **One error code per different client reaction.**
