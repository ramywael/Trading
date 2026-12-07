# 18 · TL-11B ticket: SELL reorder (remove shares first)

**Status:** Done. Demo 2026-12-07: two parallel SELL 4 → one EXECUTED, one FAILED; user-service down → FAILED, shares restored.

**Problem:** SELL checks shares, credits money, then the consumer removes shares later. Two SELLs can both pass the check (check-then-act race): money paid twice.

**Build, portfolio-service:**
1. `HoldingRepository`: two `@Modifying @Query` UPDATEs, each returning rows changed:
   - `removeShares`: `quantity - :q`, `totalInvested = averageBuyPrice * (quantity - :q)`, `WHERE userId, symbol AND quantity >= :q`
   - `restoreShares`: the reverse (`+ :q`)
2. Keep a row at quantity 0 (restore needs its average price); the portfolio view skips 0 rows.
3. `PortfolioService.sellShares`: `@Transactional`; 0 rows → `INSUFFICIENT_SHARES`. Plus `restoreShares`.
4. Controller: `POST /{userId}/holdings/{symbol}/sell?quantity=` and `/restore?quantity=`. Delete the `/check` endpoint and `checkHoldings`.
5. `PortfolioConsumer`: SELL no longer removes shares; delete `removeHolding`.

**Build, order-service:** SELL = `sellShares` → `creditFunds` (pivot); if credit fails, `restoreShares` (compensation), then rethrow → FAILED.

**Done when:**
- Two parallel SELLs of all shares: one EXECUTED, one FAILED `INSUFFICIENT_SHARES`.
- user-service down: SELL FAILED, shares restored.

**Out of scope (11C):** a credit timeout (unknown result) and a failed restore.
