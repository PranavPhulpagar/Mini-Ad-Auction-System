# Mini Ad Auction & Analytics Service

A small, self-contained simulation of a real-time-bidding (RTB) ad exchange,
built with **Java 17 + Spring Boot (Maven) + PostgreSQL**. It runs a
second-price auction against several simulated bidders for every incoming
ad-slot request, stores the outcome, and exposes SQL-powered analytics on
top of the stored auction history.

## What this project is

Every time a publisher wants to show an ad, it sends a `bid-request`
describing the ad slot (publisher, slot, country, device, floor price). The
service "invites" 3-5 simulated bidders to respond in parallel, each with a
random price and a random, simulated network delay. Bidders that respond too
slowly are treated as timed out and excluded. Among the bidders that
responded in time and met the floor price, a **second-price auction** is run:
the highest bidder wins, but only pays the amount of the second-highest bid
(or the floor price, if they were the only valid bidder). The result is
persisted to PostgreSQL, and three reporting endpoints turn that history into
publisher-level stats, a bidder leaderboard, and latency percentiles.

## Architecture

The app follows a standard layered Spring Boot structure: `controller`
classes handle HTTP concerns (request parsing, validation, response
shaping); `service` holds the actual business logic, split into
`BidderService` (simulates one external bidder), `SecondPriceAuctionEngine`
(a dependency-free, directly unit-testable class implementing the auction
rule), and `AuctionService` (orchestrates the parallel bidder calls via
`CompletableFuture` on a dedicated fixed thread pool, enforces the bid
deadline with `.orTimeout(...)`, and persists results); `repository` is a
single Spring Data JPA interface, `AuctionRepository`, which also carries the
three native-SQL reporting queries (`GROUP BY`, a `RANK()` window function,
and `percentile_cont`); and `model` holds the JPA entity, request/response
DTOs, and small internal value objects (`BidderResult`, `AuctionOutcome`).
All of the simulation's tunable numbers (bidder count range, delay range,
deadline, price range, thread-pool size) live in one `@ConfigurationProperties`
class, `AuctionProperties`, driven by `application.yml`.

## Project structure

```
mini-ad-auction/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── load_test.py
├── README.md
└── src/
    ├── main/java/com/adauction/
    │   ├── AdAuctionApplication.java
    │   ├── config/
    │   │   ├── AuctionProperties.java
    │   │   └── ThreadPoolConfig.java
    │   ├── controller/
    │   │   ├── BidController.java
    │   │   ├── ReportController.java
    │   │   └── GlobalExceptionHandler.java
    │   ├── model/
    │   │   ├── Auction.java
    │   │   ├── BidRequestDto.java
    │   │   ├── BidResponseDto.java
    │   │   ├── BidderResult.java
    │   │   ├── AuctionOutcome.java
    │   │   ├── PublisherSummaryProjection.java
    │   │   ├── TopBidderProjection.java
    │   │   └── LatencyProjection.java
    │   ├── repository/
    │   │   └── AuctionRepository.java
    │   └── service/
    │       ├── BidderService.java
    │       ├── SecondPriceAuctionEngine.java
    │       └── AuctionService.java
    ├── main/resources/
    │   └── application.yml
    └── test/java/com/adauction/service/
        └── SecondPriceAuctionEngineTest.java
```

## How to run

### Option A: Docker Compose (app + PostgreSQL)

```bash
docker-compose up --build
```

The API will be available at `http://localhost:8080`.

### Option B: Run locally

1. Start PostgreSQL and create the database:
   ```bash
   docker run -d --name adauction-db \
     -e POSTGRES_DB=adauction \
     -e POSTGRES_USER=adauction \
     -e POSTGRES_PASSWORD=adauction \
     -p 5432:5432 postgres:16
   ```
2. Build and run the service:
   ```bash
   mvn clean package
   java -jar target/mini-ad-auction-1.0.0.jar
   ```

### Running the tests

```bash
mvn test
```

### Running the load test

With the service running (either via Docker Compose or locally):

```bash
python load_test.py
```

## Sample curl requests

**Run an auction:**

```bash
curl -X POST http://localhost:8080/bid-request \
  -H "Content-Type: application/json" \
  -d '{
        "publisherId": "pub-1",
        "adSlotId": "slot-42",
        "country": "IN",
        "device": "mobile",
        "floorPrice": 1.50
      }'
```

Example response (filled):
```json
{
  "filled": true,
  "winner": "bidder-2",
  "clearingPrice": 3.14,
  "latencyMs": 97,
  "message": "Auction completed successfully"
}
```

Example response (no fill):
```json
{
  "filled": false,
  "winner": null,
  "clearingPrice": null,
  "latencyMs": 101,
  "message": "No fill: no valid bids met the floor price within the deadline"
}
```

**Publisher summary report:**
```bash
curl http://localhost:8080/reports/publisher-summary
```

**Top bidders report:**
```bash
curl http://localhost:8080/reports/top-bidders
```

**Latency percentiles:**
```bash
curl http://localhost:8080/reports/latency
```

## Load test results

Run `python load_test.py` against a running instance and fill in the table
below with your own numbers. Example shape of the output:

| Metric                  | Value      |
|-------------------------|------------|
| Total requests          | 1000       |
| Successful responses    | 1000       |
| Failed requests         | 0          |
| Average latency (ms)    | _fill in_  |
| p50 latency (ms)        | _fill in_  |
| p95 latency (ms)        | _fill in_  |
| p99 latency (ms)        | _fill in_  |

Since the auction deadline is configured to 100 ms and bidder delay is
10-150 ms, expect most of the latency to cluster just under or around the
100 ms deadline, with a long tail close to it caused by `orTimeout`.

### Load Testing Results

- Total Requests Sent: 1,000
- Successful Responses: 1,000
- Failed Requests: 0
- Success Rate: 100%
- Total Execution Time: 3.00 seconds
- Average Latency: 284.28 ms
- P50 Latency: 267.79 ms
- P95 Latency: 458.21 ms
- P99 Latency: 517.12 ms
- Concurrent Workers: Up to 100

**Result:** Successfully processed 1,000 auction API requests with a 100% HTTP success rate and an average response latency of 284.28 ms in the local test environment.
