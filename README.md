# Fashion Store Microservices

A Spring Boot and Angular monolith migrated, service by service, to an event-driven microservices system.
The original application is kept in `legacy-monolith/` for reference.
<!-- Add a link to the original project here to credit it. -->

The monolith had five problems (see [docs/monolith-weaknesses.md](docs/monolith-weaknesses.md)). The first two
were proved on day one: it trusted the price sent by the browser, and it never reduced stock.

## What it does

- **API Gateway:** validates JWTs, limits request rates with Redis, routes traffic.
- **Server-side pricing:** the Order Service looks up every price, with timeouts, retry, a circuit breaker and a fallback.
- **Saga over Kafka:** stock reservation, mock payment, compensation and notification.
- **Reliable messaging:** transactional outbox, idempotent consumers, dead-letter topics.
- **Observability:** traces (Zipkin), metrics (Prometheus, Grafana) and logs (Elasticsearch, Kibana, Filebeat).
- **Deployment:** Docker Compose, and Kubernetes on minikube ([k8s/README.md](k8s/README.md)).

Built with Java 17, Spring Boot 3.5, Angular, MySQL 8.4, Redis 7.4 and Kafka 3.9.

## Architecture

```mermaid
flowchart LR
    UI[Angular :4200] --> GW[API Gateway :8000]
    GW --> AUTH[Auth :8091]
    GW --> PROD[Product :8092]
    GW --> ORD[Order :8093]
    GW --> MONO[Legacy monolith :8085]
    GW -.rate limit.-> REDIS[(Redis)]
    PROD -.cache.-> REDIS
    ORD -->|price lookup| PROD
    ORD <--> K{{Kafka}}
    K <--> INV[Inventory :8094]
    K <--> PAY[Payment :8095]
    K --> NOTE[Notification :8096]
```

Each service owns its own database. They share one MySQL server to save memory on a laptop.
The gateway still sends the remaining `/api/**` paths to the monolith (strangler pattern).

## Order flow

```mermaid
sequenceDiagram
    actor C as Customer
    participant G as Gateway
    participant O as Order
    participant P as Product
    participant I as Inventory
    participant Y as Payment
    participant N as Notification

    C->>G: POST /api/checkout/purchase (ids and quantities)
    G->>O: forward after JWT check
    O->>P: get the real price
    O->>O: save PENDING order and outbox row in one transaction
    O-->>C: tracking number, PENDING
    O--)I: order.created
    alt stock available
        I--)Y: inventory.reserved
        alt payment succeeds
            Y--)O: payment.succeeded
            Y--)N: payment.succeeded
            O->>O: CONFIRMED
        else payment declined
            Y--)I: payment.failed
            Y--)O: payment.failed
            Y--)N: payment.failed
            I->>I: release stock (compensation)
            O->>O: CANCELLED
        end
    else not enough stock
        I--)O: inventory.failed
        I--)N: inventory.failed
        O->>O: CANCELLED
    end
    C->>G: GET /api/checkout/status/{trackingNumber}
```

Dashed arrows are Kafka events.

## Run locally

You need Docker Desktop (about 8 GB of memory), Java 17 and Node 20. Commands are for Windows PowerShell,
run from the repository root.

### First run

```powershell
Copy-Item infra\.env.example infra\.env

# 1. infrastructure, databases and topics (before the services, so topics get 3 partitions)
docker compose -f infra/docker-compose.yml up -d mysql redis kafka
Start-Sleep 45
Get-Content infra\seed\schemas.sql | docker exec -i fs-mysql mysql -uroot -proot
powershell -ExecutionPolicy Bypass -File infra\create-topics.ps1
```

Start the monolith in a second window and leave it running:

```powershell
cd legacy-monolith\backend\ecommerce
.\mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=8085"
```

When it has started (it creates its tables), continue in the first window:

```powershell
Get-Content infra\seed\seed.sql | docker exec -i fs-mysql mysql -uroot -proot ecommerce-db

# 2. services
docker compose -f infra/docker-compose.yml up -d --build
Start-Sleep 120

# 3. copy products and stock, create a test user
Get-Content infra\seed\product-seed.sql | docker exec -i fs-mysql mysql -uroot -proot
Get-Content infra\seed\stock-seed.sql | docker exec -i fs-mysql mysql -uroot -proot
Invoke-RestMethod -Method Post http://localhost:8000/auth/register -ContentType "application/json" -Body '{"email":"test@example.com","password":"Passw0rd123"}'
```

The commands use the passwords from `.env.example`. If you change them, change `infra/seed/schemas.sql` too.

### Every other time

```powershell
docker compose -f infra/docker-compose.yml up -d
```

Then start the monolith as above, and the frontend:

```powershell
cd legacy-monolith\frontend\ecommerce
npm.cmd ci
npm.cmd start -- --proxy-config proxy.conf.json
```

### Addresses

| What | URL |
|---|---|
| Shop | http://localhost:4200 |
| API gateway | http://localhost:8000 |
| Zipkin | http://localhost:9411 |
| Prometheus | http://localhost:9090 |
| Grafana (local login admin / admin) | http://localhost:3000 |
| Kibana (with the `elk` profile) | http://localhost:5601 |

Logs stack (memory hungry, so it is optional):

```powershell
docker compose -f infra/docker-compose.yml --profile elk up -d
```

## Failure demo

With everything running:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\failure-demo.ps1
```

| Scenario | Expected |
|---|---|
| Payment declined | Order is cancelled |
| Inventory service stopped | Order waits as PENDING, then completes after the restart |
| Product service stopped | Fast 503 once the circuit breaker opens, then recovery |

To try the declined path by hand, order with an email that starts with `fail`.

## Known limits

This is a learning project, not a production system.

- Passwords are local development values. Metrics endpoints and Elasticsearch are not secured.
- The Auth Service generates its signing key at startup, so tokens stop working after it restarts.
- Payment and notification are stand-ins.
- Each outbox relay assumes a single instance of its service.
- No sweeper exists for orders that stay PENDING.
- Kafka and Redis on Kubernetes have no persistent storage.
