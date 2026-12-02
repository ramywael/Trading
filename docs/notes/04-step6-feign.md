# 04 · Step 6: Feign errors (built)

**Problem:** a 422 from user-service reached order-service as a `FeignException`, so `failedReason` held the raw Feign text plus JSON.

**Built:**
- **order-service** depends on `trading-common`.
- **`RemoteErrorCode`**: a record implementing `ErrorCode`.
  - A record, not an enum, because the code arrives as text at runtime, and order-service must not depend on user-service's enum.
  - The record's accessors implement the interface.
- **`RemoteServiceException extends BusinessException`** (Liskov): the handler catches it unchanged.
- **`feign/ProblemDetailErrorDecoder`**:
  - Only for a 4xx with `errorCodeName`: it reads the bytes once and parses the JSON (Jackson 3 `JsonMapper`), then returns a `RemoteServiceException` whose message is `detail`.
  - Everything else goes to `ErrorDecoder.Default`, with the response rebuilt from the bytes.
- **`feign/FeignErrorAutoConfiguration`**: `@ConditionalOnClass(ErrorDecoder.class)` creates an `ErrorDecoder` bean that every `@FeignClient` uses. It's listed in the `.imports` file.

**Checked** against fake responses:

| Case | Result |
|---|---|
| 422 in our format | `RemoteServiceException` with the clean `detail` |
| 500 | `FeignException` |
| HTML 404 | `FeignException`, body kept |
| `%` in `detail` | safe |

**Not yet:** a live test (Postman #20). Fixed before commit: it read `"problemDetail"` instead of `"detail"`.

Patterns: [09](09-patterns-adapter-autoconfig.md).
