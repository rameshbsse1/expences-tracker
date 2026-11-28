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

Kafka event publishing, Redis caching, Postgres / SQL Server, Resilience4j, rate limiting, and AWS deployment from the design below are intentionally not in this first PR. They are the next steps — this PR is the core CRUD API on H2 only.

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
