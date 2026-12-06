# 06 · Manual tests (Postman)

Call user-service directly: `http://localhost:8080/api/v1/users`.

| Request | Expected |
|---|---|
| Register a duplicate email | 409 `EMAIL_ALREADY_EXISTS` |
| Register `{"email":"bad","password":"1"}` | 400 `VALIDATION_FAILED` + `errors` |
| Broken JSON | 400 `MALFORMED_REQUEST` |
| GET `/register` | 405 `METHOD_NOT_ALLOWED` |
| Login with a wrong password, or an unknown email | 401 `INVALID_CREDENTIALS` (identical bodies) |
| GET `/does-not-exist` | 404 `USER_NOT_FOUND` |
| POST `/{userId}/funds/deduct?amount=999999` | 422 `INSUFFICIENT_BALANCE` |
| Refresh the same token twice | 401 `REFRESH_TOKEN_REUSED` |
| Refresh with `garbage` | 401 `INVALID_REFRESH_TOKEN` |

**Status:** all of the Step 5 rows **passed** on 2026-11-30.

Gateway `:8000`: Bearer `{{accessToken}}`, never send `X-User-Id`.

| Request | Expected |
|---|---|
| No token, or `Bearer garbage` | 401 `AUTHENTICATION_REQUIRED` (same body) |
| GET `/api/v1/nothing` | 404 `ROUTE_NOT_FOUND` |
| Order while order-service is stopped | 503 `SERVICE_UNAVAILABLE` |
| `/market/stocks/XXXX` or order `XXXX` | 404 `STOCK_NOT_FOUND` |
| Missing or other user's order | 404 `ORDER_NOT_FOUND` |
| POST `/api/v1/orders` with `{"symbol":"COMI","quantity":10,"orderType":"BUY"}` | EXECUTED |
| The same order with quantity 1000000 | FAILED, reason `Insufficient balance…` |
| GET `/api/v1/portfolio/me` | Holdings |

Gateway rows: [collection](../postman/step8-gateway-errors.postman_collection.json), passed 2026-12-06.
