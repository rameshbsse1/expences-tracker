# expences-tracker

Personal expense tracker — add expenses, list them by category and date, and get monthly spending insights.

## Run locally

Requires Java 17+ and Maven.

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. It uses an H2 in-memory database by default, so it runs without Postgres, Kafka or Redis. Data is reset on restart.

Run the tests:

```bash
mvn test
```

### Run locally with Postgres

The app uses Postgres automatically when a JDBC URL is set — no code change needed. Start a local Postgres (or use Neon), then run:

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/expensesdb'
export SPRING_DATASOURCE_USERNAME='postgres'
export SPRING_DATASOURCE_PASSWORD='your-password'
mvn spring-boot:run
```

`DATABASE_URL` is also honoured when it holds a JDBC URL. Without these variables the app falls back to H2, which is also what the tests use.

## Deploy for free (Render + Neon)

No card is needed for either service. The app is built as a Docker image (see `Dockerfile`, tuned for Render Free: 512 MB RAM, heap capped at 384 MB) and tested on every push / pull request by GitHub Actions (`.github/workflows/ci.yml` — Java 17, `mvn test`, then `mvn package`).

1. **Database — Neon (free Postgres):** create a free project at https://neon.tech and copy its JDBC connection string. In the Neon dashboard, choose the JDBC format: `jdbc:postgresql://<host>/<database>?sslmode=require`.
2. **App — Render (free Web Service):** create a new Web Service from this repo (or use the Blueprint in `render.yaml`). Render builds the `Dockerfile` and runs the jar.
3. **Environment variables in Render:** set `SPRING_DATASOURCE_URL` to the Neon JDBC URL, plus `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`. Never commit these values — they are secrets and are intentionally left out of `render.yaml`.
4. Open the Render URL (e.g. `https://expences-tracker.onrender.com`) and try `GET /api/expenses`. Render Free sleeps after 15 minutes idle, so the first request after a pause takes about a minute to wake up.

## API

Base path: `/api/expenses`

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/expenses` | Create an expense |
| GET | `/api/expenses` | List expenses, optionally filtered by `category`, `from`, `to` (dates, `YYYY-MM-DD`) |
| GET | `/api/expenses/{id}` | Get one expense (404 if not found) |
| PUT | `/api/expenses/{id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense (204, no content) |
| GET | `/api/expenses/summary?month=2026-11` | Monthly total and breakdown by category |

### Create an expense

```bash
curl -X POST http://localhost:8080/api/expenses \
  -H 'Content-Type: application/json' \
  -d '{
    "amount": 250.00,
    "category": "food",
    "expenseDate": "2026-11-10",
    "description": "Groceries",
    "paymentMethod": "upi"
  }'
```

Fields: `amount` (required, > 0), `category` (required, e.g. food, transport), `expenseDate` (required, `YYYY-MM-DD`), `description` (optional), `paymentMethod` (optional, e.g. cash, card, upi).

### Monthly summary

```bash
curl 'http://localhost:8080/api/expenses/summary?month=2026-11'
```

Response:

```json
{
  "month": "2026-11",
  "total": 250.00,
  "byCategory": {
    "food": 250.00
  }
}
```

Validation errors return 400 with field messages; a missing expense returns 404.

## Not included yet

Kafka event publishing, Redis caching, Resilience4j, rate limiting, and AWS deployment from the design below are intentionally not in this PR. Postgres support, the Dockerfile, and GitHub Actions CI were added so the app can be deployed to Render + Neon for free; the core CRUD API itself is unchanged.

## 🚀 Scalability & System Design

This project is built with scalability and resilience in mind. Here are some key design decisions:

### ✅ Stateless Microservices
- Services are built using **Spring Boot** and follow a **stateless architecture**.
- Enables horizontal scaling behind **AWS EC2 Auto Scaling Groups**.

### ⚡ Asynchronous Event-Driven Architecture
- Integrated with **Apache Kafka** to decouple services and handle high-throughput data flows.
- Kafka consumers can be scaled independently based on workload.

### 🧠 Caching & Database Optimization
- Frequently accessed data is cached using **Redis**.
- **Read replicas** used for SQL Server to distribute read-heavy workloads.

### 🔐 Resilience & Rate Limiting
- Circuit breaker pattern implemented using **Resilience4j**.
- **Rate limiting** configured at the API Gateway level to protect critical services.

### 📈 Monitoring & Auto-scaling
- Used **Amazon CloudWatch** with custom metrics and alarms.
- Auto-scaling rules trigger based on CPU, memory, and queue length metrics.

### 📦 Cloud Infrastructure
- Hosted on AWS with components like EC2, S3, Lambda, and RDS.
- CI/CD pipeline automates deployment and scaling.

> 🧪 Load tested using JMeter to validate performance under simulated spikes.
