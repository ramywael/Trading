# 09 · Patterns: Adapter, ACL, auto-config, META-INF

**Adapter** converts one interface into another without changing either side, like a travel plug adapter.

| Role | In Step 6 |
|---|---|
| Client | `OrderService` |
| Target | `BusinessException` + `ErrorCode` |
| Adaptee | HTTP `Response` (422 + JSON) |
| Adapter | `ProblemDetailErrorDecoder` |

**Anti-corruption layer (DDD)** is the same idea at the architecture level: translate at the border so another system's model never leaks into ours. Changes stop at the decoder.

**Auto-configuration** is how a library creates beans without being component-scanned.
- `@AutoConfiguration`: loaded from a jar.
- `@ConditionalOnClass(X)`: on only if X is on the classpath. Together with an `optional` dependency in common, user-service (no Feign) skips it and doesn't crash.
- `@Bean` method parameters are injected (Boot's `JsonMapper`).
- One config per adapter (web, Feign, later Kafka), because each has a different condition (SRP, Open/Closed).

**META-INF** is where a jar describes itself (`MANIFEST.MF`, `services/`, `spring/`).
- Boot calls `getResources("META-INF/spring/...AutoConfiguration.imports")` and gets that file from every jar in one fast lookup. A fixed path means no scanning.
- `src/main/resources/META-INF/...` ends up at `jar!/META-INF/...`.
- An unlisted class is never loaded, and nothing warns you.
