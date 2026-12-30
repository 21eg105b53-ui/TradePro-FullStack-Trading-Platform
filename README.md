# TradePro — Full-stack stock trading & portfolio application

A Java 17 / Spring Boot 3.5 backend, React + Vite frontend, and Oracle Database starter.
It includes JWT authentication, a persistent paper-trading ledger, portfolio/holdings,
watchlists, market-data provider abstraction, and a broker integration boundary.

## Important scope and safety
- Paper trading is implemented end-to-end. It uses virtual cash and an order ledger.
- Live quotes require a market-data provider API key. The included `DemoMarketDataProvider`
  is deliberately labelled DEMO and is not live market data.
- Actual broker orders are **not enabled** by this generic starter. Broker APIs differ by
  broker, account, exchange permissions, product type, and regulatory requirements.
  `BrokerExecutionService` fails closed until a broker-specific adapter is implemented
  and explicitly enabled. Never put broker secrets in React or commit them to Git.
- This is an educational engineering starter, not investment advice or a certified
  brokerage platform. Before handling real funds, obtain broker approval and complete
  security, legal, compliance, audit, reconciliation, and operational reviews.

## Architecture
React (Vite) -> HTTPS REST API -> Spring Boot / Spring Security / JWT -> Oracle
                                      |-> MarketDataProvider
                                      |-> BrokerExecutionService (disabled by default)

## Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 20+
- Oracle Database 19c/21c/23ai and SQL Developer
- A market-data provider account for real quotes (provider adapter/API details required)

## 1. Oracle setup
Run `database/oracle-schema.sql` in SQL Developer using a dedicated application schema.
Create the user first if needed (run as an administrator, replace the password):
```sql
CREATE USER TRADEPRO IDENTIFIED BY "ChangeThis_StrongPassword";
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW, CREATE PROCEDURE TO TRADEPRO;
ALTER USER TRADEPRO QUOTA UNLIMITED ON USERS;
```
Then connect as `TRADEPRO` and run the schema script. For an existing managed schema,
ask your DBA for the appropriate tablespace and least-privilege grants.

## 2. Backend configuration
```bash
cd backend
cp .env.example .env
```
Set environment variables in your shell or IDE Run Configuration. Spring does not
automatically read `.env`; the file is a reference. Required:
- `DB_URL=jdbc:oracle:thin:@localhost:1521/XEPDB1`
- `DB_USERNAME=TRADEPRO`
- `DB_PASSWORD=...`
- `JWT_SECRET` = at least 32 random bytes encoded as Base64
- `CORS_ORIGINS=http://localhost:5173`

Generate a JWT secret:
```bash
openssl rand -base64 48
```
Run:
```bash
mvn spring-boot:run
```
Backend: `http://localhost:8080`. Health: `GET /api/health`.

The app uses Flyway migrations. `database/oracle-schema.sql` is a reference/manual schema;
for this starter, Flyway migration `backend/src/main/resources/db/migration/V1__init.sql`
is the schema automatically applied at startup. Use one method, not both, on a fresh schema.

## 3. Frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
Open `http://localhost:5173`. Set `VITE_API_URL=http://localhost:8080/api`.
The frontend stores the access token in memory (not localStorage). Refreshing the page
requires signing in again. For a production deployment, prefer secure, HttpOnly,
SameSite cookies and a CSRF strategy, plus HTTPS.

## 4. API overview
All paths are under `/api`.
- `POST /auth/register` `{ "name":"A User", "email":"a@example.com", "password":"StrongPass123!" }`
- `POST /auth/login` `{ "email":"a@example.com", "password":"StrongPass123!" }`
- `GET /me`
- `GET /market/quotes?symbols=RELIANCE,INFY`
- `GET /market/search?q=reli`
- `GET /portfolio`
- `GET /orders`
- `POST /orders` `{ "symbol":"RELIANCE", "side":"BUY", "quantity":2, "orderType":"MARKET" }`
- `POST /orders/{id}/cancel`
- `GET /watchlist`
- `POST /watchlist` `{ "symbol":"INFY" }`
- `DELETE /watchlist/{symbol}`
- `GET /health`

For this starter, paper market orders execute against the quote returned by the configured
market-data provider. The demo provider returns clearly labelled sample prices. Limit
orders, short selling, derivatives, leverage, margin, partial fills, and exchange routing
are intentionally not implemented.

## 5. Configure real market data
Implement `MarketDataProvider` using your chosen licensed provider's official API.
Set `MARKET_DATA_MODE=provider` only after implementing/configuring the provider. The
included provider is `demo`; it returns illustrative values. Do not call demo quotes live.
Check provider terms for display, redistribution, delay, exchange coverage, and caching.

## 6. Enable a real broker (separate project step)
Implement `BrokerAdapter` for your chosen broker's official API, including OAuth/session
handling, order idempotency, order-status polling/webhooks, reconciliation, rate limits,
and audit records. The default adapter throws `RealTradingDisabledException`.
Only after broker approval and independent security review should a deployment-specific
feature flag be enabled. Never route paper orders to a real account.

## 7. Production hardening checklist
- TLS everywhere; secrets manager; key rotation; secure cookies + CSRF protection.
- MFA, email verification, account recovery, login throttling, lockout monitoring.
- Database least privilege, encrypted backups, retention policy, migrations and rollback.
- Idempotency keys, order state machine, broker reconciliation, immutable audit trail.
- Rate limiting, WAF, monitoring, alerting, structured logs with PII redaction.
- Tests for concurrency, insufficient funds, duplicate requests, rounding, market halts.
- Provider/broker contracts, exchange permissions, legal and regulatory review.

## 8. Development notes
The backend uses `ddl-auto=validate`; Flyway owns schema changes. Do not use `create` or
`update` against production data. Add integration tests with an Oracle test schema before
deployment. This code is a functional learning baseline, not a substitute for a production
brokerage platform.
