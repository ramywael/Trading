# 12 · Step 7: Strategy, auto-config, test result

**When is it auto-config?** All three must hold:
1. Several services need the same bean.
2. It's infrastructure, not business logic.
3. Having the jar (plus a `@Conditional`) should turn it on.

If only one service needs it, use a `@Configuration` in that service.

**Why `CommonErrorHandler`?** When a listener throws, the listener container calls exactly one interface: `CommonErrorHandler`. Boot's Kafka auto-config finds the single bean of that type and sets it on the container factory, so every `@KafkaListener` gets it.

**Strategy:** the same call, with behaviour you can swap.

| Role | Step 7 |
|---|---|
| Context | Listener container |
| Strategy | `CommonErrorHandler` |
| Concrete | `DefaultErrorHandler` (others: `CommonLoggingErrorHandler`, `CommonContainerStoppingErrorHandler`) |
| Nested strategies | `BackOff` (when to retry), `ConsumerRecordRecoverer` (what happens after giving up: the DLT) |

**Adapter vs Strategy:** an Adapter changes a *shape*. A Strategy swaps *behaviour* behind a fixed interface (Open/Closed, Dependency Inversion).

**Test result (2026-12-02), using `kafka-console-producer`:**
- BUY: saved.
- SELL with no holding: 3 attempts, then `order.executed-dlt`.
- `not-json`: sent to the DLT straight away, once per consumer group.
