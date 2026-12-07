# 15 · TL-10 ticket: idempotent portfolio consumer

**Status:** done; Kafka UI replay passed 2026-12-07.

**Problem:** Kafka delivers at least once. A crash before the offset commit, or a rebalance, replays `order.executed`. A replayed BUY 10 COMI makes the holding 20.

**Reproduce:** in the Kafka UI, produce an `order.executed` message again (same key, value). The holding grows.

**Acceptance:**
1. The same `orderId` twice changes the holding once; the second is logged and skipped.
2. The holding update and the "processed" record commit together, or neither does.
3. Two duplicates at once: the primary key rejects one, the retry then skips it.
4. A unit test proves the skip.

**Plan:**
1. Entity `ProcessedEvent`: `@Id orderId` (PK = unique), `processedAt`. Table `processed_events`; `ddl-auto: update` creates it.
2. `ProcessedEventRepository extends JpaRepository<ProcessedEvent, String>`.
3. `consumeOrderExecuted`: `@Transactional`. `existsById(orderId)` → skip; else update the holding, then save the marker.
4. `PortfolioConsumerTest` (Mockito): already processed → the holding repository is untouched.
5. Manual: replay through the Kafka UI.

No `Persistable`: `save()` merges, but a sequential duplicate is caught by `existsById`, and in a race both merges INSERT, so the PK still rejects one.

**Out of scope:** notification-service (duplicate email is harmless), cleaning old rows, the outbox.
