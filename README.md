# Treasury Liquidity Orchestration (Wise-aligned PoC)

Backend-focused Java/Spring Boot PoC tailored to Wise `Software Engineer - Treasury` role in Tallinn.

## What it demonstrates

- Distributed treasury service design in Java/Spring Boot
- Liquidity routing logic by currency pair, transfer amount, and settlement windows
- Asynchronous-ready orchestration lifecycle (`QUEUED`, `ROUTED`, `SETTLED`, `RETRY_PENDING`, `FAILED`)
- Immutable-style ledger postings (double-entry rows)
- Reconciliation endpoint validating transfer-level balance integrity
- SQL/PostgreSQL transactional persistence and index usage
- Observability baseline via Spring Actuator

## Stack

- Java 17, Spring Boot, Spring Data JPA
- PostgreSQL
- Docker, Docker Compose

## Key APIs

- `POST /api/v1/treasury/transfers`
- `PATCH /api/v1/treasury/transfers/{reference}/settle`
- `GET /api/v1/treasury/transfers`
- `GET /api/v1/treasury/reconciliation/{reference}`
- `GET /api/v1/treasury/route?sourceCurrency=EUR&destinationCurrency=GBP&amount=15000`
- `GET /api/v1/health`

## Run

```bash
docker compose up --build
```

## Example payload

```json
{
  "transferReference": "TRF-WS-10001",
  "sourceCurrency": "EUR",
  "destinationCurrency": "GBP",
  "amount": 25000.00
}
```

## Suggested extensions

- Integrate Kafka/RabbitMQ for retry orchestration queues
- Add optimistic locking and idempotency keys
- Add ELK/AppDynamics style metrics and trace correlation
- Add bank-calendar/holiday provider integration
- Add Spring Security for stricter API access controls
