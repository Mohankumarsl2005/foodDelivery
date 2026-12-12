# Deployment

## Prerequisites

- Java 21 (Temurin recommended), Docker + Docker Compose for infrastructure
- Node.js 20+ and npm for the frontend
- A strong `JWT_SECRET` (32+ bytes)

## Local development

1. **Infrastructure** (PostgreSQL 16, Redis 7, Kafka 4 in KRaft mode):

   ```bash
   docker compose up -d
   ./infrastructure/kafka/topics.sh        # create order-created, payment-events
   ```

2. **Backend** (port 8080):

   ```bash
   cd backend
   SPRING_PROFILES_ACTIVE=dev JWT_SECRET=dev-only-secret-key-change-me-32bytes! \
     ./mvnw spring-boot:run
   ```

   Dev defaults: database `fooddelivery/fooddelivery@localhost:5432`,
   Redis on 6379, Kafka on 9092, Swagger/OpenAPI at `/v3/api-docs`,
   SQL logging on. The seeded admin is `admin@example.com` /
   `ChangeThisAdmin123!`.

3. **Frontend** (port 5173, proxies `/api` and `/uploads` to 8080):

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Full stack in Docker

```bash
export JWT_SECRET=$(openssl rand -base64 36)
docker compose -f infrastructure/docker/docker-compose.yml up --build
# frontend: http://localhost:8081   backend: http://localhost:8080
```

`infrastructure/docker/nginx.conf` serves the built SPA and reverse-proxies
`/api`, `/uploads` and `/actuator` to the backend, so the browser talks to a
single origin (CORS stays closed).

## Backend configuration (application.yml + profiles)

| Variable | Default | Notes |
| -------- | ------- | ----- |
| `SPRING_PROFILES_ACTIVE` | `dev` | `prod` enables `ddl-auto: validate` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/fooddelivery` | |
| `DB_USERNAME` / `DB_PASSWORD` | `fooddelivery` | |
| `REDIS_HOST` / `REDIS_PORT` | `localhost:6379` | |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | |
| `JWT_SECRET` | dev default / **required in prod** | HS256, ≥ 32 bytes |
| `JWT_EXPIRATION_MS` | `900000` | 15 minutes |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | comma-separated |
| `STORAGE_BASE_PATH` | `uploads` | uploaded images root |
| `INFRA_HEALTH_CHECK` | `true` | startup Redis/Kafka smoke test (non-fatal) |

Observability: `GET /actuator/health`, `GET /actuator/info` and
`GET /actuator/prometheus` (public); `infrastructure/monitoring/prometheus.yml`
is a ready-made scrape config.

## Production checklist

- [ ] `SPRING_PROFILES_ACTIVE=prod` (schema validation on, no SQL logging).
- [ ] Managed PostgreSQL with automated backups; run Flyway via the app
      (single writer) or a dedicated migration job.
- [ ] Redis with persistence (`appendonly yes`) if cart survival across
      restarts matters, otherwise treat carts as ephemeral.
- [ ] Kafka: provision `order-created` (3 partitions) and `payment-events`
      with the desired replication; run `infrastructure/kafka/topics.sh`
      against the cluster.
- [ ] Uploads: mount `STORAGE_BASE_PATH` on a persistent volume, or implement
      `FileStorageService` for S3/GCS and mount nothing.
- [ ] Terminate TLS at the load balancer; restrict CORS to the real frontend
      origin; rotate `JWT_SECRET` on a schedule.
- [ ] Replace `MockPaymentGateway` with the real PSP adapter before taking
      real payments.

## CI/CD

`.github/workflows/backend-ci.yml` builds the backend and runs all tests
(integration tests use Testcontainers, so the runner needs Docker).
`.github/workflows/frontend-ci.yml` installs, type-checks and builds the SPA
and uploads the `dist/` artifact. Extend them with your registry push and
deploy jobs once infrastructure targets exist.
