# 11 · Kafka concepts and Step 7 Q&A

**Topic:** a named stream of events (`order.executed`), like a table.

**Partition:** a topic is split into ordered, append-only logs.
- **Order** is guaranteed only inside one partition.
- The message **key** decides the partition: `hash(key) % partitions`.
- In a consumer group, one consumer per partition: the unit of parallelism.
- Every partition has its own **offset** (the group's bookmark).

**Ours:** 1 partition per topic, keyed by `orderId`. With more partitions, key by `userId` so one user's orders stay ordered.

**Q&A:**
1. **Logging catch = success:** the method returned, so the offset moves on.
2. **Is it idempotent?** "Add 10 shares" twice gives 20, so no. Kafka is *at least once*: a crash after `save()`, before the commit, redelivers. Fix: store processed `orderId`s.
3. **Bad JSON: no retry.** The bytes never change. Retry only when time can fix it.
4. **During a retry,** messages behind it in that partition wait. Keep back-off short; the DLT unblocks.
5. **A consumer needs a producer** because writing to the DLT is producing, and Boot's default producer writes Strings.

**Holdings check (TL-8) vs TL-7:** prevention vs protection. Both are needed.
