# 16 · TL-11 ticket: order Saga + outbox

**Problem:** one order touches 3 databases with no shared transaction (no 2PC, see 08). A failure between steps leaves money and shares out of sync:
- BUY: money deducted, then a crash or a lost Kafka event: no shares.
- SELL: two SELLs pass the holdings check, then portfolio fails: money paid, shares not removed.
- `order.executed` saved but not published (dual write).

**Design:** orchestrated Saga in order-service. Each step is a local transaction with a compensation. Rule-checked steps go first; after the pivot, steps only retry.

| | Step 1 (compensatable) | Step 2 (pivot) | Then (retriable) |
|---|---|---|---|
| BUY | deduct money (undo: refund) | order EXECUTED + outbox row | portfolio adds shares |
| SELL | remove shares atomically (undo: restore) | credit money | order EXECUTED + outbox row |

**Plan:**
- **11A Outbox:** `outbox_events` written in the order's transaction; `@Scheduled` relay publishes and marks sent.
- **11B SELL reorder:** portfolio `POST .../sell` (conditional UPDATE), restore on failure; consumer stops removing.
- **11C Compensation:** refund/restore when a later step fails; every money/share call keyed by `orderId` (idempotent).

**Out of scope:** stuck-order sweeper, choreography, Temporal.
