# 10 · Step 7 ticket TL-7: consumers lose events (Done)

**Problem:** the `@KafkaListener`s (portfolio, notification) catch and only log, so Kafka commits the offset and the event is lost.

**Reproduce:** a user with 0 TMGH sends SELL 50 TMGH. order-service credits the money, then portfolio throws "Insufficient Shares To Sell" and the catch logs it. Money paid for shares never owned; no record.

**Failures:**
- temporary (the database is down): retrying would work
- permanent (a business rule fails)
- poison pill (bad JSON): it can block the consumer

**Plan:**
- `trading-common` `kafka/KafkaErrorAutoConfiguration`:
  - a `DefaultErrorHandler` with `FixedBackOff(1000, 2)` (3 attempts)
  - a `DeadLetterPublishingRecoverer` that publishes to `<topic>-dlt`, with exception headers
- portfolio and notification:
  - depend on `trading-common`
  - YAML: `ErrorHandlingDeserializer` (delegating to `JacksonJsonDeserializer`), plus a JSON producer serializer so the DLT can be written
- Remove the logging-only `try/catch` from the 4 listeners.

**Acceptance:**
- a failing event is tried 3 times, then lands in `order.executed-dlt`
- bad JSON goes to the DLT with no retries
- normal events are unchanged

**Out of scope:** TL-8 (holdings check before a SELL; done after Step 9), skipping retries for `BusinessException`, DLT replay, `@RetryableTopic`.

Concepts and Q&A: [11](11-kafka-concepts-qa.md).
