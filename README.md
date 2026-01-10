# Crypto Price Gateway Microservice

A Spring Boot microservice that serves as the **API Gateway** for the cryptocurrency price tracking system. Exposes **REST endpoints with HATEOAS** for frontend applications, queries price data from **PostgreSQL**, and manages subscriptions via **RabbitMQ**. Built following **Hexagonal Architecture** principles.

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Infrastructure                           │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────────────┐  │
│  │  Frontend   │    │  RabbitMQ   │    │     PostgreSQL      │  │
│  │   (REST)    │    │   Broker    │    │     Database        │  │
│  └──────┬──────┘    └──────┬──────┘    └──────────┬──────────┘  │
│         │                  │                      │             │
│  ┌──────▼──────┐    ┌──────▼──────┐    ┌──────────▼─────────┐   │
│  │   REST      │    │  RabbitMQ   │    │   JPA Repository   │   │
│  │  Controller │    │  Publisher  │    │     (Adapter)      │   │
│  │  (Adapter)  │    │  (Adapter)  │    │                    │   │
│  └──────┬──────┘    └──────▲──────┘    └─────────▲──────────┘   │
└─────────┼──────────────────┼─────────────────────┼──────────────┘
          │                  │                     │
┌─────────▼──────────────────┼─────────────────────┼──────────────┐
│                      Application                 │              │
│  ┌──────────────────┐    ┌─┴────────────────────┐│              │
│  │  ListCurrencies  │    │   Subscription       ││              │
│  │     Service      │────│      Service         │┘              │
│  └──────────────────┘    └──────────────────────┘               │
└─────────────────────────────────────────────────────────────────┘
```

## Features

- **HATEOAS REST API** - HAL-formatted responses with pagination links
- **Server-Sent Events (SSE)** - Real-time candle streaming
- **Full-text search** - PostgreSQL tsvector with prefix matching
- **Pagination & sorting** - Built-in support via Spring Data
- **Subscription management** - Send subscription requests to RabbitMQ
- **Observability** - Prometheus metrics, health endpoints
- **Hexagonal Architecture** - Clean separation of concerns
- **OpenAPI Documentation** - Interactive Swagger UI for API exploration

## Getting Started

### Prerequisites

- Java 21+
- Docker & Docker Compose
- Maven 3.9+
- PostgreSQL 15+
- RabbitMQ 3.12+

### Running Locally

1. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
   
   Spring Boot will automatically:
   - Detect and start Docker Compose services (`compose.yml`)
   - Initialize PostgreSQL with schema
   - Connect to RabbitMQ
   - Start the REST API

2. **Check health:**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

### Environment Variables

| Variable       | Description              | Default   |
|----------------|--------------------------|-----------|
| `DB_USERNAME`  | PostgreSQL username      | `myuser`  |
| `DB_PASSWORD`  | PostgreSQL password      | `secret`  |

### API Endpoints

**Interactive Documentation (Swagger UI):**
`http://localhost:8080/swagger-ui.html`

#### List Currencies
```bash
GET /crypto-currencies?name={searchTerm}&page=0&size=10
```

Response (HAL format):
```json
{
  "_embedded": {
    "cryptoCurrencyList": [
      { "symbol": "BTC", "name": "Bitcoin" },
      { "symbol": "ETH", "name": "Ethereum" }
    ]
  },
  "_links": {
    "self": { "href": "http://localhost:8080/crypto-currencies?page=0&size=10" }
  },
  "page": {
    "size": 10,
    "totalElements": 2,
    "totalPages": 1,
    "number": 0
  }
}
```

#### Get Candles
```bash
GET /crypto-currencies/{crypto-currency-id}/candles?interval={interval}&fromDate={iso8601}&toDate={iso8601}
```
**Supported Intervals:**
- `FIVE_SECONDS`
- `FIFTEEN_SECONDS`
- `THIRTY_SECONDS`
- `ONE_MINUTE`
- `FIVE_MINUTES`
- `FIFTEEN_MINUTES`
- `THIRTY_MINUTES`
- `ONE_HOUR`

#### Stream Candles (SSE)
```bash
GET /crypto-currencies/{crypto-currency-id}/candles/stream?interval={interval}
```
Streams new candles in real-time as JSON events.

### Running Tests

**Unit tests only (default profile):**
```bash
mvn test
```

**Integration tests (Testcontainers):**
```bash
mvn test -Psmoke-tests
```
Includes comprehensive tests for all time intervals and SSE streaming using a deterministic data set for validation.

## Observability

### Endpoints

- **Health:** `GET /actuator/health`
- **Metrics:** `GET /actuator/metrics`
- **Prometheus:** `GET /actuator/prometheus`

## Technology Stack

- **Framework:** Spring Boot 3.4
- **API:** Spring Web + Spring HATEOAS
- **Documentation:** SpringDoc OpenAPI (Swagger UI)
- **Database:** PostgreSQL with Spring Data JPA
- **Messaging:** RabbitMQ with Spring AMQP
- **Observability:** Micrometer + Prometheus
- **Testing:** JUnit 5 + Mockito + Testcontainers
- **Build Tool:** Maven 3.9+

## Project Structure

```
src/main/java/run/buildspace/crypto/price/gateway/
├── domain/
│   ├── model/          # Domain entities (CryptoCurrency)
│   └── exceptions/     # Domain exceptions
├── application/
│   └── ports/
│       ├── in/         # Input ports (Use Cases)
│       └── out/        # Output ports (Repositories)
└── infrastructure/
     └── adapters/
         ├── in/         # Driving adapters (REST Controller)
         └── out/        # Driven adapters (JPA Repository, RabbitMQ)
```

## Domain Model

### Key Entities

- **`CryptoCurrency`**: Represents a cryptocurrency
  - `id`: Unique identifier (e.g., "BTCUSDT")
  - `name`: Full name (e.g., "Bitcoin")

- **`CandleTime`**: OHLCV candle data
  - `time`: Timestamp of the candle
  - `openPrice`, `highPrice`, `lowPrice`, `closePrice`: Price values
  - `volume`: Trading volume

- **`PriceInterval`**: Time intervals for candle aggregation
  - 5s, 15s, 30s, 1m, 5m, 15m, 30m, 1h

### Full-Text Search

The API supports prefix-based full-text search:
- `bit` → finds "Bitcoin"
- `btc` → finds "BTC"
- `bitcoin eth` → finds currencies matching "bitcoin" AND "eth*"

## Troubleshooting

- **No currencies returned?** Check that data exists in the `CURRENCIES` table.
- **Search not working?** Verify the `SEARCH_VECTOR` column is populated.
- **Connection refused?** Ensure Docker containers are running with `docker ps`.

## Integration with Other Services

This gateway works in tandem with the other microservices:

1. **Producer** (Crypto Exchange Reader) - Streams prices from Binance to RabbitMQ
2. **Consumer** (Crypto Price Persister) - Persists prices from RabbitMQ to PostgreSQL
3. **Gateway** (This service) - REST API for frontend applications

**Data Flow:**
```
Binance → Producer → RabbitMQ → Consumer → PostgreSQL ← Gateway ← Frontend
```
