# 04 · Step 6 plan: Feign errors (not built yet)

**Problem:** order-service calls `userServiceClient.deductMoney`. A 422 from user-service becomes a `FeignException`, so the order's `failedReason` holds the raw Feign text plus JSON.

**What to build:**
1. `order-service/pom.xml`: add the `trading-common` dependency.
2. `common/exception/RemoteErrorCode`: a record `(HttpStatus statusCode, String errorCodeName, String messageTemplate) implements ErrorCode`. The record accessors implement the interface.
3. `common/exception/RemoteServiceException extends BusinessException`. The existing handler already covers it.
4. `common/feign/ProblemDetailErrorDecoder implements ErrorDecoder`:
   - Only for 4xx: read the body bytes once, parse them with Jackson 3 `JsonMapper`, and if `errorCodeName` exists, return a `RemoteServiceException`.
   - Otherwise use `ErrorDecoder.Default`, with the response rebuilt from the bytes.
5. `common/feign/FeignErrorAutoConfiguration` with `@ConditionalOnClass(ErrorDecoder.class)`. It declares an `ErrorDecoder` bean, and its class name is added to the `.imports` file.

**Expected result:** `failedReason` = "Insufficient balance: needed …, available …". A 5xx still gives a `FeignException`.

**Design:** Adapter / anti-corruption layer. A non-enum `ErrorCode` proves why `ErrorCode` is an interface. The planned `ApiException` base class is dropped, because inheritance from `BusinessException` covers it.

**Also:** make the `"errorCodeName"` string one shared constant.
