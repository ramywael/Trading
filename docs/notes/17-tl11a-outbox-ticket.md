# 17 · TL-11A ticket: transactional outbox (order-service)

**Status:** Done. Demo 2026-12-07: Kafka down, BUY EXECUTED; Kafka up, COMI 3 → 4.

**Problem:** `placeOrder` saves the order, then calls `kafkaTemplate.send`. If Kafka is down or the service crashes in between, the event is lost (dual write).

**Build:**
1. `entity/OutboxEvent`: `id` (UUID), `topic`, `eventKey` (orderId), `payload` (TEXT, JSON), `createdAt`, `sentAt` (null = unsent).
2. `repository/OutboxEventRepository`: `findTop100BySentAtIsNullOrderByCreatedAtAsc()`.
3. `service/OrderOutboxWriter`: `@Transactional saveWithEvent(order, topic)` saves the order and the outbox row together. A separate bean, because `@Transactional` on a `this.` call is skipped (proxy).
4. `OrderService`: both EXECUTED and FAILED go through the writer; drop `KafkaTemplate`.
5. `scheduled/OutboxRelay`: `@Scheduled` (delay from yaml), plus `@EnableScheduling`. For each row in order: `send(...).get()`, then set `sentAt`. On failure, log and stop the batch.

**Gotcha:** send the payload as a `Map` (read it back with `JsonMapper`). Sending the raw String double-encodes it.

**Done when:**
- With Kafka stopped, a BUY is EXECUTED and its row has `sentAt` null; start Kafka and the shares appear (Kafka UI demo).
- Relay unit test: send OK → `sentAt` set; send fails → still null.

**Out of scope:** cleaning sent rows; multiple relays (needs `FOR UPDATE SKIP LOCKED`).
