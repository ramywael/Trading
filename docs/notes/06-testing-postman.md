# 06 · Manual tests (Postman)

user-service directly (Postman or Swagger): `http://localhost:8080/api/v1/users`.

| Request | Expected |
|---|---|
| Duplicate email | 409 `EMAIL_ALREADY_EXISTS` |
| `{"email":"bad","password":"1"}` | 400 `VALIDATION_FAILED` |
| Broken JSON | 400 `MALFORMED_REQUEST` |
| GET `/register` | 405 `METHOD_NOT_ALLOWED` |
| Wrong password or unknown email | 401 `INVALID_CREDENTIALS` |
| GET `/does-not-exist` | 404 `USER_NOT_FOUND` |
| `/{userId}/funds/deduct?amount=999999` | 422 `INSUFFICIENT_BALANCE` |
| Refresh twice | 401 `REFRESH_TOKEN_REUSED` |
| Refresh `garbage` | 401 `INVALID_REFRESH_TOKEN` |

Step 5 rows **passed** 2026-11-30.

Gateway `:8000`: Bearer `{{accessToken}}`, never send `X-User-Id`.

| Request | Expected |
|---|---|
| No token, or `Bearer garbage` | 401 `AUTHENTICATION_REQUIRED` |
| GET `/api/v1/nothing` | 404 `ROUTE_NOT_FOUND` |
| order-service or market-data stopped | 503 `SERVICE_UNAVAILABLE` |
| BUY, user-service stopped | FAILED, `Service is temporarily…` |
| `/market/stocks/XXXX` or order `XXXX` | 404 `STOCK_NOT_FOUND` |
| Missing or other user's order | 404 `ORDER_NOT_FOUND` |
| POST `/api/v1/orders` `{"symbol":"COMI","quantity":10,"orderType":"BUY"}` | EXECUTED |
| Quantity 1000000 | FAILED, `Insufficient balance…` |
| SELL 50 TMGH, owning none | FAILED, `Insufficient shares…` |
| GET `/api/v1/portfolio/me` | Holdings |
| Kafka UI: replay `order.executed` | Holding unchanged |

Gateway rows: [collection](../postman/step8-gateway-errors.postman_collection.json), passed.
