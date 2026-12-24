# PumpGuard – Plattform zur Maschinenzustandsüberwachung und Anomalieerkennung

Cloud-native prototype for condition monitoring of an industrial water pump.
PumpGuard replays real sensor data (vibration, temperature, current, pressure) as a live stream,
detects unusual behaviour with rule-based checks and automatically creates maintenance orders.

> 🚧 **Status:** work in progress – course project for *Cloud Native Software Engineering* (WS 2026/27)

## Features

| Feature | Description | Status |
|---|---|---|
| Live monitoring | Sensor data is streamed via Google Cloud Pub/Sub, stored in PostgreSQL and shown live in Grafana | ✅ done |
| Rule-based anomaly detection | Threshold rule and trend rule (moving average / slope) detect slowly rising vibration before a limit is exceeded | ⏳ planned |
| Maintenance orders | Related anomalies are grouped into exactly one maintenance order per problem; orders can be listed and closed via REST API | ⏳ planned |

## Architecture

```mermaid
flowchart LR
    CSV[(SKAB CSV files)] --> ING[ingest-service]
    ING -->|sensor-readings| PS1{{Pub/Sub}}
    PS1 --> ANA[analysis-service]
    ANA --> DB[(PostgreSQL)]
    ANA -->|anomalies| PS2{{Pub/Sub}}
    PS2 --> ALM[alarm-service]
    ALM --> DB
    DB --> GRA[Grafana]
    USER([User]) -->|REST API| ALM
```

- **ingest-service** – replays SKAB sensor data in its original time intervals and publishes it to Pub/Sub
- **analysis-service** – stores readings idempotently and checks them against threshold and trend rules
- **alarm-service** – groups anomalies into maintenance orders and provides a REST API

## Tech Stack

- Java · Spring Boot (3 services, asynchronous communication via Pub/Sub)
- Google Cloud: Cloud Run, Pub/Sub, Cloud SQL (PostgreSQL)
- Docker · Docker Compose (Pub/Sub emulator, PostgreSQL, Grafana)
- GitHub Actions (build, test, deployment to Cloud Run)

## Cloud-Native Principles

- **12-factor:** configuration via environment variables, stateless services, logs to stdout
- **Dev/prod parity:** the same container images run locally with Docker Compose and in Google Cloud
- **Resilience:** unacknowledged messages are redelivered after a restart – without data loss or duplicates

## Getting Started

### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Java 21 (only needed to run services from the IDE)

### Run the whole system

```bash
cp .env.example .env
docker compose --profile app up -d --build
```

This starts the Pub/Sub emulator, PostgreSQL, Grafana, analysis-service and ingest-service.
ingest-service replays one SKAB file and exits when it is done.

Open Grafana at http://localhost:3000 (credentials from `.env`) → **Dashboards → PumpGuard**.

To replay the data again:

```bash
docker compose --profile app up ingest-service
```

### Develop in the IDE

Start only the infrastructure:

```bash
docker compose up -d
```

Then run the services from the IDE. ingest-service needs the environment variable
`SPRING_CLOUD_GCP_PUBSUB_EMULATOR_HOST=localhost:8085`.

| Service | Port |
|---|---|
| Pub/Sub emulator | 8085 |
| PostgreSQL | 5432 |
| Grafana | 3000 |
| analysis-service | 8081 |

### Stop

```bash
docker compose --profile app down      # keeps data
docker compose --profile app down -v   # deletes all data (database, Grafana)
```

## Screenshots

_Coming soon._

## Data

This project uses the **SKAB – Skoltech Anomaly Benchmark** dataset:
real sensor data from a water pump test bench with labelled anomalies.
See the [SKAB repository](https://github.com/waico/SKAB) for details.

Source: [github.com/waico/SKAB](https://github.com/waico/SKAB) – licensed under GPL-3.0.

## License

Code: MIT – see [LICENSE](LICENSE). Dataset: GPL-3.0 (SKAB).
