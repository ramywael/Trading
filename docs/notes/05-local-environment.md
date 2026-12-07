# 05 · Local environment (new machine checklist)

1. **PostgreSQL**, native, on port 5432. Create the databases once:
   `CREATE DATABASE user_db; CREATE DATABASE market_db; CREATE DATABASE order_db; CREATE DATABASE portfolio_db;`
2. **Kafka and Redis:** run `docker compose up -d` from the repo root. Kafka is on 9092 (KRaft), Redis on 6379, and the **Kafka UI** on http://localhost:8090 (topics, messages, consumer lag).
3. **DB password:** it is **not in Git**. Each of user, market-data, order and portfolio has `src/main/resources/application-local.yaml`. These files are gitignored and loaded through `spring.config.import: optional:classpath:application-local.yaml`. Create one per service:
   ```yaml
   spring:
     datasource:
       password: <your local postgres password>
   ```
4. **Stocks:** start market-data-service once so it creates the tables. Then insert rows into `market_db.stocks` (`symbol, company_name, initial_price, exchange, currency, active`), for example COMI and TMGH, using `ON CONFLICT (symbol) DO NOTHING`. Restart it, because it reads the stocks only at startup.
5. **Start order:**
   1. Docker
   2. user (8080)
   3. market-data (8082)
   4. portfolio (8084)
   5. notification (8085)
   6. order (8083)
   7. gateway (8000)
6. **Swagger UI:** `http://localhost:<port>/swagger-ui.html` on 8080, 8082–8084; send `X-User-Id` yourself.
7. **Stop:** `docker compose down`. The data is thrown away.

At work: Docker Desktop is per-user; its disk image is in `F:\Docker\wsl`.
